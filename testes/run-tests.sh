#!/usr/bin/env bash
# Compila e executa as duas baterias de teste (original e revisado).
# Uso (a partir da raiz do repositório):  bash testes/run-tests.sh
# Requer apenas JDK 11 ou superior (javac e java no PATH).
set -u
cd "$(dirname "$0")/.."
RAIZ="$(pwd)"
BUILD="$RAIZ/build"
OPCOES_JAVA="-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"
rm -rf "$BUILD" && mkdir -p "$BUILD/original" "$BUILD/revisado" "$RAIZ/evidencias"

echo ">> Compilando ORIGINAL + testes"
javac --release 11 -encoding UTF-8 -d "$BUILD/original" \
  original/ProcessadorPedidos.java testes/comum/Verificador.java testes/original/TestesOriginal.java || exit 1

echo ">> Compilando REVISADO + testes"
javac --release 11 -encoding UTF-8 -Xlint:all -d "$BUILD/revisado" \
  revisado/*.java testes/comum/Verificador.java testes/revisado/TestesRevisado.java || exit 1

echo ">> Executando bateria do ORIGINAL (falhas aqui demonstram defeitos do legado)"
java $OPCOES_JAVA -cp "$BUILD/original" TestesOriginal evidencias/resultado_testes_original.md \
  | tee evidencias/saida_testes_original.txt
COD_ORIGINAL=${PIPESTATUS[0]}

echo ">> Executando bateria do REVISADO"
java $OPCOES_JAVA -cp "$BUILD/revisado" TestesRevisado evidencias/resultado_testes_revisado.md \
  | tee evidencias/saida_testes_revisado.txt
COD_REVISADO=${PIPESTATUS[0]}

echo
echo "Falhas no ORIGINAL: $COD_ORIGINAL (esperado > 0: defeitos do legado)"
echo "Falhas no REVISADO: $COD_REVISADO (esperado = 0)"
exit "$COD_REVISADO"
