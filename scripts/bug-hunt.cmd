@echo off
setlocal
cd /d "%~dp0.."
java "%~dp0BugHunt.java" %*
