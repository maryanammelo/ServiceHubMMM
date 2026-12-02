#!/bin/sh
set -eu
if [ -f /run/secrets/spring.datasource.password ]; then
 export SERVICEHUB_DB_PASSWORD="${SERVICEHUB_DB_PASSWORD:-$(cat /run/secrets/spring.datasource.password)}"
fi
if [ -f /run/secrets/servicehub.jwt.secret ]; then
 export JWT_SECRET="${JWT_SECRET:-$(cat /run/secrets/servicehub.jwt.secret)}"
fi
if [ -f /run/secrets/servicehub.admin.password ]; then
 export SERVICEHUB_ADMIN_PASSWORD="${SERVICEHUB_ADMIN_PASSWORD:-$(cat /run/secrets/servicehub.admin.password)}"
fi
exec java -jar /app/app.jar
