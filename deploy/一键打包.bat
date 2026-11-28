@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0.."

rem 本机开发环境（按需修改）
set "JAVA_HOME=D:\dev\jdk-21.0.12.1+1"
set "MAVEN_HOME=D:\dev\apache-maven-3.9.16"
set "PATH=D:\nodejs;%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"

rem 避免代理干扰 npm / maven
set "HTTP_PROXY="
set "HTTPS_PROXY="
set "http_proxy="
set "https_proxy="

echo [1/5] 检查环境...
java -version >nul 2>&1
if errorlevel 1 (echo 找不到 java，请检查 JAVA_HOME & pause & exit /b 1)
mvn -v >nul 2>&1
if errorlevel 1 (echo 找不到 mvn，请检查 MAVEN_HOME & pause & exit /b 1)
node -v >nul 2>&1
if errorlevel 1 (echo 找不到 node，请检查 PATH & pause & exit /b 1)

echo [2/5] 安装前端依赖...
call npm ci
if errorlevel 1 call npm install
if errorlevel 1 (echo 前端依赖安装失败 & pause & exit /b 1)

echo [3/5] 构建前端...
call npm run build
if errorlevel 1 (echo 前端构建失败 & pause & exit /b 1)

echo [4/5] 把 dist 复制到后端 static...
if exist backend\src\main\resources\static rmdir /s /q backend\src\main\resources\static
xcopy /e /i /q dist backend\src\main\resources\static >nul
if errorlevel 1 (echo 复制前端产物失败 & pause & exit /b 1)

echo [5/5] 打包后端...
pushd backend
call mvn -B -DskipTests package
if errorlevel 1 (popd & echo 后端打包失败 & pause & exit /b 1)
popd
copy /y backend\target\right3-backend-0.0.1-SNAPSHOT.jar deploy\app.jar >nul
if errorlevel 1 (echo 复制 jar 失败 & pause & exit /b 1)

echo.
echo 打包完成：deploy\app.jar
echo 双击 deploy\本地启动.bat 即可在 http://localhost:8080 演示
pause
