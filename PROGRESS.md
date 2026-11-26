# Agenda Foco — avances

Agenda Android con mecánicas RPG para reducir el uso del celular.

## Stack
Kotlin, Jetpack Compose (Material3), Room, WorkManager, UsageStatsManager. minSdk 26, target/compileSdk 37.
Compilar: `JAVA_HOME=/opt/android-studio/jbr ./gradlew :app:assembleDebug`

## Diseño
- Misiones `APP_LIMIT`: límite diario de minutos en una app. Aviso al 80 %, notificación y pérdida de HP al superar el 100 %. Si no se supera, al final del día: misión cumplida (+XP, +oro, racha).
- Misiones `HABIT`: tareas manuales que el usuario marca como completadas.
- Personaje: nivel, XP (100 × nivel por nivel), HP, oro, títulos por nivel. HP en 0 = derrota (pierde un nivel).
- Contratos compartidos: `app/src/main/java/com/osvaldo/questlife/data/Contracts.kt`.

## Reparto de trabajo (3 agentes Sonnet, 2026-11-17)
1. Core: Gradle, manifest, Room, reglas RPG, `QuestLifeApp`, `MainActivity`.
2. `usage/` + `notifications/`: lectura de uso, worker periódico, alertas, `BootReceiver`.
3. `ui/`: pantallas Héroe, Misiones, Ajustes, permisos.

## Estado (2026-11-17 15:40)
- `./gradlew :app:assembleDebug :app:testDebugUnitTest` OK. APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Tests unitarios: `RpgRulesTest`, `UsageMathTest` pasan.
- `gradle.properties` necesita `android.disallowKotlinSourceSets=false` (KSP + Kotlin integrado de AGP 9).
- Aún no probado en dispositivo/emulador.

### Uso/guardián (agente 2)

- Modo guardián persistente con servicio `specialUse`, revisión cada minuto y arranque al reiniciar. Las notificaciones abren `MainActivity`.
- El servicio y el worker registran minutos por misión `APP_LIMIT` activa y comparten el control de avisos diarios. Actualizada la consulta de AppOps en Android 16+.
- Compilación Kotlin del módulo de uso y seis pruebas de `UsageMathTest` correctas. Gradle bloqueado por el directorio de caché de solo lectura y la restricción de sockets del entorno. Pendiente probar el servicio en dispositivo.

### Datos (agente 1)

- Room v2 conserva el jugador y las misiones en la migración y crea tres recompensas iniciales.
- Repositorio con edición del nombre, canje de recompensas, uso diario y estadísticas semanales.
- Pasaron 11 pruebas JVM, la compilación directa de datos con Room/KSP y las comprobaciones SQL de la migración. Gradle quedó bloqueado por el sandbox.

### UI (agente 3)

- Héroe, Misiones, Tienda, Estadísticas y Ajustes con tema RPG claro y oscuro. La navegación cambia de barra inferior a lateral desde 600 dp y conserva la pestaña al rotar.
- Edición de nombre, uso diario por misión, canje de recompensas, gráficas semanales, permisos y modo guardián conectados. Nuevo icono adaptativo.
- Kotlin con el compilador de Compose, recursos con AAPT2 y 17 pruebas JVM verificados. Gradle bloqueado por la caché de solo lectura y la restricción de sockets. Pendiente validar en dispositivo.

## Pendiente
- Probar en dispositivo: conceder "Acceso de uso" y notificaciones, crear misión de límite, verificar avisos 80 % / 100 %.
- El worker periódico corre cada 15 min (mínimo de WorkManager); cerca del límite se reprograma cada 5 min. Para avisos en tiempo real haría falta un foreground service.
- Edición del nombre del jugador, tienda de oro / recompensas, estadísticas semanales.
- Avisos de deprecación: `LocalLifecycleOwner` (ui/Permissions.kt), `unsafeCheckOpNoThrow` (usage/AndroidUsageReader.kt).
