# QuestLife — avances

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

## Pendiente
- Probar en dispositivo: conceder "Acceso de uso" y notificaciones, crear misión de límite, verificar avisos 80 % / 100 %.
- El worker periódico corre cada 15 min (mínimo de WorkManager); cerca del límite se reprograma cada 5 min. Para avisos en tiempo real haría falta un foreground service.
- Edición del nombre del jugador, tienda de oro / recompensas, estadísticas semanales.
- Avisos de deprecación: `LocalLifecycleOwner` (ui/Permissions.kt), `unsafeCheckOpNoThrow` (usage/AndroidUsageReader.kt).
