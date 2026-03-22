@echo off
cd /d "%~dp0"
if exist spring_run.log del /f /q spring_run.log
if exist spring_run.err.log del /f /q spring_run.err.log
call run_backend.cmd > spring_run.log 2> spring_run.err.log
