#!/bin/bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"

public_key=${1:?Supply the dedicated GitHub Actions public SSH key}
[[ "$public_key" =~ ^ssh-ed25519\ [A-Za-z0-9+/=]+$ ]]
[[ $(id -u) == 0 ]]
legacy=/root/site/dmboats_website/src/main/resources/application.properties

id dmboats >/dev/null 2>&1 || useradd --system --user-group --no-create-home --shell /usr/sbin/nologin dmboats
id dmboats-deploy >/dev/null 2>&1 || useradd --create-home --shell /bin/sh dmboats-deploy
install -d -m 755 /opt/dmboats /opt/dmboats/releases /usr/local/libexec
install -d -m 750 -o root -g dmboats /etc/dmboats
install -d -m 700 -o dmboats-deploy -g dmboats-deploy /home/dmboats-deploy/.ssh

if [[ ! -e /etc/dmboats/application.properties ]]; then
    openssl rand -hex 32 > /etc/dmboats/keystore-password
    {
        printf '%s\n' 'server.port=443' 'server.ssl.enabled=true' \
            'server.ssl.key-store=file:/etc/dmboats/keystore.p12' \
            'server.ssl.key-store-type=PKCS12' 'server.ssl.key-alias=tomcat'
        printf 'server.ssl.key-store-password=%s\n' "$(cat /etc/dmboats/keystore-password)"
        grep -E '^spring\.mail\.' "$legacy"
    } > /etc/dmboats/application.properties
    chown root:dmboats /etc/dmboats/application.properties
    chmod 640 /etc/dmboats/application.properties
fi

install -m 644 dmboats.service /etc/systemd/system/dmboats.service
install -m 755 deploy-dmboats.sh /usr/local/libexec/dmboats-deploy
install -m 755 renew-keystore.sh /usr/local/libexec/dmboats-renew-keystore
systemctl daemon-reload
if [[ ! -s /etc/dmboats/keystore.p12 ]]; then
    /usr/local/libexec/dmboats-renew-keystore
fi

sudoers=$(mktemp /etc/sudoers.d/.dmboats-deploy.XXXXXX)
trap 'rm -f "$sudoers"' EXIT
printf '%s\n' 'dmboats-deploy ALL=(root) NOPASSWD: /usr/local/libexec/dmboats-deploy ""' > "$sudoers"
chmod 440 "$sudoers"
visudo -cf "$sudoers"
mv -Tf "$sudoers" /etc/sudoers.d/dmboats-deploy

printf 'restrict,command="/usr/bin/sudo -n /usr/local/libexec/dmboats-deploy" %s\n' "$public_key" \
    > /home/dmboats-deploy/.ssh/authorized_keys
chown dmboats-deploy:dmboats-deploy /home/dmboats-deploy/.ssh/authorized_keys
chmod 600 /home/dmboats-deploy/.ssh/authorized_keys
