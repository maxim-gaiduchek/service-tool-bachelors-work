#!/bin/sh
# Which deployable modules are affected by the changes between two commits.
#
# A backend service is affected by its own folder, every common-* module it depends on (any scope, transitively, read
# from the poms) and the root pom.xml; the frontend by frontend/. A missing base (first run, lost tag, commit not in the
# history after a force push) means "affected".
#
# Used by ci/detect.sh (sourced) and runnable by hand:
#   sh ci/affected.sh <base-sha> [head]       -> affected services, one per line
#   sh ci/affected.sh --paths <service>       -> paths that affect the service

BACKEND_SERVICES="security-service root-service chats-service notification-service"
ALL_SERVICES="$BACKEND_SERVICES frontend"

# Direct common-* dependencies of a module, from its pom.xml (the module's own artifactId is skipped).
direct_common_deps() {
    grep -o '<artifactId>common-[a-z-]*</artifactId>' "$1/pom.xml" \
        | sed 's#<artifactId>\(.*\)</artifactId>#\1#' \
        | grep -vx "$1" \
        | sort -u
}

# All common-* modules a module depends on, transitively.
common_deps() {
    _todo=$(direct_common_deps "$1")
    _done=""
    while [ -n "$_todo" ]; do
        _next=""
        for _m in $_todo; do
            case " $_done " in *" $_m "*) continue ;; esac
            _done="$_done $_m"
            _next="$_next $(direct_common_deps "$_m")"
        done
        _todo=$(echo "$_next" | xargs)
    done
    echo "$_done" | tr ' ' '\n' | sed '/^$/d' | sort -u
}

# Path prefixes whose changes affect a service.
service_paths() {
    if [ "$1" = "frontend" ]; then
        echo "frontend/"
        return
    fi
    echo "$1/"
    echo "pom.xml"
    for _d in $(common_deps "$1"); do
        echo "$_d/"
    done
}

# 0 if the commit exists in the local history.
commit_exists() {
    [ -n "$1" ] && git cat-file -e "$1^{commit}" 2>/dev/null
}

# 0 if the service is affected between base and head. Prints the reason to stderr.
is_affected() {
    _svc=$1
    _base=$2
    _head=${3:-HEAD}
    if ! commit_exists "$_base"; then
        echo "$_svc: affected (no usable base: '${_base:-none}')" >&2
        return 0
    fi
    _changed=$(git diff --name-only "$_base" "$_head")
    for _p in $(service_paths "$_svc"); do
        if echo "$_changed" | grep -q "^$(echo "$_p" | sed 's/\./\\./g')"; then
            echo "$_svc: affected (changes in $_p since ${_base})" >&2
            return 0
        fi
    done
    echo "$_svc: not affected since ${_base}" >&2
    return 1
}

if [ "$(basename -- "$0")" = "affected.sh" ]; then
    set -eu
    cd "$(git rev-parse --show-toplevel)"
    if [ "${1:-}" = "--paths" ]; then
        service_paths "$2"
        exit 0
    fi
    for s in $ALL_SERVICES; do
        if is_affected "$s" "${1:-}" "${2:-HEAD}"; then
            echo "$s"
        fi
    done
fi
