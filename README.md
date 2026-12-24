# Detección de intrusiones distribuida (HIDS)

Prototipo distribuido con agentes que leen registros locales y comunican incidentes a un servidor central, que evalúa el riesgo y envía respuestas simuladas.

**Proyecto académico en equipo** · Java · Java RMI

Participé en el desarrollo del prototipo con agentes, servidor central y llamadas remotas de retorno.

## Demostración local

Con un JDK 11 o posterior, ejecuta `bash compilar.sh` y luego `bash 2_servidor.sh`. El servidor crea el registro RMI en el puerto 1099. En otra terminal, desde la misma carpeta, inicia `bash 3_agente.sh`. En Windows están los archivos equivalentes con extensión `.bat`.

Una vez que el sensor esté escuchando, añade un evento ficticio desde una tercera terminal

```sh
echo ERROR_LOGIN >> system.log
```

[SensorLog](src/hids/agente/SensorLog.java) lee las líneas nuevas y comunica el incidente al gestor central. [MotorDecisionHIDS](src/hids/servidor/MotorDecisionHIDS.java) evalúa el evento. Observa ambas consolas para seguir la llamada de retorno. El bloqueo de la IP es simulado. El agente sí modifica los permisos de escritura del archivo local `system.log`. Usa un directorio de prueba sin registros previos. Usa una red local aislada y detén los procesos con Ctrl+C.

## Prueba automática

Con Python 3.11 y el JDK en el PATH, ejecuta `python tests/integracion.py`. La prueba compila el código en un directorio temporal, arranca los dos procesos en el mismo equipo, genera un evento y comprueba que el agente recibe las órdenes de bloqueo y desbloqueo. El incidente debe quedar registrado con riesgo 8. Para correrla no necesitas arrancar los scripts manualmente.
