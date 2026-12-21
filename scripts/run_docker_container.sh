#!/usr/bin/env bash

# Run a docker container in which we can execute gradle commands for our project.
docker run -it --init --rm  \
  -v "$(pwd)":/project \
  -v "$HOME/Library/Android/sdk":"$HOME/Library/Android/sdk":ro \
  -v poet-gradle:/root/.gradle \
  -w /project eclipse-temurin:17-jdk \
  "$@"
