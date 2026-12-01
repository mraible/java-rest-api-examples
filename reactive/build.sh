#!/usr/bin/env bash

# exit when any command fails
set -e

rm -rf {micronaut,quarkus,spring-boot}/build
rm -rf helidon/target

source "${SDKMAN_DIR:-$HOME/.sdkman}/bin/sdkman-init.sh"
sdk use java 25.5.5.0+3-graalce

echo "Building Micronaut..."
cd micronaut && ./gradlew nativeCompile

echo "Building Quarkus..."
cd ../quarkus && ./gradlew build -Dquarkus.native.enabled=true -Dquarkus.package.jar.enabled=false

echo "Building Spring Boot..."
cd ../spring-boot && ./gradlew nativeCompile

echo "Building Helidon (jlink image with AOT cache, requires Java 27)..."
sdk use java 27.0.0.0+35-tem
cd ../helidon && mvn package -Pjlink-image
