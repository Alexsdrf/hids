#!/bin/bash
cd "$(dirname "$0")"
if [ $# -lt 2 ]; then
  java -cp out hids.servidor.ServidorCentral localhost 1099
else
  java -cp out hids.servidor.ServidorCentral "$@"
fi
