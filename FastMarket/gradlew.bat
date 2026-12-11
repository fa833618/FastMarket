@echo off
setlocal
set "VERSION=8.2"
set "CACHE=%USERPROFILE%\.gradleastmarket-wrapper\gradle-%VERSION%"
set "GRADLE=%CACHE%\gradle-%VERSION%in\gradle.bat"
if not exist "%GRADLE%" (
  if not exist "%CACHE%" mkdir "%CACHE%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip' -OutFile '%CACHE%\gradle.zip'; Expand-Archive -Force '%CACHE%\gradle.zip' '%CACHE%'; Remove-Item '%CACHE%\gradle.zip'"
  if errorlevel 1 exit /b 1
)
call "%GRADLE%" -p "%~dp0" %*
exit /b %ERRORLEVEL%
