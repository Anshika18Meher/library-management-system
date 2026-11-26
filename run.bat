@echo off
REM Build and run the Library Management System without any build tool.
cd /d "%~dp0"

if not exist library_data.txt (
  copy sample-data\library_data.txt library_data.txt
  echo Copied demo data to library_data.txt
)

if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
del sources.txt
java -cp out com.library.Main
