#!/bin/bash

exec java -jar \
  ${SPRING_PROFILES_ACTIVE:+-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE}} \
  app.jar