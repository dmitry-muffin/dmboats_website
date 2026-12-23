#!/bin/bash
set -euo pipefail
umask 077

config=/etc/dmboats
lineage="${RENEWED_LINEAGE:-/etc/letsencrypt/live/dmboat.ru-0002}"
[[ "$lineage" == /etc/letsencrypt/live/dmboat.ru-0002 ]] || exit 0

exec 9>/run/lock/dmboats-deploy.lock
flock -w 120 9

temporary=$(mktemp "$config/.keystore.XXXXXX")
trap 'rm -f "$temporary"' EXIT
openssl pkcs12 -export -in "$lineage/fullchain.pem" -inkey "$lineage/privkey.pem" \
    -out "$temporary" -name tomcat -passout "file:$config/keystore-password"
chown root:dmboats "$temporary"
chmod 640 "$temporary"
mv -Tf "$temporary" "$config/keystore.p12"

if [[ -L /opt/dmboats/current.jar ]]; then
    systemctl restart dmboats.service
fi
