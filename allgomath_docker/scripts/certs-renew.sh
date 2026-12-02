#!/usr/bin/env bash
# 만료 30일 이내인 인증서를 갱신하고 nginx 가 새 파일을 읽게 한다.
# server-setup.sh 가 매일 03:17 에 실행하는 cron 을 건다. 손으로 돌려도 된다.
set -euo pipefail
cd "$(dirname "$0")/.."

docker run --rm \
  -v "$PWD/nginx/ssl:/etc/letsencrypt" \
  -v "$PWD/nginx/certbot:/var/www/certbot" \
  certbot/certbot:latest renew --webroot -w /var/www/certbot --quiet

docker exec allgomath-nginx nginx -s reload
