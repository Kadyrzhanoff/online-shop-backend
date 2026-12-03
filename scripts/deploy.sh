#!/usr/bin/env bash

set -Eeuo pipefail

PROJECT_DIR="$HOME/projects/online-shop-backend"
BACKUP_DIR="$HOME/backups"
DEPLOY_SHA="${1:?Commit SHA is required}"

cd "$PROJECT_DIR"

echo "=== Checking repository ==="

if [[ -n "$(git status --porcelain)" ]]; then
    echo "ERROR: Working directory is not clean"
    exit 1
fi

echo "=== Fetching latest changes ==="

git fetch origin main

if [[ "$DEPLOY_SHA" != "$(git rev-parse origin/main)" ]]; then
    echo "ERROR: Commit is no longer the latest main commit"
    exit 1
fi

echo "=== Creating database backup ==="

umask 077
mkdir -p "$BACKUP_DIR"
chmod 700 "$BACKUP_DIR"

BACKUP_FILE="$BACKUP_DIR/online_shop_$(date -u +%Y%m%d_%H%M%S).dump"

sudo -n docker compose exec -T postgres \
    pg_dump -U online_shop -d online_shop -Fc \
    < /dev/null > "$BACKUP_FILE"

sudo -n docker compose exec -T postgres \
    pg_restore -l < "$BACKUP_FILE" > /dev/null

echo "Backup created: $BACKUP_FILE"

echo "=== Saving current Docker image ==="

CURRENT_SHA=$(git rev-parse --short HEAD)

sudo -n docker image tag \
    online-shop-backend-backend:latest \
    "online-shop-backend-backend:rollback-$CURRENT_SHA"

echo "=== Updating source code ==="

git switch main
git merge --ff-only "$DEPLOY_SHA"

echo "=== Building backend ==="

sudo -n docker compose build backend

echo "=== Restarting backend ==="

sudo -n docker compose up -d --no-deps backend

echo "=== Checking application health ==="

for attempt in {1..30}; do
    if curl --fail --silent --max-time 5 \
        http://127.0.0.1:8081/swagger-ui/index.html \
        > /dev/null; then

        echo "=== Deployment successful ==="
        sudo -n docker compose ps
        exit 0
    fi

    echo "Waiting for backend: attempt $attempt/30"
    sleep 5
done

echo "ERROR: Backend failed health check"

sudo -n docker compose logs --tail=100 backend

exit 1