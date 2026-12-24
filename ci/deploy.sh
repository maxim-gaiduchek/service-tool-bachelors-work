#!/bin/sh
# Deploys services to one environment and moves their floating tag.
#
#   DEPLOY_SERVICES  services in start order (backend first, frontend last)
#   FLOAT_TAG        latest (production) / dev (development) - the tag the server's compose runs
#   SOURCE_TAG       image tag = commit sha to deploy (default: the commit sha; the rollback job passes an older sha)
#   ALLOW_OLDER      true only for the rollback job: deploy even if the environment runs a newer commit
#   SSH_PRIVATE_KEY, SSH_KNOWN_HOSTS (File variables), SSH_HOST, SSH_USER - scoped to the environment
#
# Steps: skip services whose floating tag already runs a newer commit (an older pipeline finished last) -> remember the
# current digest of every floating tag -> point the floating tags to SOURCE_TAG -> the server pulls and starts the
# services and waits until they are healthy (server-deploy.sh, forced command). If that fails, the floating tags go back
# to the remembered digests, the server starts them again and the job fails.
# Needs git with the full history, skopeo, jq and openssh-client; logs in to the registry with the job token.

set -eu

SOURCE_TAG=${SOURCE_TAG:-$CI_COMMIT_SHA}
ALLOW_OLDER=${ALLOW_OLDER:-false}
IMAGE_PREFIX=$CI_REGISTRY_IMAGE
TMP=$(mktemp -d)

# SSH_PRIVATE_KEY and SSH_KNOWN_HOSTS are File variables (paths); the host key is pinned, never scanned.
mkdir -p ~/.ssh
chmod 700 ~/.ssh
printf '%s\n' "$(tr -d '\r' < "$SSH_PRIVATE_KEY")" > ~/.ssh/id_deploy
chmod 600 ~/.ssh/id_deploy
tr -d '\r' < "$SSH_KNOWN_HOSTS" > ~/.ssh/known_hosts
cat > ~/.ssh/config <<EOF
Host $SSH_HOST
    User $SSH_USER
    IdentityFile ~/.ssh/id_deploy
    IdentitiesOnly yes
    StrictHostKeyChecking yes
    BatchMode yes
EOF

export REGISTRY_AUTH_FILE="$TMP/auth.json"
echo "$CI_REGISTRY_PASSWORD" | skopeo login --username "$CI_REGISTRY_USER" --password-stdin "$CI_REGISTRY" >/dev/null

deployed_revision() {
    skopeo inspect --config "docker://$IMAGE_PREFIX/$1:$FLOAT_TAG" 2>/dev/null \
        | jq -r '.config.Labels["org.opencontainers.image.revision"] // empty' 2>/dev/null || true
}

commit_exists() {
    [ -n "$1" ] && git cat-file -e "$1^{commit}" 2>/dev/null
}

# 0 if the environment runs a newer commit that already contains SOURCE_TAG.
is_outdated() {
    [ "$1" != "$SOURCE_TAG" ] && commit_exists "$1" && commit_exists "$SOURCE_TAG" \
        && git merge-base --is-ancestor "$SOURCE_TAG" "$1"
}

# Rollback: the old image will run against the migrations added after SOURCE_TAG.
warn_migrations() {
    _to=$2
    if ! commit_exists "$_to"; then
        _to=HEAD
    fi
    if ! commit_exists "$SOURCE_TAG"; then
        echo "WARNING: $SOURCE_TAG is not in the history, new migrations of $1 not checked" >&2
        return 0
    fi
    _paths=$(sh ci/affected.sh --paths "$1" | sed -n 's#/$#/src/main/resources/db/migration/#p')
    if [ -z "$_paths" ]; then
        return 0
    fi
    # shellcheck disable=SC2086
    _added=$(git diff --name-only --diff-filter=A "$SOURCE_TAG" "$_to" -- $_paths)
    if [ -n "$_added" ]; then
        echo "WARNING: $1 is rolled back past these migrations - the old code must work with the newer schema:" >&2
        echo "$_added" | sed 's/^/  /' >&2
    fi
}

SERVICES=""
for svc in $DEPLOY_SERVICES; do
    if ! skopeo inspect --raw "docker://$IMAGE_PREFIX/$svc:$SOURCE_TAG" >/dev/null 2>&1; then
        echo "Image $IMAGE_PREFIX/$svc:$SOURCE_TAG does not exist" >&2
        exit 1
    fi
    revision=$(deployed_revision "$svc")
    if [ "$ALLOW_OLDER" = "true" ]; then
        warn_migrations "$svc" "$revision"
    elif is_outdated "$revision"; then
        echo "$svc: skipped - :$FLOAT_TAG already runs $revision, which contains $SOURCE_TAG"
        continue
    fi
    digest=$(skopeo inspect --format '{{.Digest}}' "docker://$IMAGE_PREFIX/$svc:$FLOAT_TAG" 2>/dev/null || true)
    echo "$digest" > "$TMP/$svc"
    echo "$svc: $FLOAT_TAG was ${digest:-missing} (${revision:-no revision}), deploying :$SOURCE_TAG"
    SERVICES="$SERVICES $svc"
done
SERVICES=$(echo "$SERVICES" | xargs)

if [ -z "$SERVICES" ]; then
    echo "Nothing to deploy: the environment already runs newer commits"
    exit 0
fi

retag() {
    skopeo copy --all --quiet "docker://$IMAGE_PREFIX/$1" "docker://$IMAGE_PREFIX/$2:$FLOAT_TAG"
}

for svc in $SERVICES; do
    retag "$svc:$SOURCE_TAG" "$svc"
done

# shellcheck disable=SC2086
if ssh "$SSH_HOST" deploy $SERVICES; then
    echo "Deployed: $SERVICES (:$SOURCE_TAG as :$FLOAT_TAG)"
    exit 0
fi

echo "Deploy failed, rolling back the floating tags" >&2
restore=""
for svc in $SERVICES; do
    digest=$(cat "$TMP/$svc")
    if [ -n "$digest" ]; then
        retag "$svc@$digest" "$svc"
        restore="$restore $svc"
    else
        echo "$svc: no previous image, left on :$SOURCE_TAG" >&2
    fi
done
if [ -n "$restore" ]; then
    # shellcheck disable=SC2086
    ssh "$SSH_HOST" deploy $restore || echo "Rollback start failed as well" >&2
fi
exit 1
