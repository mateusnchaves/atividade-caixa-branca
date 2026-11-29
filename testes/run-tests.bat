@echo off
REM Compila e executa as duas baterias de teste (original e revisado) no Windows.
REM Uso: testes\run-tests.bat  (ou duplo clique no arquivo)
REM Requer um JDK 11 ou superior. Se o javac nao estiver no PATH, o script procura
REM em JAVA_HOME, no JDK que acompanha o Apache NetBeans e nas pastas usuais de instalacao.
REM As evidencias desta execucao sao gravadas em evidencias\windows\
setlocal
chcp 65001 > nul
cd /d "%~dp0.."
set "OPCOES_JAVA=-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"
set "EVID=evidencias\windows"
if not exist "%EVID%" mkdir "%EVID%"
if exist "%EVID%\ERRO.txt" del "%EVID%\ERRO.txt"

where javac > nul 2>&1
if errorlevel 1 call :procurar_jdk
where javac > nul 2>&1
if errorlevel 1 (
  echo ERRO: JDK nao encontrado. Instale um JDK 11+ ou defina JAVA_HOME e tente novamente. > "%EVID%\ERRO.txt"
  type "%EVID%\ERRO.txt"
  pause
  exit /b 1
)

if exist build rmdir /s /q build
mkdir build\original build\revisado 2> nul

echo ^>^> JDK utilizado
javac -version > "%EVID%\compilacao.txt" 2>&1
type "%EVID%\compilacao.txt"

echo ^>^> Compilando ORIGINAL + testes
javac --release 11 -encoding UTF-8 -d build\original original\ProcessadorPedidos.java testes\comum\Verificador.java testes\original\TestesOriginal.java >> "%EVID%\compilacao.txt" 2>&1
if errorlevel 1 (
  type "%EVID%\compilacao.txt"
  pause
  exit /b 1
)

echo ^>^> Compilando REVISADO + testes
javac --release 11 -encoding UTF-8 -Xlint:all -d build\revisado revisado\FormaPagamento.java revisado\ProcessadorPedidos.java testes\comum\Verificador.java testes\revisado\TestesRevisado.java >> "%EVID%\compilacao.txt" 2>&1
if errorlevel 1 (
  type "%EVID%\compilacao.txt"
  pause
  exit /b 1
)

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
pause
exit /b %COD_REVISADO%

REM ---------------------------------------------------------------------------
REM Procura um JDK fora do PATH e, se achar, coloca a pasta bin dele no PATH.
:procurar_jdk
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
  set "PATH=%JAVA_HOME%\bin;%PATH%"
  exit /b 0
)
if exist "%ProgramFiles%\Apache NetBeans\jdk\bin\javac.exe" (
  set "PATH=%ProgramFiles%\Apache NetBeans\jdk\bin;%PATH%"
  exit /b 0
)
for /d %%D in ("%ProgramFiles%\Java\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Microsoft\jdk*" "%ProgramFiles%\Zulu\zulu*" "%ProgramFiles%\Amazon Corretto\jdk*" "%USERPROFILE%\.jdks\*") do (
  if exist "%%~D\bin\javac.exe" (
    set "PATH=%%~D\bin;%PATH%"
    exit /b 0
  )
)
exit /b 0
