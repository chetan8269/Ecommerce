#!/bin/bash
set -e

for service in config-server eureka gateway user product order notification; do
  (cd "$service" && ./mvnw spring-boot:build-image -DskipTests)
done