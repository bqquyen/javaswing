@echo off
title Java School Manager
chcp 65001 > nul

echo Deleting old .class files...
for /r %%i in (*.class) do del /f /q "%%i"

echo Cleaning old build...
if exist out rmdir /s /q out
mkdir out

echo Finding Java files...

set JAVA_FILES=

for /r ui %%i in (*.java) do set JAVA_FILES=!JAVA_FILES! "%%i"
for /r database %%i in (*.java) do set JAVA_FILES=!JAVA_FILES! "%%i"
for /r dao %%i in (*.java) do set JAVA_FILES=!JAVA_FILES! "%%i"
for /r model %%i in (*.java) do set JAVA_FILES=!JAVA_FILES! "%%i"
for /r service %%i in (*.java) do set JAVA_FILES=!JAVA_FILES! "%%i"

echo Compiling Java files...

javac -encoding UTF-8 -d out -cp ".;lib/mssql-jdbc-13.4.0.jre11.jar;lib/poi-5.2.5.jar;lib/poi-ooxml-5.2.5.jar;lib/commons-collections4-4.4.jar;lib/commons-compress-1.26.1.jar;lib/commons-codec-1.16.1.jar;lib/SparseBitSet-1.3.jar;lib/log4j-api-2.23.1.jar" %JAVA_FILES%

if %errorlevel% neq 0 (
    echo Compile failed
    pause
    exit /b
)

echo Compile success!
echo Running app...

java -cp "out;lib/mssql-jdbc-13.4.0.jre11.jar;lib/poi-5.2.5.jar;lib/poi-ooxml-5.2.5.jar;lib/commons-collections4-4.4.jar;lib/commons-compress-1.26.1.jar;lib/commons-codec-1.16.1.jar;lib/SparseBitSet-1.3.jar;lib/log4j-api-2.23.1.jar" ui.loginui

pause