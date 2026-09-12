#!/bin/bash
# Скрипт для проверки изменённых Kotlin файлов
# Использование: ./scripts/check-modified.sh

set -e

echo "🔍 Получаю список изменённых Kotlin файлов..."
MODIFIED_FILES=$(git diff --name-only HEAD | grep '\.kt$' || true)

if [ -z "$MODIFIED_FILES" ]; then
    echo "✅ Нет изменённых Kotlin файлов"
    exit 0
fi

echo "📝 Изменённые файлы:"
echo "$MODIFIED_FILES" | while read file; do
    echo "   - $file"
done

echo ""
echo "🔨 Запускаю инкрементальную компиляцию..."

# Определяем какие source sets затронуты
COMMON_CHANGED=$(echo "$MODIFIED_FILES" | grep "commonMain" || true)
ANDROID_CHANGED=$(echo "$MODIFIED_FILES" | grep "androidMain" || true)
IOS_CHANGED=$(echo "$MODIFIED_FILES" | grep "iosMain" || true)

TASKS=""

if [ -n "$COMMON_CHANGED" ] || [ -n "$ANDROID_CHANGED" ]; then
    TASKS="$TASKS compileDebugKotlinAndroid"
fi

if [ -n "$COMMON_CHANGED" ] || [ -n "$IOS_CHANGED" ]; then
    TASKS="$TASKS compileKotlinIosSimulatorArm64"
fi

if [ -z "$TASKS" ]; then
    TASKS="compileDebugKotlinAndroid"
fi

echo "📦 Задачи: $TASKS"
echo ""

# Запускаем Gradle с daemon для быстроты
./gradlew $TASKS --daemon --parallel 2>&1 | grep -E "(error:|warning:|BUILD|FAILED|SUCCESS)" || true

echo ""
echo "✅ Проверка завершена"
