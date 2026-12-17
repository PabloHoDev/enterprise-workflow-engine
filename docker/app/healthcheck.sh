#!/usr/bin/env bash
# HEALTHCHECK da imagem (#111): consulta a sonda de liveness do Actuator pelo /dev/tcp do bash,
# sem depender de curl ou wget na imagem do JRE. O Docker aplica o timeout configurado no Dockerfile.
set -euo pipefail
exec 3<>/dev/tcp/127.0.0.1/8080
printf 'GET /actuator/health/liveness HTTP/1.0\r\nHost: localhost\r\n\r\n' >&3
grep -q '"status":"UP"' <&3
