@echo off
rem =====================================================================
rem Executavel do Sistema de Distribuicao e Representacao Comercial.
rem Compila automaticamente quando o .jar estiver ausente ou desatualizado.
rem
rem Uso:
rem   executar.bat              - compila se necessario e abre o sistema
rem   executar.bat --rebuild    - forca recompilacao antes de abrir
rem =====================================================================
setlocal EnableExtensions
cd /d "%~dp0"

set "JAR=target\distribuicao-comercial.jar"
set "BUILD=0"

where java >nul 2>nul
if errorlevel 1 (
    echo Erro: o Java 17 ou superior nao esta instalado ou nao esta no PATH.
    pause
    exit /b 1
)

if not exist "%JAR%" set "BUILD=1"
if /I "%~1"=="--rebuild" set "BUILD=1"

if "%BUILD%"=="0" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$jar = Get-Item -LiteralPath '%JAR%'; $novos = @(Get-ChildItem -LiteralPath 'src' -Recurse -File) + @(Get-Item -LiteralPath 'pom.xml') | Where-Object { $_.LastWriteTime -gt $jar.LastWriteTime } | Select-Object -First 1; if ($novos) { exit 1 } else { exit 0 }"
    if errorlevel 1 set "BUILD=1"
)

if "%BUILD%"=="1" (
    echo Compilando o sistema...
    call mvnw.cmd -q clean package
    if errorlevel 1 (
        echo Erro: falha na compilacao. Execute "mvnw.cmd clean package" para ver os detalhes.
        pause
        exit /b 1
    )
)

if /I "%~1"=="--rebuild" (
    set "ARGS="
) else (
    set "ARGS=%*"
)

java -jar "%JAR%" %ARGS%
if errorlevel 1 pause
endlocal
