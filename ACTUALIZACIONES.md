# Actualizaciones desde GitHub Releases

La pantalla **Actualizaciones** se abre desde el icono de reloj con flecha, junto a la lupa en la barra superior. Usa únicamente la API pública de GitHub:

`https://api.github.com/repos/Jesuito241/MH4uDatabase/releases/latest`

- **Consulta:** compara el `tag_name` de la última Release publicada con el `versionName` instalado (admite prefijo `v`/`V`; `1.10.0` es mayor que `1.9.0`). Si coinciden, avisa de que ya tienes la última.
- **Notas y APK:** muestra el `body` como notas de versión y descarga el APK Release adjunto en `assets` (nunca `debug` ni `unsigned`).
- **Verificación:** comprueba tamaño y SHA-256 (cuando GitHub da el `digest`), `applicationId`, `versionCode` superior, SDK mínimo y firma antes de ofrecer **Instalar actualización**.
- **Comprobación automática:** al abrir la app, como máximo cada 12 h (15 min tras un fallo). La comprobación automática se puede activar o desactivar desde la propia pantalla de Actualizaciones. No hay notificaciones ni servicios en segundo plano.

Lo único que no se puede automatizar es el último toque en Android: la confirmación del instalador y, la primera vez, el permiso "instalar apps desconocidas" para MH4U Database. Una app que no es del sistema no puede instalar sin que el usuario confirme.

## Publicar una versión nueva (automático)

No hay que crear la Release a mano ni publicar borradores. Elige una de las dos formas:

**A) Desde GitHub, sin tocar Git:** pestaña **Actions → Build APK → Run workflow**, escribe la versión (por ejemplo `1.5.6`) y pulsa el botón verde.

**B) Con un tag:** crea y sube el tag `1.5.6` (o `v1.5.6`).

En ambos casos el workflow:

1. Compila el APK Release firmado con `versionName` = la versión indicada y `versionCode` = 100 + número de ejecución.
2. Crea la Release **ya publicada** (si existía como borrador, la publica) con el APK adjunto y como notas la sección correspondiente a la versión publicada de `CHANGELOG.md` (si no existe, pone el número de versión).
3. La app la detecta en la siguiente comprobación (`/releases/latest` solo ve Releases publicadas).

Si ejecutas el workflow sin escribir versión, o haces un push normal, solo compila los artefactos Debug/Release y **no publica nada**.

Para que Android permita actualizar encima conserva el mismo `applicationId` y la misma clave de firma (ver `FIRMA_GITHUB.md`). El `versionCode` sube solo.
