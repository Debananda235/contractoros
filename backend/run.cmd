@echo off
cd /d "%~dp0"

call detect-java.cmd
if errorlevel 1 exit /b 1

REM Load .env and auto-use dev profile if no DB config
set "USE_DEV=0"
if /i "%1"=="-Dev" set "USE_DEV=1"

if exist ".env" (
  for /f "usebackq eol=# tokens=1,* delims==" %%a in (".env") do (
    if not "%%a"=="" set "%%a=%%b"
  )
)

if "%USE_DEV%"=="0" (
  if not exist ".env" if not exist "application-local.yml" (
    echo No .env found - starting with H2 dev database
    set "USE_DEV=1"
  )
)

if "%USE_DEV%"=="1" (
  echo Profile: dev ^(H2 database - no PostgreSQL needed^)
  call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
) else (
  echo Profile: postgres
  call mvnw.cmd spring-boot:run
)
