@echo off
rem Build and run the tool: the configuration is read from standard input,
rem JSON is written to standard output. All arguments are passed to the tool.
setlocal
call "%~dp0build.bat"
if errorlevel 1 exit /b 1
java -cp "%~dp0out\classes;%~dp0lib\antlr-4.13.2-complete.jar" confjson.Main %*
