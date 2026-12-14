# Solución

La máquina controla un ascensor que une el nivel 0 (Avenida G. Barbón) con el nivel 1 (Plaza de Compostela). El estado y el nivel se guardan por separado: Idle significa que está parado, tanto si está abajo como si está arriba.

## Variables y estados

| Variable | Uso |
| --- | --- |
| nivel_actual | 0 o 1 si está parado, 2 si se mueve y -1 si falla. Empieza en 0. |
| estado_acual | Estado del ascensor. Empieza en Idle. Se conserva ese nombre del código base. |
| boton | Botón nivel_0, nivel_1 o ninguno. |
| llegada | Indica que ha terminado el viaje. |
| alarma | Código de fallo; 0 significa que no hay fallo. |

En Estados.kt están los cuatro estados. Cada uno tiene onEnter() para ajustar el nivel al entrar. Idle conserva el nivel 0 o 1; los estados de movimiento usan el 2 y Error usa -1. También hay funciones para decidir el destino, terminar un trayecto y mostrar el fallo.

## Cambios de estado

gestor() revisa primero si hay una alarma. Si no la hay, en Idle atiende al botón: desde el 0 puede subir y desde el 1 puede bajar. Pulsar el nivel en el que ya está no hace nada. Durante el viaje espera a que llegada sea true para volver a Idle en el otro nivel. Los botones y la llegada se limpian después de cada llamada para no reutilizar señales antiguas.

Si aparece un fallo, pasa a Error antes de atender el botón o la llegada. Muestra el mensaje una vez y ya no permite salir de ese estado. Un código de alarma desconocido se muestra como fallo no identificado.

```mermaid
stateDiagram-v2
    [*] --> Idle: nivel 0
    Idle --> MovingUP: nivel_1 desde 0
    MovingUP --> Idle: llegada al nivel 1
    Idle --> MovingDOWN: nivel_0 desde 1
    MovingDOWN --> Idle: llegada al nivel 0
    Idle --> Error: alarma
    MovingUP --> Error: alarma
    MovingDOWN --> Error: alarma
    Error --> Error: cualquier señal
```

## Pruebas

GestorTest.kt comprueba la subida, la bajada, los botones que se ignoran, la llegada y los fallos desde distintos estados. También comprueba que la alarma tenga prioridad y que Error no se abandone. Se ejecutan con ./gradlew test.