# Brisa TV

Inicio liviano para Android TV y Google TV, creado para usarse con un control remoto. Funciona desde Android 8 y está orientado a Android 14. Usa Java y las vistas nativas de Android. No requiere conexión a Internet, servicios de accesibilidad, permisos de almacenamiento ni una cuenta.

## Probarlo en la TV

1. En **Actions → Brisa APK**, elegí una ejecución correcta del repositorio. Descargá el artefacto **Brisa-TV** y extraelo.
2. Con la TV vinculada a ADB, ejecutá `adb install -r Brisa.apk` y luego `adb shell am start -W -n cr.brisa.tv/.Home`. También podés abrir Brisa desde las apps del televisor.
3. Probá las cuatro favoritas. YouTube, Xuper, Crunchyroll y HBO Max se identifican por su paquete o nombre instalado. Si aparece un signo +, pulsá OK y elegí la app. Mantené OK para reasignar cualquier posición.
4. Usá las flechas para moverte. Abajo lleva a **Todas las apps** y **Ajustes**. La lista incluye las aplicaciones que Android permite abrir desde el inicio. Atrás cierra la lista y, en modo de prueba, permite salir de Brisa.

Brisa se registra como posible app de inicio. La instalación no desactiva otros menús ni modifica el botón Inicio. Si aparece un selector, podés elegir **Solo una vez** para probar. La disponibilidad de un inicio predeterminado depende del fabricante. Si otra app redirige Inicio, esa configuración también puede influir.

La primera pantalla se dibuja sin esperar la consulta de paquetes. El reloj se actualiza por minuto mientras el menú está visible. La ilustración se genera durante la compilación. Las capturas de ejemplo usan iniciales en lugar de los iconos del televisor. Los tiempos indicados por ADB al abrir la app no miden el arranque del sistema ni el despertar del panel.

## Compilar

Al subir cambios a `main`, GitHub Actions ejecuta las pruebas, genera el APK, comprueba su firma y publica un artefacto descargable. También se puede iniciar manualmente con **Run workflow**.

En una PC con Java 17 y Node 20 o posterior, ejecutá `node build.mjs --preview` para probar la navegación y generar las dos vistas previas en `out/`. Para crear el APK, instalá Android SDK Platform 35 y Android Build Tools 35.0.0, definí `ANDROID_HOME` y ejecutá `node build.mjs`. El proyecto no descarga bibliotecas de terceros. Solo se empaquetan los archivos de la app.

## Firma

El flujo usa una clave temporal de prueba si no se configuran secretos. Cada compilación con una clave distinta requiere desinstalar la versión anterior de Brisa y volver a asignar las favoritas. Para actualizaciones que conserven los ajustes, configurá antes de la primera instalación los secretos de Actions `BRISA_KEYSTORE_B64` (almacén PKCS12 en Base64, alias `brisa`) y `BRISA_PASSWORD` (misma contraseña para el almacén y la clave). Conservá el original en una ubicación privada. No subás claves al repositorio.

## Inicio Brisa • complemento opcional

Si la TV sigue abriendo Google TV y querés que se muestre Brisa a continuación, descargá el artefacto **Inicio-Brisa**. Instalá únicamente `InicioBrisa.apk` si Brisa ya funciona. Ambos tienen paquetes independientes. También podés compilar el complemento con `node build.mjs --inicio`.

1. Abrí **Inicio Brisa → Abrir Accesibilidad** en la TV. Leé el aviso y activá **Inicio Brisa** si estás de acuerdo y el equipo lo permite.
2. Desde otra app, pulsá Inicio. Es posible que Google TV aparezca brevemente. La respuesta al despertar depende de cuándo Android active el servicio y del evento que emita la TV.
3. Para suspender la redirección abrí **Todas las apps → Inicio Brisa → Pausar**. Para desconectarla por completo desactivá **Inicio Brisa** en los ajustes de Accesibilidad. También podés desinstalar solo el complemento.

El complemento escucha únicamente cambios de estado de ventanas del paquete de Google TV. Compara su clase con las actividades de inicio que declara Android. No lee texto, teclas, el árbol de vistas ni capturas de pantalla. No pide acceso a Internet ni graba eventos. Guarda localmente si pausaste la función. Si la TV impide activar el servicio o abrir Brisa desde segundo plano, se puede seguir usando Brisa manualmente.
