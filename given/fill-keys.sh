#!/bin/bash
# Puts N small keys in Redis (default 300000), for the demo of a slow command.   bash given/fill-keys.sh 300000
# The keys are called bulk:1, bulk:2 ... They do no harm. Remove them with:  redis-cli --scan --pattern 'bulk:*' | xargs -L 1000 redis-cli unlink
N=${1:-300000}
awk -v n="$N" 'BEGIN { for (i = 1; i <= n; i++) print "SET bulk:" i " x" }' | redis-cli --pipe
