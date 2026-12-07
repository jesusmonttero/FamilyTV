# Family TV

Launcher Android TV sencillo y local, orientado al uso con mando. Prototipo alfa **sin validar en hardware**. No requiere cuentas propias, servidores, publicidad ni permiso INTERNET. No sustituye el sistema Android ni las aplicaciones oficiales.

## Estado
- Android 9+ (API 28), Kotlin, vistas nativas, Gradle 8.9, JDK 17; compilación objetivo SDK 35.
- Inicio: Orange TV, Netflix (blanco/rojo), TDT y YouTube (rojo/blanco). Configuración local de 1–6 accesos, orden y PIN, foco D-pad nativo.
- Netflix/YouTube: abre la app instalada o permite buscar la app oficial en Google Play. HDMI/TDT: intenta usar una actividad de sistema compatible. Si el intento falla, muestra cómo usar el selector de entradas. **Pendiente de verificar en la Xiaomi.**
- Home: registra candidato a launcher sin cambiar el predeterminado. No usar root, accesibilidad ni deshabilitar launcher del fabricante.

## Compilación
En un repositorio público, usar runner estándar Linux de GitHub Actions (sin runners de pago). El workflow ejecuta pruebas, lint y ensambla un APK de depuración; no publica releases automáticamente. En local: instalar JDK 17, Android SDK 35 y Gradle 8.9; gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug.

### Firma de distribución

Para generar un APK firmado de distribución con `gradle :app:assembleRelease`, proporciona estas variables en un entorno bajo el control del propietario:

| Variable | Contenido |
| --- | --- |
| `FAMILYTV_RELEASE_KEYSTORE` | Ruta al almacén de claves privado |
| `FAMILYTV_RELEASE_STORE_PASSWORD` | Contraseña del almacén |
| `FAMILYTV_RELEASE_KEY_ALIAS` | Alias de la clave de FamilyTV |
| `FAMILYTV_RELEASE_KEY_PASSWORD` | Contraseña de la clave |

Guarda una copia segura del almacén y usa la misma clave para cada actualización de distribución. Incrementa `versionCode` y verifica el certificado y el SHA-256 antes de distribuir el APK. El proceso de GitHub Actions genera el APK de pruebas con firma de depuración.

## Prueba e instalación segura
El APK debug es desechable y solo sirve para pruebas controladas. Una clave debug puede cambiar en cada runner; no se garantiza actualización sobre una instalación anterior. Para distribución estable hace falta una clave release persistente, secreta y respaldada, verificar firma y SHA-256, y publicar un asset directo HTTPS en GitHub Releases (aún no configurado). No subir claves, datos reales, PIN, IP, logs de la TV ni fotos identificables. Antes de instalar sin PC comprobar disponibilidad de un descargador oficial/gratuito en la TV y el procedimiento de recuperación. Instalar sin modificar launcher predeterminado; abrir Family TV como app primero. Validar todas las pruebas de TEST_PLAN.md antes de cambiar Home; no desactivar el launcher original. Si falla, desinstalar desde Ajustes Android; borrar datos solo de Family TV restablece el PIN y preferencias (no las cuentas de streaming).

Tras cinco PIN incorrectos consecutivos, Ajustes se bloquea durante un minuto. Cerrar y volver a abrir FamilyTV durante ese minuto conserva el bloqueo. Los accesos a televisión y vídeo siguen disponibles. Sin control remoto, sin telemetría y sin copia de seguridad Android. Los servicios externos conservan sus propios permisos y términos. Los nombres de servicios son referencias descriptivas; no se incluyen logotipos oficiales.
