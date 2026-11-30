@echo off
rem Translate every example configuration from the examples folder to JSON.
setlocal
set "ROOT=%~dp0..\"
call "%ROOT%build.bat"
if errorlevel 1 exit /b 1
for %%f in ("%ROOT%examples\*.conf") do (
    echo === examples\%%~nxf ===
    java -cp "%ROOT%out\classes;%ROOT%lib\antlr-4.13.2-complete.jar" confjson.Main < "%%f"
)
