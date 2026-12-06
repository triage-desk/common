#!/usr/bin/env bash
set -euo pipefail

chmod +x ./mvnw
./mvnw spotless:check checkstyle:check
