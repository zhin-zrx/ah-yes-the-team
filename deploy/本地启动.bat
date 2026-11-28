@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

set "JAVA_HOME=D:\dev\jdk-21.0.12.1+1"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "HTTP_PROXY="
set "HTTPS_PROXY="
set "http_proxy="
set "https_proxy="

if not exist app.jar (
  echo 找不到 app.jar，请先双击 deploy\一键打包.bat
  pause
  exit /b 1
)

echo 启动中：http://localhost:8080
echo 演示账号：demo / demo1234
start "" http://localhost:8080
java -jar app.jar
pause
