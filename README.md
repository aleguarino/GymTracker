# Gym Tracker (Android)

Aplicación Android nativa sencilla con widget de pantalla de inicio y registro semanal.

## Funciones
- Widget 4x2 aprox. con los días de lunes a domingo; toca un día para marcar/desmarcar el entrenamiento.
- Contador de días entrenados durante la semana actual.
- Aplicación con vista semanal navegable y edición de semanas anteriores.
- Historial de todas las semanas en las que existe al menos un registro, más la semana actual.
- Almacenamiento local mediante SharedPreferences. No necesita cuenta, permisos especiales ni conexión a Internet.

## Requisitos para compilar
- Android Studio (versión reciente)
- JDK 17
- Android SDK 35 instalado desde SDK Manager
- Android Gradle Plugin 8.7.3 / Gradle 8.9

## Crear e instalar el APK
1. Descomprime la carpeta `GymTracker`.
2. Abre Android Studio y selecciona **Open**; elige la carpeta `GymTracker` (la que contiene `settings.gradle.kts`).
3. Si Android Studio solicita sincronizar o instalar componentes, acepta e instala Android SDK 35.
4. Ve a **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. El APK de depuración se generará en `app/build/outputs/apk/debug/app-debug.apk`.
6. Pasa ese APK al móvil Android y ábrelo para instalarlo. Si Android lo solicita, permite instalar aplicaciones desde esa fuente.
7. Mantén pulsada la pantalla de inicio, entra en **Widgets**, busca **Gym Tracker** y arrástralo a la pantalla.

## Uso
- En el widget, toca la inicial del día para marcarlo. Vuelve a tocarlo para desmarcarlo.
- Toca “Ver historial” o abre la aplicación para consultar semanas anteriores.
- En la aplicación, usa las flechas para cambiar de semana y marcar o desmarcar cualquier día de semanas pasadas.

Los datos se guardan en el almacenamiento privado de la aplicación. Si desinstalas la aplicación, Android puede borrar esos datos.
