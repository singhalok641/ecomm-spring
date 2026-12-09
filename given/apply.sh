#!/bin/bash
# Puts a given file in the project.   bash given/apply.sh cache | store | connect | limiter
# Run it in the project folder (the one that has pom.xml).
set -e
B=src/main/java/com.example.ecomm
case "$1" in
  cache) mkdir -p $B/config   && cp given/CacheConfig.java $B/config/CacheConfig.java && echo "ok: config/CacheConfig.java" ;;
  store) mkdir -p $B/services && cp given/QueryVectorStore.java $B/services/QueryVectorStore.java && echo "ok: services/QueryVectorStore.java" ;;
  connect) python3 given/connect.py && echo "ok: pom.xml and application.properties" ;;
  limiter) mkdir -p $B/services && cp given/RateLimiter.java $B/services/RateLimiter.java && cp given/SearchController.java $B/controllers/SearchController.java && echo "ok: services/RateLimiter.java, controllers/SearchController.java" ;;
  *) echo "usage: bash given/apply.sh cache | store | connect | limiter"; exit 1 ;;
esac
