@echo off
setlocal
set "MVN=%~dp0.tools\maven\apache-maven-3.9.9\bin\mvn.cmd"
set "ARGS=-Dspring-boot.run.arguments=--app.demo-data.seed=true"

if exist "%MVN%" (
  call "%MVN%" spring-boot:run %ARGS%
  exit /b %ERRORLEVEL%
)

where mvn >nul 2>nul
if %ERRORLEVEL%==0 (
  call mvn spring-boot:run %ARGS%
  exit /b %ERRORLEVEL%
)

echo Maven not found. Extract .tools\apache-maven-3.9.9-bin.full.zip to .tools\maven or install Maven on PATH.
exit /b 1
