#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/stub build/classes
javac -encoding UTF-8 --release 8 -nowarn -d build/stub $(find stub -name '*.java')
javac -encoding UTF-8 --release 8 -nowarn -cp build/stub -d build/classes $(find src -name '*.java')
cp bungee.yml build/classes/
printf 'Manifest-Version: 1.0\nBuilt-By: nk\nCreated-By: 1.8\n' > build/MANIFEST.MF
jar cfm PerfInsight-Bungee-2.1.0.jar build/MANIFEST.MF -C build/classes .
echo "done: $(pwd)/PerfInsight-Bungee-2.1.0.jar"
