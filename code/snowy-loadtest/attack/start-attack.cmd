@echo off
rem attack/start-attack.cmd — Windows 双击入口（UTF-8 输出，不抢焦点）
set PYTHONIOENCODING=utf-8
"%~dp0py.cmd" "%~dp0start.py" %*
