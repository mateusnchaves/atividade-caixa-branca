@echo off
REM Compila e executa as duas baterias de teste (original e revisado) no Windows.
REM Uso: testes\run-tests.bat  (ou duplo clique no arquivo)
REM Requer apenas JDK 11 ou superior (javac e java no PATH).
REM As evidencias desta execucao sao gravadas em evidencias\windows\
setlocal
chcp 65001 > nul
cd /d "%~dp0.."
set "OPCOES_JAVA=-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"
set "EVID=evidencias\windows"
if not exist "%EVID%" mkdir "%EVID%"

where javac > nul 2>&1
if errorlevel 1 (
  echo ERRO: javac nao encontrado no PATH. Instale um JDK 11+ e tente novamente. > "%EVID%\ERRO.txt"
  type "%EVID%\ERRO.txt"
  exit /b 1
)

if exist build rmdir /s /q build
mkdir build\original build\revisado 2> nul

echo ^>^> Compilando ORIGINAL + testes
javac --release 11 -encoding UTF-8 -d build\original original\ProcessadorPedidos.java testes\comum\Verificador.java testes\original\TestesOriginal.java > "%EVID%\compilacao.txt" 2>&1 || (type "%EVID%\compilacao.txt" & exit /b 1)

echo ^>^> Compilando REVISADO + testes
javac --release 11 -encoding UTF-8 -Xlint:all -d build\revisado revisado\FormaPagamento.java revisado\ProcessadorPedidos.java testes\comum\Verificador.java testes\revisado\TestesRevisado.java >> "%EVID%\compilacao.txt" 2>&1 || (type "%EVID%\compilacao.txt" & exit /b 1)

echo ^>^> Executando bateria do ORIGINAL (falhas aqui demonstram defeitos do legado)
java %OPCOES_JAVA% -cp build\original TestesOriginal "%EVID%\resultado_testes_original.md" > "%EVID%\saida_testes_original.txt"
set COD_ORIGINAL=%ERRORLEVEL%
type "%EVID%\saida_testes_original.txt"

echo ^>^> Executando bateria do REVISADO
java %OPCOES_JAVA% -cp build\revisado TestesRevisado "%EVID%\resultado_testes_revisado.md" > "%EVID%\saida_testes_revisado.txt"
set COD_REVISADO=%ERRORLEVEL%
type "%EVID%\saida_testes_revisado.txt"

echo.
echo Falhas no ORIGINAL: %COD_ORIGINAL% (esperado maior que 0: defeitos do legado)
echo Falhas no REVISADO: %COD_REVISADO% (esperado = 0)
echo Evidencias gravadas em %EVID%\
exit /b %COD_REVISADO%
