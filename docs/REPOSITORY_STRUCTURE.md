# Estructura del repositorio

- `app/`: aplicación Android nativa. Código Kotlin/Compose en `src/main/java`, recursos empaquetados en `src/main/res`, assets locales en `src/main/assets`, pruebas unitarias en `src/test` y pruebas instrumentadas en `src/androidTest`.
- `website/`: sitio web estático, estilos, scripts, recursos visuales y descargas generadas por CI.
- `clinical_images/`: biblioteca fuente de imágenes clínicas/educativas organizada por tema; no es la carpeta de recursos de ejecución Android.
- `docs/`: arquitectura, firma Android y documentación técnica.
- `.github/workflows/`: compilación Android, pruebas y publicación web.
- `.github/scripts/`: automatización auxiliar.

La raíz se reserva para archivos de entrada y configuración: `README.md`, `PROJECT_STATUS.md`, configuración Gradle y `.gitignore`. No colocar imágenes ni material clínico suelto en este nivel.

Antes de mover o renombrar recursos de `app/src/main/res/`, buscar todas las referencias Kotlin/XML y compilar Android. La biblioteca fuente permanece separada de los recursos empaquetados en el APK.
