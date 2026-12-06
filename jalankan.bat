@echo off
chcp 65001 >nul
if not exist out mkdir out
echo Mengompilasi...
dir /s /b src\toko\*.java > sumber.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sumber.txt
if errorlevel 1 (
  echo Kompilasi gagal. Pastikan JDK 11 atau lebih baru sudah terpasang.
  pause
  exit /b 1
)
del sumber.txt
echo Menjalankan. Buka http://localhost:8080 di browser.
java -cp "out;lib/*" toko.Main
pause
