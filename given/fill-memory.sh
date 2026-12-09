#!/bin/bash
# Writes 8000 values of 1000 letters (about 8 MB) into Redis, for the demo of the memory limit.   bash given/fill-memory.sh
# The keys are called item:1 ... item:8000. The last line says how many writes Redis refused (errors).
awk 'BEGIN { for (i = 1; i <= 8000; i++) printf "SET item:%d %01000d\n", i, 0 }' | redis-cli --pipe 2>&1 | grep -v '^OOM'
