#!/bin/sh
set -e

case "$DB_URL" in
  *db.qygzrdryckexicixwhdm.supabase.co*)
    export DB_URL="jdbc:postgresql://aws-1-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require"
    export DB_USERNAME="postgres.qygzrdryckexicixwhdm"
    ;;
esac

exec java -Djava.net.preferIPv4Stack=true -jar /app/app.jar
