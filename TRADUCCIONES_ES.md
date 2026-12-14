# Traducción española de MH4U Database

- Se completaron los 509 nombres de misión que tenían texto fuente; solo se conservan sin traducir `???` y los dos títulos de evento USJ que son nombres propios de colaboración.
- Se tradujeron los 509 objetivos no vacíos.
- Se tradujeron los 393 subobjetivos que contienen texto; los campos vacíos o `None` se dejaron tal como estaban.
- Los 29 efectos/alteraciones de monstruos ya tienen correspondencia española en la interfaz Kotlin.
- Se conservaron los valores originales en inglés y las columnas numéricas/relaciones de SQLite.
- Las traducciones de títulos con juegos de palabras son traducciones manuales no oficiales; los nombres de monstruos y marcas se mantienen como nombres propios cuando corresponde.

Validación: `PRAGMA integrity_check` devuelve `ok`. No se ejecutó una compilación Gradle ni una prueba dentro del emulador en este paso.
