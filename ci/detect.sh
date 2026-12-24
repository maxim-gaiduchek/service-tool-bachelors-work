#!/bin/sh
# Generates the child pipeline (stdout) with jobs only for the affected modules.
#
# Modes:
#   merge request          -> tests / checks against the MR diff base, no images, no deploy
#   push to main / dev     -> tests, images, deploy; each service is compared with the revision label of its
#                             floating tag (latest / dev) = the last successful deploy of this branch
#   web on main / dev      -> the same; FORCE_ALL=true takes every module
#   web on another branch  -> tests / checks of every module
#
# Needs: git with the full history (GIT_DEPTH=0); for main / dev also skopeo + jq logged in to the registry
# (REGISTRY_AUTH_FILE). Local dry run without the registry:
#   CI_PIPELINE_SOURCE=merge_request_event CI_MERGE_REQUEST_DIFF_BASE_SHA=<sha> sh ci/detect.sh

set -eu
cd "$(git rev-parse --show-toplevel)"
. ./ci/affected.sh

SOURCE=${CI_PIPELINE_SOURCE:-push}
BRANCH=${CI_COMMIT_BRANCH:-}
FORCE_ALL=${FORCE_ALL:-false}
IMAGE_PREFIX=${CI_REGISTRY_IMAGE:-registry.gitlab.com/your-group/service-tool}

DEPLOY_ENV=""
FLOAT_TAG=""
if [ "$SOURCE" != "merge_request_event" ]; then
    case "$BRANCH" in
        main) DEPLOY_ENV=production; FLOAT_TAG=latest ;;
        dev) DEPLOY_ENV=development; FLOAT_TAG=dev ;;
    esac
fi

# Revision of the image under the floating tag; empty when the tag or the label is missing.
deployed_revision() {
    skopeo inspect --config "docker://$IMAGE_PREFIX/$1:$FLOAT_TAG" 2>/dev/null \
        | jq -r '.config.Labels["org.opencontainers.image.revision"] // empty' 2>/dev/null || true
}

# Base commit of a service, empty = take it.
base_of() {
    if [ "$SOURCE" = "merge_request_event" ]; then
        echo "${CI_MERGE_REQUEST_DIFF_BASE_SHA:-}"
    elif [ -n "$DEPLOY_ENV" ]; then
        deployed_revision "$1"
    fi
}

take_all=false
if [ "$FORCE_ALL" = "true" ]; then
    take_all=true
elif [ "$SOURCE" != "merge_request_event" ] && [ -z "$DEPLOY_ENV" ]; then
    take_all=true
fi

AFFECTED=""
LINT_BASE=""
for svc in $ALL_SERVICES; do
    base=$(base_of "$svc")
    if [ "$svc" = "frontend" ]; then
        LINT_BASE=$base
    fi
    if [ "$take_all" = "true" ]; then
        echo "$svc: taken (FORCE_ALL or manual run)" >&2
        AFFECTED="$AFFECTED $svc"
    elif is_affected "$svc" "$base"; then
        AFFECTED="$AFFECTED $svc"
    fi
done
AFFECTED=$(echo "$AFFECTED" | xargs)
echo "Affected: ${AFFECTED:-none}; environment: ${DEPLOY_ENV:-none}" >&2

# ---------------------------------------------------------------------------------------------------- child pipeline
cat <<EOF
include:
  - local: ci/child-templates.yml

variables:
  AFFECTED_SERVICES: "$AFFECTED"
EOF

if [ -z "$AFFECTED" ]; then
    cat <<'EOF'

nothing-affected:
  extends: .nothing-affected
EOF
    exit 0
fi

IMAGE_JOBS=""
for svc in $AFFECTED; do
    if [ "$svc" = "frontend" ]; then
        if ! commit_exists "$LINT_BASE"; then
            LINT_BASE=""
        fi
        cat <<EOF

frontend:check:
  extends: .frontend-check
  variables:
    LINT_BASE: "$LINT_BASE"
EOF
        if [ -n "$DEPLOY_ENV" ]; then
            cat <<'EOF'

image:frontend:
  extends: .image
  needs: ["frontend:check"]
  variables:
    SERVICE: frontend
EOF
            IMAGE_JOBS="$IMAGE_JOBS image:frontend"
        fi
        continue
    fi

    template=.backend-it
    if [ "$svc" = "notification-service" ]; then
        template=.backend-test
    fi
    cat <<EOF

test:$svc:
  extends: $template
  variables:
    SERVICE: $svc
EOF
    if [ -n "$DEPLOY_ENV" ]; then
        cat <<EOF

image:$svc:
  extends: .image
  needs: ["test:$svc"]
  variables:
    SERVICE: $svc
EOF
        IMAGE_JOBS="$IMAGE_JOBS image:$svc"
    fi
done

if [ -n "$DEPLOY_ENV" ]; then
    needs=$(for j in $IMAGE_JOBS; do printf '"%s", ' "$j"; done | sed 's/, $//')
    cat <<EOF

deploy:$DEPLOY_ENV:
  extends: .deploy
  needs: [$needs]
  environment:
    name: $DEPLOY_ENV
  resource_group: $DEPLOY_ENV
  variables:
    DEPLOY_SERVICES: "$AFFECTED"
    FLOAT_TAG: $FLOAT_TAG
EOF
fi
