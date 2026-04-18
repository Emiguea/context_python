@echo off
chcp 65001 >nul
echo ========================================
echo     职工管理系统 - 编译脚本
echo ========================================

if not exist "lib\sqlite-jdbc-3.42.0.0.jar" (
    echo [INFO] 下载SQLite JDBC驱动...
    if not exist "lib" mkdir lib
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.42.0.0/sqlite-jdbc-3.42.0.0.jar' -OutFile 'lib\sqlite-jdbc-3.42.0.0.jar'"
)

if not exist "out" mkdir out

echo [INFO] 编译Java源文件...
javac -encoding UTF-8 -d out -cp "lib/*" src/*.java

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] 编译成功!
    echo.
    echo 运行程序: run.bat
) else (
    echo [ERROR] 编译失败!
    pause
)