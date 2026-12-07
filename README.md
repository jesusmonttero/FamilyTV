# Family TV

Launcher Android TV sencillo y local, orientado al uso con mando. Prototipo alfa **sin validar en hardware**. No requiere cuentas propias, servidores, publicidad ni permiso INTERNET. No sustituye el sistema Android ni las aplicaciones oficiales.

## Estado
- Android 9+ (API 28), Kotlin, vistas nativas, Gradle 8.9, JDK 17; compilación objetivo SDK 35.
- Inicio: Orange TV, Netflix (blanco/rojo), TDT y YouTube (rojo/blanco). Configuración local de 1–6 accesos, orden y PIN, foco D-pad nativo.
- Netflix/YouTube: intenta abrir aplicaciones instaladas. HDMI/TDT: intenta usar una actividad de sistema compatible; si no existe o no es inequívoca, muestra guía para selector de entradas. **No se ha verificado en Xiaomi.**
- Home: registra candidato a launcher sin cambiar el predeterminado. No usar root, accesibilidad ni deshabilitar launcher del fabricante.

## Compilación
En un repositorio público, usar runner estándar Linux de GitHub Actions (sin runners de pago). El workflow ejecuta pruebas, lint y ensambla un APK de depuración; no publica releases automáticamente. En local: instalar JDK 17, Android SDK 35 y Gradle 8.9; gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug.

## Prueba e instalación segura
El APK debug es desechable y solo sirve para pruebas controladas. Una clave debug puede cambiar en cada runner; no se garantiza actualización sobre una instalación anterior. Para distribución estable hace falta una clave release persistente, secreta y respaldada, verificar firma y SHA-256, y publicar un asset directo HTTPS en GitHub Releases (aún no configurado). No subir claves, datos reales, PIN, IP, logs de la TV ni fotos identificables. Antes de instalar sin PC comprobar disponibilidad de un descargador oficial/gratuito en la TV y el procedimiento de recuperación. Instalar sin modificar launcher predeterminado; abrir Family TV como app primero. Validar todas las pruebas de TEST_PLAN.md antes de cambiar Home; no desactivar el launcher original. Si falla, desinstalar desde Ajustes Android; borrar datos solo de Family TV restablece el PIN y preferencias (no las cuentas de streaming).

El PIN es una barrera contra cambios accidentales, no un mecanismo de seguridad del sistema. Sin control remoto, sin telemetría y sin copia de seguridad Android. Los servicios externos conservan sus propios permisos y términos. Los nombres de servicios son referencias descriptivas; no se incluyen logotipos oficiales.
