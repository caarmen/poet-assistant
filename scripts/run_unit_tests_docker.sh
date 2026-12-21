#!/usr/bin/env bash

docker run --rm -v "$(pwd)":/project -v "$HOME/Library/Android/sdk":"$HOME/Library/Android/sdk":ro -v poet-gradle:/root/.gradle -w /project eclipse-temurin:17-jdk ./gradlew testDebugUnitTest "$@"
