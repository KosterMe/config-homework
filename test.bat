@echo off
rem Build and run the tests.
setlocal
set "ROOT=%~dp0"
cd /d "%ROOT%"
call "%ROOT%build.bat"
if errorlevel 1 exit /b 1
set "ANTLR_JAR=%ROOT%lib\antlr-4.13.2-complete.jar"
javac -encoding UTF-8 --release 17 -d "%ROOT%out\test-classes" ^
    -cp "%ROOT%out\classes;%ANTLR_JAR%" ^
    -sourcepath "%ROOT%tests" "%ROOT%tests\confjson\TestRunner.java"
if errorlevel 1 exit /b 1
java -cp "%ROOT%out\classes;%ROOT%out\test-classes;%ANTLR_JAR%" confjson.TestRunner
