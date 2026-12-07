# Criterios de prueba — alpha

Estado: pendiente de ejecutar CI y probar en TV real. No etiquetar como release estable.

1. CI: pruebas de modelo, lint, compilación, inspección de manifest y hash. Revisar dependencias y fijar acciones a SHA revisados antes de release estable. Verificar APK con apksigner.
2. En la TV: confirmar modelo, versión, descargador, espacio y acceso a Ajustes Android. No publicar número de serie, IP ni capturas con cuentas.
3. Instalar como aplicación normal. Abrir con mando. Comprobar cuadrícula 2×2, foco Orange, contraste blanco/rojo de Netflix, borde separado y lectura a distancia. Probar flechas, OK, Atrás, accesibilidad y ausencia de recortes (incluidos estados de 1 a 6 accesos).
4. Probar Netflix y YouTube; si falta app, guía clara. Configurar HDMI de Orange y probar el acceso; si no funciona, verificar fallback y conservar mando original. TDT igual. No conceder permisos extras por defecto.
5. Crear PIN local, repetirlo, probar incorrecto, cancelar, añadir/quitar/reordenar, conservar estado tras reinicio y restablecer por borrar datos de Family TV. Verificar que salir a ajustes no bloquea la recuperación.
6. Solo si la recuperación sin PC está probada: seleccionar Family TV como Home mediante opciones del sistema si existen. Verificar Home desde cada servicio y HDMI, cinco ciclos de standby/encendido/reinicio, volumen, mando y acceso original. Si no compatible, mantener como app y documentar limitación. No deshabilitar launcher original.
7. Release: clave persistente privada, build firmado no debug, verificar certificado y hash, revisar código/logs y coste cero; no publicar beta como estable. Prueba familiar: al menos 4 de 5 tareas sin ayuda.
