# Diagnóstico HW — v0.3 (añade información completa, batería y sensores)

Incluye pruebas de colores, AMOLED, táctil, vibrador y linterna (resultados solo de la sesión).

## Compilar en GitHub
1. Crea un repositorio y sube el **contenido** de esta carpeta (incluida `.github`).
2. Abre *Actions* → *Compilar APK*.
3. Al terminar en verde, descarga el artefacto `DiagnosticoHW-debug` e instala el APK.

En local: abre la carpeta en Android Studio (JDK 17, Gradle 8.10.2). No incluye Gradle Wrapper.

## Arquitectura (MVVM por capas)
| Módulo | Función | Estado |
|---|---|---|
| `app` | Presentation: Compose y ViewModels | Fase 1 |
| `core` | Tipos comunes (estados) | Fase 1 |
| `domain` | Modelos, contratos, puntuación | Fase 1 |
| `hardware` | Implementaciones sobre APIs Android | Fase 1 |
| `data` | Room e historial | Fase 9 |
| `diagnostics` | Lógica de las pruebas | Fase 3 |
| `reports` | PDF | Fase 9 |

Dependencias: `app → hardware → domain → core`. Carpetas: `<módulo>/src/main/kotlin/com/diagnostico/<módulo>/`.

Librerías actuales: Compose Material 3, Activity, Lifecycle, JUnit. Después: CameraX (F4), Room (F9).

Android mínimo: 8.0 (API 26). `targetSdk` 35; habrá que subirlo antes de publicar en Google Play.

## Limitaciones principales
- IMEI y número de serie restringidos desde Android 10 para apps normales: comprobación manual (`*#06#`).
- El botón de encendido no se puede interceptar de forma general.
- Los defectos de pantalla requieren inspección visual del usuario.
- Capacidad real de batería, corriente, micrófonos y lentes secundarias dependen del fabricante.
- Wi-Fi y Bluetooth exigen permisos que varían según la versión.

## Plan
1 Base · 2 Información · 3 Pantalla y táctil · 4 Audio, cámara, vibrador, linterna · 5 Batería ·
6 Conectividad y GPS · 7 Sensores y botones · 8 IMEI · 9 Historial y PDF · 10 Pruebas
