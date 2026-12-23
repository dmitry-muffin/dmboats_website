#!/bin/bash
set -euo pipefail
umask 022

app=/opt/dmboats
legacy=/root/site/dmboats_website
old_hook=/etc/letsencrypt/renewal-hooks/post/update-keystore.sh
new_hook=/etc/letsencrypt/renewal-hooks/deploy/dmboats-keystore
exec 9>/run/lock/dmboats-deploy.lock
flock -w 120 9

incoming=$(mktemp "$app/.incoming.XXXXXX")
trap 'rm -f "$incoming" "$app/.current.jar"' EXIT
# The forced SSH command accepts exactly one JAR on stdin, with a 160 MiB limit.
head -c 167772161 > "$incoming"
if (( $(stat -c %s "$incoming") > 167772160 )); then
    echo "Artifact exceeds the upload limit" >&2
    exit 1
fi
jar tf "$incoming" | grep '^BOOT-INF/classes/' >/dev/null
release="$app/releases/$(sha256sum "$incoming" | cut -d ' ' -f 1).jar"
chmod 644 "$incoming"
mv -f "$incoming" "$release"

previous=$(readlink "$app/current.jar" || true)
legacy_pid=
if [[ -z "$previous" ]]; then
    legacy_pid=$(ss -H -ltnp 'sport = :443' | sed -n 's/.*"java",pid=\([0-9]*\).*/\1/p')
    if [[ -n "$legacy_pid" ]]; then
        [[ "$legacy_pid" =~ ^[0-9]+$ && $(readlink "/proc/$legacy_pid/cwd") == "$legacy" ]]
        kill -TERM "$legacy_pid"
        for ((attempt=0; attempt<30; attempt++)); do
            kill -0 "$legacy_pid" 2>/dev/null || break
            sleep 1
        done
        if kill -0 "$legacy_pid" 2>/dev/null; then
            echo "Legacy Java process did not stop" >&2
            exit 1
        fi
    fi
fi

switch_release() {
    ln -s "$1" "$app/.current.jar"
    mv -Tf "$app/.current.jar" "$app/current.jar"
}

healthy() {
    for ((attempt=0; attempt<35; attempt++)); do
        if systemctl is-active --quiet dmboats.service &&
           curl --noproxy '*' --fail --silent --max-time 2 --resolve dmboat.ru:443:127.0.0.1 \
                https://dmboat.ru/ >/dev/null; then
            return 0
        fi
        sleep 2
    done
    return 1
}

switch_release "$release"
if systemctl restart dmboats.service && healthy; then
    systemctl enable dmboats.service
    if [[ -z "$previous" ]]; then
        # The production service now reads the external PKCS#12.
        install -m 755 /usr/local/libexec/dmboats-renew-keystore "$new_hook"
        if [[ -e "$old_hook" ]]; then
            mv "$old_hook" /etc/dmboats/legacy-post-hook.disabled
        fi
    fi
    find "$app/releases" -maxdepth 1 -type f -name '*.jar' \
        ! -path "$release" ! -path "$previous" -delete
    echo "Deployed $(basename "$release")"
    exit 0
fi

echo "New release failed the HTTPS check. Restoring the previous version." >&2
echo "Inspect journalctl -u dmboats.service on the server for details." >&2
systemctl stop dmboats.service
if [[ -n "$previous" ]]; then
    switch_release "$previous"
    systemctl start dmboats.service
    healthy || echo "Previous release failed the HTTPS check" >&2
else
    rm -f "$app/current.jar"
    if [[ -n "$legacy_pid" ]]; then
        systemd-run --working-directory="$legacy" --unit=dmboats-legacy-rollback \
            /usr/bin/mvn spring-boot:run
    fi
fi
exit 1
