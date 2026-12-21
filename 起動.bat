@echo off
rem Windows: double-click this file to start the app and open it in the browser.
rem To stop the app, press Ctrl + C in this window (or close the window).

rem Move to the folder where this file is (the project folder)
cd /d "%~dp0"

rem If the app is already running, just open the browser
curl -s -o nul http://localhost:8080/login
if %errorlevel%==0 (
  echo The app is already running. Opening the browser...
  start "" http://localhost:8080
  exit /b
)

echo Starting the app. The browser will open when it is ready...

rem In the background: check every second (up to 2 minutes) and open the browser when the app is up
start "" /b powershell -NoProfile -Command "for($i=0;$i -lt 120;$i++){try{Invoke-WebRequest -UseBasicParsing http://localhost:8080/login | Out-Null; Start-Process 'http://localhost:8080'; break}catch{Start-Sleep 1}}"

rem Start the app (keeps running here until stopped)
call mvnw.cmd spring-boot:run
