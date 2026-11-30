#!/bin/bash
# mostra erros de compilação com a linha de código, opcionalmente filtrando por arquivo
cd "$(dirname "$0")/.."
./gradlew compileJava -PofflineAssets --console=plain -q > /tmp/gradle.out 2>&1; grep -q "FAILURE\|What went wrong" /tmp/gradle.out && ! grep -q "error:" /tmp/gradle.out && { echo GRADLE_FAILED; grep -A5 "What went wrong" /tmp/gradle.out; }; grep -E "error:" -A2 /tmp/gradle.out | sed "s|$(pwd)/src/main/java/com/fiskmods/heroes/||" > /tmp/errfull.txt
grep -E "^[a-zA-Z].*error:" /tmp/errfull.txt | awk '!seen[$0]++' > /tmp/err.txt
echo "TOTAL $(wc -l < /tmp/err.txt)"
if [ -n "$1" ]; then grep -A2 "^$1" /tmp/errfull.txt | grep -v "^--" | awk '!seen[$0]++' | cut -c1-220; else cut -d: -f1 /tmp/err.txt | sort | uniq -c | sort -rn | head -40; fi
