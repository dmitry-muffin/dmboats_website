# CI/CD DMBoats

GitHub Actions запускает `clean verify` на Java 17 при push и pull request.
После успешной сборки коммита из `master` отдельная задача скачивает тот же JAR
и передаёт его на сервер по SSH.

## Подключение GitHub

1. В настройках репозитория создайте окружение `production` и разрешите
   выкладку в него только из ветки `master`.
2. Добавьте секрет окружения `DEPLOY_SSH_KEY` со значением закрытого ключа
   выделенной учётной записи `dmboats-deploy`. При установленном и
   авторизованном GitHub CLI это можно сделать так:

   ```sh
   gh secret set DEPLOY_SSH_KEY --env production --repo dmitry-muffin/dmboats_website \
     < ~/.ssh/dmboats-actions-ed25519
   ```

3. Отправьте коммит с workflow в `master` и проверьте запуск в разделе Actions.

Ключ разрешает только запуск серверного обработчика выкладки. Пароль root
и параметры SMTP в GitHub не требуются.

## Сервер

Первичная установка принимает открытый ключ формата `ssh-ed25519 BASE64`
без комментария:

```sh
bash install-server.sh "$(cut -d ' ' -f1,2 dmboats-actions-ed25519.pub)"
```

Установка читает действующие SMTP-настройки из старой копии сайта и создаёт
`/etc/dmboats/application.properties` и `/etc/dmboats/keystore.p12`.
До первого деплоя продолжает работать прежний процесс.

При выкладке JAR сохраняется в `/opt/dmboats/releases`, а `current.jar`
переключается на новый релиз. Служба `dmboats.service` запускает JAR
отдельным пользователем. Если сайт не отвечает по HTTPS, скрипт восстанавливает
предыдущий JAR. При неудачной первой выкладке скрипт запускает прежнее
Maven-приложение, если останавливал его.

После первого успешного деплоя сертификат подключает Certbot deploy-хук
`/etc/letsencrypt/renewal-hooks/deploy/dmboats-keystore`. Он собирает новое
PKCS#12 во временном файле, заменяет хранилище и перезапускает службу.
Таймер Certbot продолжает действовать.

Диагностика на сервере:

```sh
systemctl status dmboats.service
journalctl -u dmboats.service -n 100 --no-pager
readlink /opt/dmboats/current.jar
```
