@echo off
cd /d "%~dp0"
call mvnw.cmd clean verify
if errorlevel 1 goto fin
call mvnw.cmd -pl launcher exec:java
:fin
pause
