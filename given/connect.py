#!/usr/bin/env python3
# Adds the two Redis starters to pom.xml and the Redis lines to application.properties. Run it from the project folder:
#   bash given/apply.sh connect
import pathlib, re
pom = pathlib.Path("pom.xml"); text = pom.read_text()
if "spring-boot-starter-data-redis" not in text:
    block = """        <!-- Class 25: Redis and the cache annotations -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-cache</artifactId>
        </dependency>
"""
    pom.write_text(text.replace("        <!-- Test starters", block + "        <!-- Test starters", 1))
props = pathlib.Path("src/main/resources/application.properties"); ptext = props.read_text()
if "spring.data.redis.host" not in ptext:
    props.write_text(ptext.rstrip("\n") + """

# Class 25: Redis. Short timeouts: a slow cache is worse than no cache.
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.connect-timeout=200ms
spring.data.redis.timeout=200ms
spring.cache.type=redis
spring.cache.redis.time-to-live=10m
spring.cache.redis.key-prefix=shopnest:
management.endpoint.health.show-details=always
""")
