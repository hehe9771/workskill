@echo off
rem attack/py.cmd - locate a python interpreter without hardcoding this machine.
rem   py.cmd tests\selftest.py
rem override: set PY_EXE=<path\to\python.exe>
setlocal
set "PYEXE=%PY_EXE%"
if not "%PYEXE%"=="" goto :run
set "PYEXE=python"
where python >nul 2>nul
if not errorlevel 1 goto :run
set "PYEXE=py"
where py >nul 2>nul
if not errorlevel 1 goto :run
echo ERROR: python not found. install Python 3.7+ or set PY_EXE=^<path^>
exit /b 3
:run
"%PYEXE%" %*
exit /b %ERRORLEVEL%
