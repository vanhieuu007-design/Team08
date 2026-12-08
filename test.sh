#!/usr/bin/env sh
# Biên dịch và chạy bộ test luật cờ (perft + tình huống đặc biệt)
cd "$(dirname "$0")" || exit 1
rm -rf out && mkdir out
find src test -name '*.java' > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt || exit 1
java -Dstdout.encoding=UTF-8 -cp out tests.ChessRulesTest || exit 1
java -Dstdout.encoding=UTF-8 -cp out tests.ModeIntegrationTest || exit 1
java -Dstdout.encoding=UTF-8 -cp out tests.PlayerStatsTest
