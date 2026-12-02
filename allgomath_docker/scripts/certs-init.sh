#!/usr/bin/env bash
# 인자로 받은 도메인의 Let's Encrypt 인증서를 처음 발급한다(HTTP-01, webroot). 인자가 없으면 api.allgomath.com 만.
# 도메인의 A 레코드가 이 서버를 가리킨 뒤에 실행한다. 이미 발급된 도메인은 건너뛴다.
# 사용: bash scripts/certs-init.sh [도메인...]   (CERTBOT_STAGING=1 이면 Let's Encrypt 시험 서버로 발급)
#   monitoring 을 켤 때: bash scripts/certs-init.sh monitoring.allgomath.com
set -euo pipefail
cd "$(dirname "$0")/.."

if [ $# -gt 0 ]; then DOMAINS=("$@"); else DOMAINS=(api.allgomath.com); fi
CERTBOT_IMAGE=certbot/certbot:latest
DC="docker compose -f docker-compose-production.yml"

env_get() { [ -f .env ] && grep -E "^$1=" .env | tail -n1 | cut -d= -f2- || true; }

# 인증서 폴더(nginx/ssl)와 challenge 폴더(nginx/certbot)를 nginx 와 같은 경로로 붙여 certbot 을 돌린다.
certbot_run() {
  docker run --rm \
    -v "$PWD/nginx/ssl:/etc/letsencrypt" \
    -v "$PWD/nginx/certbot:/var/www/certbot" \
    "$@"
}

# real: 발급된 인증서, dummy: 이 스크립트가 둔 임시 인증서, none: 없음
cert_state() {
  certbot_run --entrypoint sh "$CERTBOT_IMAGE" -c "
    if [ -f /etc/letsencrypt/live/$1/.dummy ]; then echo dummy
    elif [ -f /etc/letsencrypt/live/$1/fullchain.pem ]; then echo real
    else echo none; fi"
}

# nginx 는 ssl_certificate 파일이 없으면 시작하지 못하므로 1일짜리 자체 서명 인증서를 둔다.
put_dummy() {
  certbot_run --entrypoint sh "$CERTBOT_IMAGE" -c "
    mkdir -p /etc/letsencrypt/live/$1 &&
    openssl req -x509 -nodes -newkey rsa:2048 -days 1 -subj /CN=$1 \
      -keyout /etc/letsencrypt/live/$1/privkey.pem \
      -out /etc/letsencrypt/live/$1/fullchain.pem 2>/dev/null &&
    touch /etc/letsencrypt/live/$1/.dummy"
}

mkdir -p nginx/ssl nginx/certbot
docker pull -q "$CERTBOT_IMAGE" >/dev/null

need=()
for d in "${DOMAINS[@]}"; do
  case "$(cert_state "$d")" in
    real) echo "$d: 발급된 인증서가 있어 건너뛴다" ;;
    dummy) need+=("$d") ;;
    none) put_dummy "$d"; need+=("$d") ;;
  esac
done
if [ ${#need[@]} -eq 0 ]; then
  echo "새로 발급할 도메인이 없다"
  exit 0
fi

# 80 의 /.well-known/acme-challenge/ 를 nginx 가 응답하게 띄운다.
$DC up -d --no-build nginx
sleep 3

email=$(env_get CERTBOT_EMAIL)
failed=0
for d in "${need[@]}"; do
  # 임시 인증서를 지워야 certbot 이 같은 이름의 live 폴더를 만든다. nginx 는 메모리의 임시 인증서로 계속 돈다.
  certbot_run --entrypoint sh "$CERTBOT_IMAGE" -c \
    "rm -rf /etc/letsencrypt/live/$d /etc/letsencrypt/archive/$d /etc/letsencrypt/renewal/$d.conf"
  args=(certonly --webroot -w /var/www/certbot -d "$d" --agree-tos --non-interactive --no-eff-email)
  if [ -n "$email" ]; then args+=(--email "$email"); else args+=(--register-unsafely-without-email); fi
  if [ "${CERTBOT_STAGING:-0}" = 1 ]; then args+=(--staging); fi
  if certbot_run "$CERTBOT_IMAGE" "${args[@]}"; then
    echo "$d: 발급 완료"
  else
    # 실패하면 임시 인증서를 되돌려 nginx 재시작이 막히지 않게 한다.
    put_dummy "$d"
    echo "$d: 발급 실패. DNS A 레코드와 80 포트 방화벽을 확인한 뒤 다시 실행한다" >&2
    failed=1
  fi
done

docker exec allgomath-nginx nginx -s reload
exit $failed
