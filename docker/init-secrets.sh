#!/bin/sh
set -eu
umask 077
mkdir -p /secrets
make_secret() {
  file="$1"
  supplied="$2"
  if [ ! -s "/secrets/$file" ]; then
    if [ -n "$supplied" ]; then printf '%s' "$supplied" > "/secrets/$file";
    else printf 'Aa1%s' "$(head -c 36 /dev/urandom | base64 | tr -d '\n')" > "/secrets/$file"; fi
  fi
  chmod 444 "/secrets/$file"
}
make_secret spring.datasource.password "${DB_PASS:-}"
make_secret servicehub.jwt.secret "${JWT_SECRET:-}"
make_secret servicehub.admin.password "${SERVICEHUB_ADMIN_PASSWORD:-}"
