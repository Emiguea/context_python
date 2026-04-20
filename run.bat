@echo off
chcp 65001 >nul
echo ========================================
echo     职工管理系统 - 运行脚本
echo ========================================
echo.

java -cp "out;lib/*" EmployeeManagementUI

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] 运行失败! 请确保已执行compile.bat进行编译。
    pause
)