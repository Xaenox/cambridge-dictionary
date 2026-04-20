#!/bin/bash
# Быстрая проверка изменённых файлов через LSP hover (без полной компиляции)
# Использование: ./scripts/quick-check.sh

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

FILES=$(git diff --name-only HEAD | grep "\.kt$" || true)

if [[ -z "$FILES" ]]; then
    echo "✅ Нет изменённых Kotlin файлов"
    exit 0
fi

echo "📋 Изменённые Kotlin файлы:"
echo ""

for file in $FILES; do
    if [[ -f "$file" ]]; then
        # Подсчёт строк и классов/функций
        LINES=$(wc -l < "$file" | tr -d ' ')
        CLASSES=$(grep -c "^[[:space:]]*\(class\|object\|interface\)" "$file" 2>/dev/null || echo "0")
        FUNCTIONS=$(grep -c "^[[:space:]]*\(fun\|suspend fun\)" "$file" 2>/dev/null || echo "0")

        echo "  📄 $file"
        echo "     Строк: $LINES | Классов: $CLASSES | Функций: $FUNCTIONS"

        # Проверка на очевидные проблемы
        TODOS=$(grep -n "TODO\|FIXME\|XXX\|HACK" "$file" 2>/dev/null || true)
        if [[ -n "$TODOS" ]]; then
            echo "     ⚠️  TODO/FIXME найдены:"
            echo "$TODOS" | head -3 | sed 's/^/        /'
        fi

        # Проверка на println (часто забывают убрать)
        PRINTLNS=$(grep -n "println\|print(" "$file" 2>/dev/null || true)
        if [[ -n "$PRINTLNS" ]]; then
            echo "     ⚠️  println найдены (debug?):"
            echo "$PRINTLNS" | head -3 | sed 's/^/        /'
        fi

        echo ""
    fi
done

echo "💡 Для полной проверки компиляции: ./scripts/check-modified.sh"
