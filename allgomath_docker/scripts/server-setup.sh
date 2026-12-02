#!/usr/bin/env bash
# 새 서버의 첫 배포: 저장소 받기, .env 확인, 이미지 받기, compose up, 첫 인증서 발급, 갱신 cron.
# 서버 기본 설정(Docker, 스왑, 방화벽)은 끝나 있어야 한다. 다시 실행해도 된다.
# 사용: bash server-setup.sh   (REPO_DIR, BRANCH 로 위치와 브랜치를 바꿀 수 있다)
#   MONITORING=1 bash server-setup.sh 이면 prometheus, grafana, alertmanager, redis-exporter 와
#   monitoring.allgomath.com(인증서, nginx 블록)까지 켠다. 나중에 켤 때도 같은 명령을 다시 실행한다.
set -euo pipefail

REPO_URL=https://github.com/YeomYuJun/allgomath.git
REPO_DIR=${REPO_DIR:-/home/ubuntu/allgomath}
BRANCH=${BRANCH:-master}
MONITORING=${MONITORING:-0}
AI_IMAGE=ghcr.io/yeomyujun/allgomath-ai:latest

# 1. 저장소
if [ ! -d "$REPO_DIR/.git" ]; then
  git clone --branch "$BRANCH" "$REPO_URL" "$REPO_DIR"
fi
cd "$REPO_DIR/allgomath_docker"

# 2. .env 확인
if [ ! -f .env ]; then
  echo ".env 가 없다. cp .env.example .env 로 만들고 값을 채운 뒤 다시 실행한다" >&2
  exit 1
fi
env_get() { grep -E "^$1=" .env | tail -n1 | cut -d= -f2- || true; }
required=(REDIS_PASSWORD ALLGOMATH_AI_ORIGIN_SECRET DOCKERHUB_USER)
if [ "$MONITORING" = 1 ]; then required+=(GF_SECURITY_ADMIN_PASSWORD); fi
fail=0
for k in "${required[@]}"; do
  if [ -z "$(env_get "$k")" ]; then echo "$k 가 비어 있다" >&2; fail=1; fi
done
# REDIS_URL 과 nginx map 에 그대로 들어가므로 영문자와 숫자만 받는다.
for k in REDIS_PASSWORD ALLGOMATH_AI_ORIGIN_SECRET; do
  if ! [[ "$(env_get "$k")" =~ ^[A-Za-z0-9]{32,}$ ]]; then
    echo "$k 는 영문자와 숫자 32자 이상이어야 한다(예: openssl rand -hex 32)" >&2; fail=1
  fi
done
if [ "$fail" != 0 ]; then exit 1; fi

DC="docker compose -f docker-compose-production.yml"
if [ "$MONITORING" = 1 ]; then DC="$DC --profile monitoring"; fi
$DC config -q

# 3. 이미지. BE 는 Docker Hub 이미지를 compose 의 빌드 이미지 이름으로 붙인다(deploy-backend.yml 과 같은 방식).
hub_user=$(env_get DOCKERHUB_USER | tr -d '[:space:]' | tr '[:upper:]' '[:lower:]')
docker pull "$hub_user/allgomath-api:latest"
docker tag "$hub_user/allgomath-api:latest" allgomath_docker-allgomath-api:latest
$DC pull redis nginx
if [ "$MONITORING" = 1 ]; then $DC pull prometheus grafana redis-exporter alertmanager; fi

# 로그 bind 폴더. 없으면 Docker 가 root 소유로 만들어 컨테이너 사용자가 쓰지 못한다.
# 이미지의 실행 사용자 uid:gid 를 읽어 소유자를 맞춘다. 이미 있으면 소유자만 맞춘다.
BE_IMAGE=allgomath_docker-allgomath-api:latest
image_owner() { docker run --rm --entrypoint sh "$1" -c 'echo "$(id -u):$(id -g)"'; }
own_dir() {  # 폴더, 그 폴더를 쓰는 이미지, 이미지가 아직 없을 때 쓸 uid:gid
  local dir=$1 image=$2 fallback=$3 owner
  mkdir -p "$dir"
  if docker image inspect "$image" >/dev/null 2>&1; then owner=$(image_owner "$image"); else owner=$fallback; fi
  # 호스트 sudo 없이 바꾸려고 BE 이미지를 root 로 띄워 chown 한다.
  docker run --rm --user 0 --entrypoint chown -v "$PWD/$dir:/target" "$BE_IMAGE" -R "$owner" /target
  echo "$dir 소유자: $owner"
}
own_dir logs "$BE_IMAGE" ""
# allgomath-ai 이미지는 node:22-alpine 의 node 사용자(1000:1000)로 돈다.
own_dir logs-ai "$AI_IMAGE" 1000:1000

# 4. 서비스 기동. AI 이미지는 allgomath-ai 의 배포 워크플로가 GHCR 에서 받아 띄운다.
services=(redis allgomath-api)
if [ "$MONITORING" = 1 ]; then services+=(prometheus grafana redis-exporter alertmanager); fi
if docker image inspect "$AI_IMAGE" >/dev/null 2>&1; then
  services+=(allgomath-ai)
else
  echo "$AI_IMAGE 가 없어 allgomath-ai 는 띄우지 않는다. allgomath-ai 배포 워크플로가 띄운다"
fi
$DC up -d --no-build "${services[@]}"

# 5. 인증서. 발급된 도메인은 건너뛰고, 없으면 임시 인증서로 nginx 를 띄운 뒤 발급한다.
domains=(api.allgomath.com)
if [ "$MONITORING" = 1 ]; then domains+=(monitoring.allgomath.com); fi
bash scripts/certs-init.sh "${domains[@]}"

# monitoring.allgomath.com 블록은 인증서가 생긴 뒤에 켠다. 인증서 없이 켜면 nginx 가 시작하지 못한다.
if [ "$MONITORING" = 1 ]; then cp nginx/monitoring.conf nginx/enabled/monitoring.conf; fi
$DC up -d --no-build nginx
docker exec allgomath-nginx nginx -s reload

# 6. 인증서 갱신 cron(매일 03:17). 같은 줄이 있으면 바꿔 쓴다.
cron_line="17 3 * * * bash $PWD/scripts/certs-renew.sh >> $HOME/certs-renew.log 2>&1"
( crontab -l 2>/dev/null | grep -v 'scripts/certs-renew.sh' || true; echo "$cron_line" ) | crontab -

$DC ps
