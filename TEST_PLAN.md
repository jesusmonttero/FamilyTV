# Criterios de prueba — alpha

Estado: pendiente de ejecutar CI y probar en TV real. No etiquetar como release estable.

1. CI: pruebas de modelo, lint, compilación, inspección de manifest y hash. Revisar dependencias y fijar acciones a SHA revisados antes de release estable. Verificar APK con apksigner.
2. En la TV: confirmar modelo, versión, descargador, espacio y acceso a Ajustes Android. No publicar número de serie, IP ni capturas con cuentas.
3. Instalar como aplicación normal. Abrir con mando. Comprobar cuadrícula 2×2, foco Orange al iniciar, contraste blanco/rojo de Netflix, borde separado y lectura a distancia. Probar flechas, OK, Atrás, accesibilidad y ausencia de recortes (incluidos estados de 1 a 6 accesos). Al volver de otra app, comprobar que el foco se conserva.
4. Probar Netflix y YouTube. Probar también el aviso y el enlace oficial a Google Play con una app del catálogo que falte. Configurar HDMI de Orange y probar el acceso; si no funciona, verificar fallback y conservar mando original. TDT igual. No conceder permisos extras por defecto.
5. Crear PIN local y repetirlo. Hacer cinco intentos incorrectos, cerrar y reabrir FamilyTV, verificar que Ajustes se bloquea durante un minuto y comprobar que el PIN correcto restablece los intentos. Probar cancelar, añadir/quitar/reordenar, conservar estado tras reinicio y seguir la guía de recuperación al olvidar el PIN.
6. Solo si la recuperación sin PC está probada: seleccionar Family TV como Home mediante opciones del sistema si existen. Verificar Home desde cada servicio y HDMI, cinco ciclos de standby/encendido/reinicio, volumen, mando y acceso original. Si no compatible, mantener como app y documentar limitación. No deshabilitar launcher original.
7. Release: clave persistente privada, build firmado no debug, verificar certificado y hash, revisar código/logs y coste cero; no publicar beta como estable. Prueba familiar: al menos 4 de 5 tareas sin ayuda.
