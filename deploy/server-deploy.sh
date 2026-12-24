#!/bin/sh
# Forced command of the CI deploy key (see the CI/CD instructions). Lives next to docker-compose.yml and .deploy.env,
# e.g. /opt/service-tool/deploy.sh, owned by root and not writable by the deploy user. authorized_keys line:
#   command="/opt/service-tool/deploy.sh",restrict ssh-ed25519 AAAA... gitlab-ci-deploy
#
# Accepts only: deploy <service>...   (services from the list below, in start order)
# Pulls the services' images and recreates only them, then waits until their healthchecks pass.

set -eu

ALLOWED="root-service security-service chats-service notification-service frontend"
WAIT_TIMEOUT=300

cd "$(dirname "$0")"

# shellcheck disable=SC2086
set -- ${SSH_ORIGINAL_COMMAND:-}
if [ "${1:-}" != "deploy" ] || [ $# -lt 2 ]; then
    echo "usage: deploy <service>..." >&2
    exit 2
fi
shift
for svc in "$@"; do
    case " $ALLOWED " in
        *" $svc "*) ;;
        *) echo "service not allowed: $svc" >&2; exit 2 ;;
    esac
done

compose() {
    docker compose --env-file .deploy.env "$@"
}

compose pull --quiet "$@"
if compose up -d --no-deps --wait --wait-timeout "$WAIT_TIMEOUT" "$@"; then
    compose ps "$@"
    exit 0
fi
compose ps "$@" >&2
echo "not healthy after ${WAIT_TIMEOUT}s: $* (see docker compose logs on the server)" >&2
exit 1
