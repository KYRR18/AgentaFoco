# Agenda Foco · Wireframes de pantallas

Los nombres de las apps, los valores y las fechas ilustran estados de ejemplo. Se muestran las pantallas de móvil en su orden de navegación.

## Mapa de navegación

| Pestaña | Pantalla que abre |
| --- | --- |
| Héroe | Héroe (`CharacterScreen`) |
| Misiones | Misiones (`QuestsScreen`) |
| Tienda | Tienda (`RewardsScreen`) |
| Estadísticas | Estadísticas (`StatsScreen`) |
| Ajustes | Ajustes (`SettingsScreen`) |

Héroe abre al iniciar. Atrás desde otra pestaña vuelve a Héroe. Por debajo de 360 dp, «Estadísticas» se abrevia como «Datos» en la barra. Desde 600 dp, la navegación pasa a un riel lateral. En el boceto, Shop precede a Agenda. En la app, Misiones precede a Tienda.

### Flujos secundarios

- **Cambiar nombre.** Lápiz de la portada en Héroe. Edita «Nombre del héroe». El contador usa el texto sin espacios al inicio ni al final. «Guardar» requiere de 1 a 24 caracteres y «Cancelar» cierra el diálogo.
- **Nueva misión / Editar misión.** Botón «Nueva misión» u opción «Editar» en ⋮ en Misiones. Los dos tipos tienen «Título» y «XP de recompensa». En «Límite de app», el buscador filtra apps instaladas. Al elegir una, la app puede rellenar el título vacío. El límite diario debe ser positivo y los chips fijan 15, 30, 60 o 120 min. Este tipo añade penalización de HP y un interruptor de notificaciones. «Guardar» valida y guarda. «Cancelar» cierra el diálogo.
- **Eliminar misión / Eliminar recompensa.** Opción «Eliminar» en ⋮ en Misiones o papelera en Tienda. La confirmación pregunta si se debe eliminar el elemento y muestra su nombre. «Eliminar» confirma y «Cancelar» cierra el diálogo.
- **Nueva recompensa.** Botón «Nueva recompensa» en Tienda. «Nombre» y «Precio en oro». «Crear» guarda con nombre y precio entero positivo. «Cancelar» cierra el diálogo.
- **Acceso de uso.** Botón «Conceder acceso» en Héroe o Ajustes. Abre la pantalla de acceso de uso de Android. Agenda Foco consulta de nuevo el permiso al regresar.
- **Notificaciones.** «Permitir» en Héroe. «Permitir notificaciones» o «Abrir ajustes de notificaciones» en Ajustes. Si Android requiere el permiso y falta, aparece la solicitud del sistema. Si el permiso ya existe o la versión de Android no lo requiere, se abren los ajustes de notificaciones de Agenda Foco. El enlace de Ajustes abre esa misma pantalla directamente.

## Leyenda

- Los números del teléfono corresponden a la lista bajo cada pantalla.
- La caja con X representa un recurso gráfico. El boceto la usa para el emoji de recompensa.
- Un botón tramado indica una acción deshabilitada. Las barras muestran progreso o uso.
- El interruptor muestra un ajuste binario. El azul marca la pestaña activa.

## Héroe

### Propósito

Consultar el progreso del personaje, sus rachas activas y el uso diario registrado.

### Elementos de arriba abajo

El encabezado dice «Héroe». La hora del boceto es 09:52 AM.

1. **Portada.** Nombre y título por nivel. El lápiz abre «Cambiar nombre».
2. **Marcadores.** Nivel, oro y mejor racha entre misiones activas. Son datos de lectura.
3. **Vida (HP).** Vida actual y máxima, con barra proporcional.
4. **Experiencia (XP).** XP dentro del nivel y umbral del siguiente. La barra muestra el avance.
5. **Permisos pendientes.** «Permitir» solicita notificaciones o abre sus ajustes. Si falta acceso de uso, «Conceder acceso» abre Ajustes de Android.
6. **Rachas activas.** Misiones activas con racha positiva, de mayor a menor. Muestra «Sin rachas activas» cuando corresponde.
7. **Uso de hoy.** Minutos y límite por misión de app activa. Sin permiso o lectura aparece «Sin medición hoy».
8. **Barra inferior.** Cambia de pestaña. «Héroe» es la vista inicial y aparece seleccionada.

### Interacciones

Tocar el lápiz para cambiar el nombre. Resolver permisos pendientes desde sus tarjetas. El resto del contenido se consulta y la barra inferior cambia de vista.

Flujos que se abren desde esta pantalla.

- **Cambiar nombre.** Edita «Nombre del héroe». El contador usa el texto sin espacios al inicio ni al final. «Guardar» requiere de 1 a 24 caracteres y «Cancelar» cierra el diálogo.
- **Acceso de uso.** Abre la pantalla de acceso de uso de Android. Agenda Foco consulta de nuevo el permiso al regresar.
- **Notificaciones.** Si Android requiere el permiso y falta, aparece la solicitud del sistema. Si el permiso ya existe o la versión de Android no lo requiere, se abren los ajustes de notificaciones de Agenda Foco. El enlace de Ajustes abre esa misma pantalla directamente.

### Datos que muestra

Nombre editable, título derivado del nivel (Novato, Escudero desde 3, Caballero desde 6, Paladín desde 12 y Leyenda desde 20), nivel, oro, días de racha, HP actual y máximo, XP actual y umbral de 100 × nivel, minutos usados y límite en minutos. Las tarjetas de permisos aparecen solo mientras falte el permiso correspondiente. «Uso de hoy» aparece cuando hay límites activos.

### Diferencias frente a la referencia

La portada real usa una composición tipográfica con tres motivos cuadrados. El boceto de referencia muestra un avatar y varias tarjetas de títulos con progreso propio. La app muestra un título por nivel y añade HP, rachas activas, permisos pendientes y uso de hoy.

## Misiones

### Propósito

Crear hábitos manuales y controlar el tiempo diario de apps concretas.

### Elementos de arriba abajo

La barra de estado marca 09:52 AM. El encabezado «Misiones» lleva el texto «Registra hábitos y pon límites diarios a tus apps.»

1. **Nueva misión.** Abre el formulario de creación. El tipo inicial es «Límite de app».
2. **Límite de app (APP_LIMIT).** Muestra XP, penalización de HP, racha y uso frente al límite. Android mide el uso con permiso.
3. **Hábito (HABIT).** «Completar» registra el hábito activo una vez al día. La barra pasa de vacía a llena.
4. **Estado y opciones.** Se muestra «Completada hoy», «Límite superado hoy» o «En pausa» según el estado. El menú ⋮ ofrece Editar, Pausar o Reactivar y Eliminar en cada tarjeta.
5. **Barra inferior.** Abre las otras pestañas. «Misiones» aparece seleccionada.

### Interacciones

«Nueva misión» abre el formulario. En ⋮ se puede editar, pausar, reactivar o abrir la confirmación de eliminación. «Completar» solo aparece para un hábito activo que sigue pendiente hoy. Un límite se evalúa con el uso registrado y puede marcarse como fallido al superarlo.

Flujos que se abren desde esta pantalla.

- **Nueva misión / Editar misión.** Los dos tipos tienen «Título» y «XP de recompensa». En «Límite de app», el buscador filtra apps instaladas. Al elegir una, la app puede rellenar el título vacío. El límite diario debe ser positivo y los chips fijan 15, 30, 60 o 120 min. Este tipo añade penalización de HP y un interruptor de notificaciones. «Guardar» valida y guarda. «Cancelar» cierra el diálogo.
- **Eliminar misión / Eliminar recompensa.** La confirmación pregunta si se debe eliminar el elemento y muestra su nombre. «Eliminar» confirma y «Cancelar» cierra el diálogo.

### Datos que muestra

Posición en la lista, tipo, título, XP, racha positiva, estado de hoy y, para un límite de app, app objetivo, minutos usados o falta de medición, límite en minutos y penalización de HP. Para un hábito se muestra la barra de cumplimiento. «Sin misiones» aparece con la lista vacía.

### Diferencias frente a la referencia

La Agenda de la referencia usa horarios, duración y tickets de SMS. Misiones usa hábitos manuales y límites diarios por app. La edición, pausa y eliminación aparecen en el menú de cada tarjeta.

## Tienda

### Propósito

Crear recompensas personales y canjearlas con el oro obtenido en las misiones.

### Elementos de arriba abajo

La barra de estado marca 09:52 AM. El encabezado «Tienda» lleva el texto «Canjea el oro de tus misiones por recompensas que tú elijas.»

1. **Saldo.** Oro disponible para canjear. Muestra «Cargando saldo…» mientras llega el dato.
2. **Nueva recompensa.** Abre un formulario de nombre y precio en oro.
3. **Recompensa.** Emoji, nombre, precio y contador si ya se canjeó. «Canjear» descuenta oro y suma un canje. La papelera pide confirmación.
4. **Saldo insuficiente.** «Canjear» aparece deshabilitado cuando el precio supera el saldo. El intento de canje informa el resultado con «Recompensa canjeada» u «Oro insuficiente».
5. **Barra inferior.** Abre las otras pestañas. «Tienda» aparece seleccionada.

### Interacciones

«Nueva recompensa» abre el formulario. «Canjear» se habilita con saldo suficiente y la papelera abre la confirmación. Al volver del diálogo se muestra la lista actualizada.

Flujos que se abren desde esta pantalla.

- **Nueva recompensa.** «Nombre» y «Precio en oro». «Crear» guarda con nombre y precio entero positivo. «Cancelar» cierra el diálogo.
- **Eliminar misión / Eliminar recompensa.** La confirmación pregunta si se debe eliminar el elemento y muestra su nombre. «Eliminar» confirma y «Cancelar» cierra el diálogo.

### Datos que muestra

Saldo de oro. Cada recompensa muestra emoji guardado, nombre, precio y número de canjes a partir del primero. El formulario de alta usa el emoji predeterminado del contrato. Si la lista está vacía se muestra «Sin recompensas».

### Diferencias frente a la referencia

La referencia agrupa tickets y artículos de avatar bajo un tendero. La app muestra recompensas personalizables en una lista, con saldo, precio, canje y eliminación. La caja con X representa el emoji de cada recompensa.

## Estadísticas

### Propósito

Consultar actividad, resultados de misiones y balance RPG de los últimos siete días.

### Elementos de arriba abajo

La barra de estado marca 09:52 AM. El encabezado «Estadísticas» lleva el texto «Últimos 7 días».

1. **Tiempo en apps.** Suma semanal y barras diarias de minutos registrados en misiones con límite de app.
2. **Misiones.** Totales y barras diarias de completadas y fallidas. La escala sube hasta el mayor valor diario de las series.
3. **Balance semanal.** XP y oro ganados y HP perdidos durante el período. Los tres paneles son de lectura.
4. **Barra inferior.** Abre las otras pestañas. La pestaña activa dice «Estadísticas» o «Datos» en móviles estrechos.

### Interacciones

Desplazar para consultar los tres paneles. Los gráficos y totales se leen sin abrir un detalle por toque.

### Datos que muestra

Día del mes, minutos registrados por día, resultados por día y sumas semanales. El contrato suma minutos por misión APP_LIMIT registrada. La vista muestra «Sin actividad» si el repositorio entrega una lista vacía.

### Diferencias frente a la referencia

La referencia muestra una tarta de uso de hoy y un registro de misiones. La app presenta dos gráficas de barras semanales y un balance de XP, oro y HP.

## Ajustes

### Propósito

Gestionar la frecuencia de revisión, conceder permisos y consultar las reglas del juego.

### Elementos de arriba abajo

El encabezado dice «Ajustes». La hora del boceto es 09:52 AM.

1. **Modo guardián.** El interruptor activa o desactiva la revisión frecuente. Si falta acceso de uso, aparece el aviso.
2. **Permisos.** Cada fila indica «Concedido» o «Pendiente». Los botones pendientes abren Ajustes de Android o solicitan permiso de notificaciones.
3. **Revisar uso ahora.** Lanza la comprobación de uso. Se habilita al conceder acceso de uso.
4. **Reglas del reino.** Resume XP, oro, rachas, límite diario, HP, hábitos y niveles. Es un bloque de lectura.
5. **Barra inferior.** Abre las otras pestañas. «Ajustes» aparece seleccionada.

### Interacciones

Tocar la fila del guardián para cambiar su estado. Los accesos de permisos abren Android o una solicitud del sistema. «Revisar uso ahora» solicita una comprobación inmediata cuando hay acceso de uso.

Flujos que se abren desde esta pantalla.

- **Acceso de uso.** Abre la pantalla de acceso de uso de Android. Agenda Foco consulta de nuevo el permiso al regresar.
- **Notificaciones.** Si Android requiere el permiso y falta, aparece la solicitud del sistema. Si el permiso ya existe o la versión de Android no lo requiere, se abren los ajustes de notificaciones de Agenda Foco. El enlace de Ajustes abre esa misma pantalla directamente.

### Datos que muestra

Estado del guardián, estado de acceso de uso y notificaciones y reglas de progreso. La app vuelve a consultar permisos al regresar de Android.

### Diferencias frente a la referencia

La referencia pone controles de horas de SMS, juego y vídeo y presenta los permisos como interruptores. La app muestra estados y accesos a Android. Cada límite diario se edita en su misión, en minutos.

## Fuentes en el repositorio

- `app/src/main/java/com/osvaldo/questlife/ui/` · Las cinco pantallas, `QuestLifeRoot.kt`, `Permissions.kt` y `QuestLifeComponents.kt`.
- `app/src/main/java/com/osvaldo/questlife/data/` · `Contracts.kt` y `RpgRules.kt`.
- `PROGRESS.md` · Diseño del seguimiento de uso, hábitos y progresión.
- [Referencia visual](referencia-balsamiq.png).
