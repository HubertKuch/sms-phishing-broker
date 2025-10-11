#!/bin/sh

if [ -f .env ]; then
  set -a
  . ./.env
  set +a
fi

exec java -jar /app/app.jar