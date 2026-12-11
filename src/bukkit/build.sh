#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/stub build/classes
echo "[1/4] stub"
javac -encoding UTF-8 --release 8 -nowarn -d build/stub $(find stub -name '*.java')
echo "[2/4] plugin"
javac -encoding UTF-8 --release 8 -nowarn -cp build/stub -d build/classes $(find src -name '*.java')
echo "[3/4] resources"
cp plugin.yml build/classes/
mkdir -p build/classes/META-INF
printf 'Manifest-Version: 1.0\nBuilt-By: nk\nCreated-By: 1.8\n' > build/MANIFEST.MF
echo "[4/4] jar"
jar cfm PerfInsight-2.1.0.jar build/MANIFEST.MF -C build/classes .
echo "done: $(pwd)/PerfInsight-2.1.0.jar"
