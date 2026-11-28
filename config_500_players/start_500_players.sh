#!/bin/bash
# Optimized startup script for 500 Players on AMD Ryzen 9 5900X (Debian Linux)
# Java 21+ with Aikar flags and native access enabled

JAR_NAME="forky-paperclip.jar"
if [ ! -f "$JAR_NAME" ]; then
    JAR_NAME=$(ls *paperclip*.jar 2>/dev/null | head -n 1)
fi

exec java -Xms10G -Xmx10G \
    -XX:+UseG1GC \
    -XX:+ParallelRefProcEnabled \
    -XX:MaxGCPauseMillis=200 \
    -XX:+UnlockExperimentalVMOptions \
    -XX:+DisableExplicitGC \
    -XX:G1NewSizePercent=30 \
    -XX:G1MaxNewSizePercent=40 \
    -XX:G1ReservePercent=20 \
    -XX:G1HeapRegionSize=8M \
    -XX:InitiatingHeapOccupancyPercent=15 \
    -XX:G1MixedGCLiveThresholdPercent=90 \
    -XX:G1RSetUpdatingPauseTimePercent=5 \
    -XX:SurvivorRatio=32 \
    -XX:+PerfDisableSharedMem \
    -XX:MaxTenuringThreshold=1 \
    -Dusing.aikars.flags=https://mcflags.emc.gs \
    -Daikars.new.flags=true \
    --enable-native-access=ALL-UNNAMED \
    -jar "$JAR_NAME" nogui
