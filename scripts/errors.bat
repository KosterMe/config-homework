@echo off
rem Show the error messages for the files from examples\errors.
setlocal
set "ROOT=%~dp0..\"
call "%ROOT%build.bat"
if errorlevel 1 exit /b 1
for %%f in ("%ROOT%examples\errors\*.conf") do (
    echo === examples\errors\%%~nxf ===
    java -cp "%ROOT%out\classes;%ROOT%lib\antlr-4.13.2-complete.jar" confjson.Main < "%%f" 2>&1
    call echo exit code: %%errorlevel%%
)
