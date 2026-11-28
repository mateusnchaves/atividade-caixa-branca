@echo off
REM Compila e executa as duas baterias de teste (original e revisado) no Windows.
REM Uso (a partir da raiz do repositorio):  testes\run-tests.bat
REM Requer apenas JDK 11 ou superior (javac e java no PATH).
setlocal
chcp 65001 > nul
cd /d "%~dp0.."
set "OPCOES_JAVA=-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"
if exist build rmdir /s /q build
mkdir build\original build\revisado 2> nul
if not exist evidencias mkdir evidencias

echo ^>^> Compilando ORIGINAL + testes
javac --release 11 -encoding UTF-8 -d build\original original\ProcessadorPedidos.java testes\comum\Verificador.java testes\original\TestesOriginal.java || exit /b 1

echo ^>^> Compilando REVISADO + testes
javac --release 11 -encoding UTF-8 -Xlint:all -d build\revisado revisado\FormaPagamento.java revisado\ProcessadorPedidos.java testes\comum\Verificador.java testes\revisado\TestesRevisado.java || exit /b 1

echo ^>^> Executando bateria do ORIGINAL (falhas aqui demonstram defeitos do legado)
java %OPCOES_JAVA% -cp build\original TestesOriginal evidencias\resultado_testes_original.md > evidencias\saida_testes_original.txt
set COD_ORIGINAL=%ERRORLEVEL%
type evidencias\saida_testes_original.txt

echo ^>^> Executando bateria do REVISADO
java %OPCOES_JAVA% -cp build\revisado TestesRevisado evidencias\resultado_testes_revisado.md > evidencias\saida_testes_revisado.txt
set COD_REVISADO=%ERRORLEVEL%
type evidencias\saida_testes_revisado.txt

echo.
echo Falhas no ORIGINAL: %COD_ORIGINAL% (esperado maior que 0: defeitos do legado)
echo Falhas no REVISADO: %COD_REVISADO% (esperado = 0)
exit /b %COD_REVISADO%
