@echo off
setlocal
cd /d "%~dp0"
set "learngap_java=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "learngap_java=%JAVA_HOME%\bin\java.exe"
if exist "%USERPROFILE%\.jdks\ms-17.0.20.1\bin\java.exe" set "learngap_java=%USERPROFILE%\.jdks\ms-17.0.20.1\bin\java.exe"
echo LearnGap AI - http://127.0.0.1:8080
python -X utf8 "%~dp0ia\lancer.py" "%learngap_java%"
if errorlevel 1 (
    echo Verifie que Python 3 et Java 17 sont installes et que les ports 8080 et 8091 sont libres.
    pause
)
