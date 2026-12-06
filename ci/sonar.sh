#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${SONAR_USER_HOME:-}" ]]; then
    rm -rf "${SONAR_USER_HOME}/cache" || true
fi

# Uses full plugin coordinate to avoid "No plugin found" error
./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=triage-desk-common
