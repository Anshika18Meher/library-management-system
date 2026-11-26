#!/usr/bin/env bash
# Build and run the Library Management System without any build tool.
set -e
cd "$(dirname "$0")"

if [ ! -f library_data.txt ]; then
  cp sample-data/library_data.txt library_data.txt
  echo "Copied demo data to library_data.txt"
fi

rm -rf out
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.library.Main
