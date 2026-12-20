$OutputEncoding = [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
chcp 65001 | Out-Null
Set-Location -Path $PSScriptRoot

$javaExe = "D:\tools\JAVA\JDK17\bin\java.exe"
if (Test-Path $javaExe) {
    Write-Host "使用指定 JDK: $javaExe"
} else {
    $javaExe = "java"
    Write-Host "未找到 D:\tools\JAVA\JDK17\bin\java.exe，改用 PATH 中的 java"
    & java -version
}

$jar = $null
if (Test-Path ".\release\qinghe-mall.jar") {
    $jar = ".\release\qinghe-mall.jar"
} elseif (Test-Path ".\target\qinghe-mall.jar") {
    $jar = ".\target\qinghe-mall.jar"
} else {
    Write-Host "未找到可运行的 jar，请确认 release\qinghe-mall.jar 存在。"
    exit 1
}

Write-Host "正在启动青禾优选..."
Write-Host "访问地址: http://127.0.0.1:8081"
Start-Process "http://127.0.0.1:8081"
& $javaExe "-Dfile.encoding=UTF-8" -jar $jar
