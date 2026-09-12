#!/bin/bash
# Проверка Kotlin ошибок компиляции
# Для использования в Claude Code hooks

set -o pipefail

# Получаем изменённые Kotlin файлы
MODIFIED_FILES=$(git diff --name-only HEAD 2>/dev/null | grep '\.kt$' || true)

if [ -z "$MODIFIED_FILES" ]; then
    echo '{"status":"ok","message":"No modified Kotlin files"}'
    exit 0
fi

# Определяем какие source sets затронуты
COMMON_CHANGED=$(echo "$MODIFIED_FILES" | grep "commonMain" || true)
ANDROID_CHANGED=$(echo "$MODIFIED_FILES" | grep "androidMain" || true)
IOS_CHANGED=$(echo "$MODIFIED_FILES" | grep "iosMain" || true)

TASKS=""
if [ -n "$COMMON_CHANGED" ] || [ -n "$ANDROID_CHANGED" ]; then
    TASKS="compileDebugKotlinAndroid"
fi

if [ -z "$TASKS" ]; then
    # Если только iOS изменения, всё равно проверяем Android (общий код)
    TASKS="compileDebugKotlinAndroid"
fi

# Запускаем компиляцию и собираем ошибки
OUTPUT=$(./gradlew $TASKS --daemon --quiet 2>&1) || true
ERRORS=$(echo "$OUTPUT" | grep -E "^e: " | head -10 || true)
WARNINGS=$(echo "$OUTPUT" | grep -E "^w: " | head -5 || true)

if [ -n "$ERRORS" ]; then
    echo "⚠️ Kotlin compilation errors found:"
    echo ""
    echo "$ERRORS" | while read line; do
        # Извлекаем путь и сообщение
        echo "  $line"
    done
    echo ""
    echo "Modified files: $(echo "$MODIFIED_FILES" | wc -l | tr -d ' ')"
    exit 0  # Не блокируем, просто сообщаем
fi

if [ -n "$WARNINGS" ]; then
    echo "✅ Compilation OK with warnings:"
    echo "$WARNINGS"
    exit 0
fi

echo "✅ Kotlin compilation successful"
exit 0
