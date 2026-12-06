#!/bin/sh
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/toko/*.java || exit 1
echo "Menjalankan. Buka http://localhost:8080 di browser."
java -cp "out:lib/*" toko.Main
