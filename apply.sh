#!/usr/bin/env bash
# Применяет мод eldosgram к чистому клону DrKLO/Telegram.
# Использование: ./apply.sh /путь/к/клону/Telegram
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TARGET="${1:-}"

if [ -z "$TARGET" ]; then
    echo "Использование: $0 /путь/к/клону/Telegram" >&2
    exit 1
fi

EXPECTED_SHA="$(cat "$SCRIPT_DIR/UPSTREAM_COMMIT.txt" | tr -d '[:space:]')"
cd "$TARGET"
CURRENT_SHA="$(git rev-parse HEAD)"

if [ "$CURRENT_SHA" != "$EXPECTED_SHA" ]; then
    echo "Внимание: ожидался коммит $EXPECTED_SHA, а в этой папке сейчас $CURRENT_SHA." >&2
    echo "Патч рассчитан именно на коммит $EXPECTED_SHA. Если он не применится, склонируйте:" >&2
    echo "  git clone https://github.com/DrKLO/Telegram.git && cd Telegram && git checkout $EXPECTED_SHA" >&2
fi

git apply --binary --check "$SCRIPT_DIR/patches/0001-eldosgram.patch"
git apply --binary "$SCRIPT_DIR/patches/0001-eldosgram.patch"
echo "Готово: мод eldosgram применён в $TARGET"
