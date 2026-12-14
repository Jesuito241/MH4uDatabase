# Firma permanente para actualizar la app sin desinstalarla

La APK **Release** debe firmarse siempre con la misma clave. No cambies ni regeneres esa clave en futuras versiones: Android rechazará la actualización si la firma cambia.

## Secretos que necesita GitHub Actions

En el repositorio de GitHub abre **Settings → Secrets and variables → Actions → New repository secret** y crea estos cuatro secretos:

- `MH4U_KEYSTORE_BASE64`: contenido Base64 del archivo `mh4u-release-key.jks`.
- `MH4U_STORE_PASSWORD`: contraseña del almacén.
- `MH4U_KEY_ALIAS`: alias de la clave.
- `MH4U_KEY_PASSWORD`: contraseña de la clave.

El workflow `.github/workflows/build.yml` los usa para firmar cada APK Release. No pongas la clave ni las contraseñas en el código fuente, en el YAML o en un commit.

## Crear una clave propia (una sola vez)

Con Java instalado, ejecuta:

```bash
keytool -genkeypair -v -keystore mh4u-release-key.jks -storetype JKS -keyalg RSA -keysize 2048 -validity 10000 -alias mh4u-release
```

Guarda la contraseña y el alias en un lugar seguro. Para obtener el valor del secreto `MH4U_KEYSTORE_BASE64` en Linux/macOS:

```bash
base64 -w 0 mh4u-release-key.jks
```

En macOS, si `-w 0` no está disponible, usa `base64 mh4u-release-key.jks | tr -d '\n'`.

Copia toda la salida como valor del secreto `MH4U_KEYSTORE_BASE64`. Usa la misma contraseña del almacén en `MH4U_STORE_PASSWORD`, el alias elegido en `MH4U_KEY_ALIAS` y la contraseña de la clave en `MH4U_KEY_PASSWORD`.

## Actualizaciones

- `applicationId` permanece como `com.mh4u.database`; no lo cambies.
- `versionCode` sube solo: en GitHub Actions vale 100 + el número de ejecución del workflow (siempre mayor que el anterior). Ya no hay que subirlo a mano.
- `versionName` es informativo; puede cambiar libremente.
- Debug y Release se firman ahora con la misma clave y tienen el mismo `applicationId`, así que se pueden instalar una encima de la otra sin perder datos. Para uso diario instala el artefacto **MH4U-Database-release**.
- Si la app instalada anteriormente fue firmada con una clave Debug diferente, Android puede exigir desinstalar esa versión una sola vez. Eso borra sus datos locales; exporta o respalda lo importante antes. Después de instalar la primera Release con esta clave, las siguientes actualizaciones conservarán los datos.

## Si Android no deja instalar la actualización

1. En la pestaña del workflow, abre el resumen de la ejecución: el paso "Show APK signature fingerprint" lista el SHA-256 de la firma y el versionCode de cada APK.
2. Compara con la app instalada (en un PC con las build-tools: `apksigner verify --print-certs la_apk_vieja.apk`).
   - **SHA-256 distinto** = la versión vieja se firmó con otra clave (por ejemplo, una clave Debug automática de una compilación anterior). No hay arreglo posible: hay que desinstalar una sola vez. Mensaje típico: "la aplicación no se instaló: el paquete entra en conflicto con otro existente".
   - **Misma firma pero versionCode menor en la APK nueva** = "downgrade". Con el versionCode automático no debería pasar; si la app instalada tiene un código mayor, hay que subir el 100 de `app/build.gradle.kts`.
3. Si la versión vieja es una Debug y hay que desinstalarla, se pueden rescatar las listas y sets antes (necesita depuración USB; no funciona con Release):
   `adb exec-out run-as com.mh4u.database cat databases/user.db > user.db`
   Tras instalar la nueva versión (Debug, firmada con la clave fija) se restaura con:
   `adb push user.db /data/local/tmp/user.db` y `adb shell run-as com.mh4u.database cp /data/local/tmp/user.db databases/user.db`
   (cierra la app antes de copiar). El wallpaper personalizado no se rescata así.
