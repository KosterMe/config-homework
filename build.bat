@echo off
rem Build: download ANTLR once, generate the parser from the grammar
rem and compile the sources into out\classes. Called by run.bat and test.bat.
setlocal
set "ROOT=%~dp0"
set "ANTLR_VERSION=4.13.2"
set "ANTLR_JAR=%ROOT%lib\antlr-%ANTLR_VERSION%-complete.jar"
set "ANTLR_URL=https://repo1.maven.org/maven2/org/antlr/antlr4/%ANTLR_VERSION%/antlr4-%ANTLR_VERSION%-complete.jar"
set "GENERATED=%ROOT%out\generated"
if exist "%ANTLR_JAR%" goto generate
echo Downloading ANTLR %ANTLR_VERSION% to lib\ ... 1>&2
if not exist "%ROOT%lib" mkdir "%ROOT%lib"
curl -fsSL -o "%ANTLR_JAR%.part" "%ANTLR_URL%"
if errorlevel 1 exit /b 1
move /y "%ANTLR_JAR%.part" "%ANTLR_JAR%" >nul
if errorlevel 1 exit /b 1
:generate
java -jar "%ANTLR_JAR%" -Dlanguage=Java -visitor -no-listener ^
    -package confjson.parser -Xexact-output-dir ^
    -o "%GENERATED%\confjson\parser" "%ROOT%src\confjson\parser\ConfigLang.g4"
if errorlevel 1 exit /b 1
javac -encoding UTF-8 --release 17 -cp "%ANTLR_JAR%" -d "%ROOT%out\classes" ^
    -sourcepath "%ROOT%src;%GENERATED%" "%ROOT%src\confjson\Main.java"
if errorlevel 1 exit /b 1
exit /b 0
