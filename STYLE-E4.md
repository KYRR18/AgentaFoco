# Estética "E4" para Agenda Foco

Tomada de la presentación `E4_Presentacion_16_Diapositivas.pptx` (Equipo 4 · FCC BUAP, Proyectos I+DI · Otoño 2026). Estilo académico/institucional limpio: azul marino, tarjetas azul pálido redondeadas, acento ámbar, títulos con serifa.

## Colores (extraídos de las diapositivas, por frecuencia de uso)

| Token | Hex | Uso en la presentación | Uso en la app |
|---|---|---|---|
| navy | `#0B2A5B` | Fondo de portada, títulos de diapositiva, textos destacados | `primary`, barra superior, títulos de pantalla, fondo del encabezado del héroe |
| navyDeep | `#0F3268` | Variante de navy | `primaryContainer` en tema oscuro, degradados sutiles |
| ink | `#1F2D3D` | Texto de cuerpo dentro de tarjetas | `onSurface`, `onBackground` |
| slate | `#5B6B7C` | Texto secundario, número de página | `onSurfaceVariant`, textos de ayuda, números |
| blue | `#0079BF` | Etiquetas en negrita de cada tarjeta, mosaicos de logo ("FCC", "E4") | `secondary`, etiquetas de sección, iconos, enlaces |
| amber | `#F5A623` | Acento único (mosaico "+") | `tertiary`: XP, oro, rachas, botón principal de acción, insignias |
| paleBlue | `#EAF2FB` | Fondo de tarjetas redondeadas | `surfaceVariant` / fondo de tarjetas |
| lightBlue | `#CADCFC` | Subtítulos sobre navy, número de página en portada | Texto secundario sobre navy, pistas/track de barras de progreso |
| white | `#FFFFFF` | Fondo de diapositivas de contenido, texto sobre navy | `background`, `surface`, `onPrimary` |

Colores semánticos (no están en la presentación; mantener sobrios): éxito `#2E8B57`, peligro/HP bajo `#C0392B`.

Tema oscuro (derivado, mismo carácter): fondo `#08182F`, superficie `#0B2A5B`, tarjetas `#123866`, texto `#EAF2FB`, secundario `#CADCFC`, blue `#4DA8E0`, amber `#F5A623`.

## Tipografía

- **Títulos:** serifa tipo Cambria → en Android usar `FontFamily.Serif` (Noto Serif). Negrita. Títulos de pantalla grandes (~28–34 sp), en navy.
- **Cuerpo y etiquetas:** sans tipo Calibri → `FontFamily.SansSerif` (Roboto). Cuerpo 14–16 sp en ink; etiquetas de tarjeta 16–20 sp en negrita y color blue.
- **Números pequeños:** 11–12 sp en slate (como el número de página "02").

## Formas y composición

- Tarjetas `roundRect`: fondo paleBlue, sin sombra o sombra mínima, esquinas ~14–16 dp, padding generoso (16–20 dp).
- Dentro de cada tarjeta: etiqueta corta en negrita color blue arriba, texto en ink debajo (patrón de la diapositiva "Problema y objetivo").
- Portada/encabezado: bloque navy con título en blanco grande y subtítulo en lightBlue; pequeños mosaicos redondeados de color (blue / amber / blue) como marca, al estilo "FCC + E4".
- Ámbar es el ÚNICO acento cálido: úsalo con moderación (XP, oro, CTA principal, insignias de racha).
- Líneas finas como separadores; formas `ellipse` solo para avatares/insignias.
- Indicador de sección/página discreto en slate (p. ej. "Nivel 03").
