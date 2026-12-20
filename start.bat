@echo off
chcp 65001 >nul
cd /d "%~dp0"

set "JAVA_EXE=D:\tools\JAVA\JDK17\bin\java.exe"
if exist "%JAVA_EXE%" (
  echo 使用指定 JDK: %JAVA_EXE%
) else (
  set "JAVA_EXE=java"
  echo 未找到 D:\tools\JAVA\JDK17\bin\java.exe，改用 PATH 中的 java
  java -version
)

set "JAR="
if exist "release\qinghe-mall.jar" set "JAR=release\qinghe-mall.jar"
if not defined JAR if exist "target\qinghe-mall.jar" set "JAR=target\qinghe-mall.jar"
if not defined JAR (
  echo 未找到可运行的 jar，请确认 release\qinghe-mall.jar 存在。
  pause
  exit /b 1
)

echo 正在启动青禾优选...
echo 访问地址: http://127.0.0.1:8081
start "" "http://127.0.0.1:8081"
"%JAVA_EXE%" -Dfile.encoding=UTF-8 -jar "%JAR%"
pause
