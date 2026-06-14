@echo off
setlocal EnableDelayedExpansion

REM Auto-detect JAVA_HOME on Windows.
REM Propagates JAVA_HOME back to the caller on success.

if not "%JAVA_HOME%"=="" (
  if exist "%JAVA_HOME%\bin\java.exe" (
    endlocal & set "JAVA_HOME=%JAVA_HOME%" & exit /b 0
  )
  echo [detect-java] Ignoring invalid JAVA_HOME: "%JAVA_HOME%"
)

set "_DETECTED="

REM 1. Windows registry
for /f "tokens=2*" %%a in ('reg query "HKLM\SOFTWARE\JavaSoft\JDK" /v CurrentVersion 2^>nul') do set "_JDK_VER=%%b"
if defined _JDK_VER (
  for /f "tokens=2*" %%a in ('reg query "HKLM\SOFTWARE\JavaSoft\JDK\!_JDK_VER!" /v JavaHome 2^>nul') do set "_DETECTED=%%b"
)

REM 2. Scan Program Files\Java\jdk-*
if not defined _DETECTED (
  for /f "delims=" %%d in ('dir /b /ad /o-n "C:\Program Files\Java\jdk-*" 2^>nul') do (
    if exist "C:\Program Files\Java\%%d\bin\java.exe" (
      set "_DETECTED=C:\Program Files\Java\%%d"
      goto :found
    )
  )
)

REM 3. Resolve real java.exe from PATH (skip Oracle javapath shim)
if not defined _DETECTED (
  for /f "delims=" %%j in ('where java 2^>nul') do (
    echo %%j | findstr /i "javapath" >nul
    if errorlevel 1 (
      for %%i in ("%%~dpj..") do set "_DETECTED=%%~fi"
      goto :found
    )
  )
)

:found
if defined _DETECTED (
  if exist "!_DETECTED!\bin\java.exe" (
    echo [detect-java] Using JAVA_HOME: !_DETECTED!
    for /f "delims=" %%x in ("!_DETECTED!") do endlocal & set "JAVA_HOME=%%x" & exit /b 0
  )
)

echo.
echo ERROR: Could not find a JDK installation.
echo.
echo Install JDK 21+ from https://adoptium.net/ then run again.
echo.
echo Or set JAVA_HOME manually for this session:
echo   set JAVA_HOME=C:\Program Files\Java\jdk-25.0.3
echo.
echo Or permanently:
echo   setx JAVA_HOME "C:\Program Files\Java\jdk-25.0.3"
echo.
endlocal
exit /b 1
