@echo off
setlocal

set "APP_DIR=%~dp0"
set "JAR=%APP_DIR%Q_itoffer-0.0.1-SNAPSHOT.jar"
set "URL=http://localhost:8081"

if not exist "%JAR%" (
  echo Cannot find %JAR%
  pause
  exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$url='%URL%';" ^
  "$jar='%JAR%';" ^
  "$running=$false;" ^
  "try { $tcp=Test-NetConnection -ComputerName localhost -Port 8081 -InformationLevel Quiet; if ($tcp) { $running=$true } } catch {}" ^
  "if (-not $running) { Start-Process -FilePath 'java' -ArgumentList @('-jar', $jar) -WorkingDirectory '%APP_DIR%' }" ^
  "for ($i=0; $i -lt 40; $i++) { try { $r=Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -ge 200) { Start-Process $url; exit 0 } } catch { Start-Sleep -Seconds 1 } }" ^
  "Start-Process $url"

endlocal
