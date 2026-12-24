#!/bin/bash
cd "$(dirname "$0")"
if [ $# -eq 0 ]; then
  java -cp out hids.agente.MainAgente
else
  java -cp out hids.agente.MainAgente "$@"
fi
