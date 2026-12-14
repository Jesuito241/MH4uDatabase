# MH4U Database (Compose + Material 3)

App nueva desde cero: solo se conservan los datos del proyecto viejo (base SQLite e imagenes). Desarrollado por la Zaxproject community.

- Base: `app/src/main/assets/databases/mh4u.db.zip` (se descomprime la primera vez que se abre la app)
- Imagenes: `app/src/main/res/drawable-nodpi/` (se buscan por el nombre guardado en la base: `icon_name`, `map`)
- Compilar: `.github/workflows/build.yml` (Actions > Build APK > descargar el artefacto)

Hecho: menu lateral, Monstruos, Armas, Sets de armaduras (con espacios), Misiones, Objetos, Combinaciones,
Ubicaciones, Adorno, Habilidades, Constructor de sets y Lista de deseos.
Opciones: paleta de colores (fondo siempre negro).
Opciones: paleta de colores y fondo de pantalla personalizado (imagen de la galeria, copia privada reducida a 2400 px, con control para oscurecerla).
Camaradas (felyne): 184 armas y 349 armaduras con nombres en espanol, estadisticas, resistencias y materiales leidos de la base de MH4G recuperada
(`MH4G_LINQ_RECUPERADA`). Las que solo existen en MH4G (Japon/Corea) van en su propio grupo. El sprite de las armas de gato es `icon_cutting` / `icon_blunt`.
Falta: la tabla de equipos de camaradas (`DB_FelyTeam`, 67 filas) todavia no se usa. 'F Yukumo Bonito' no existe en MH4G y sigue sin nombre en espanol.
Barra superior en forma de pastilla con la lupa en TODAS las pantallas (menos la propia busqueda). No distingue acentos.
Combinaciones: orden del juego (como la captura) y filtro.
Constructor de sets (1.5.3): arma, armadura y amuleto personalizado; joyas en sus ranuras con indicadores circulares compactos.

Version: 1.6.1 (versionCode: 100 + número de ejecución de GitHub Actions; valor local 198).
Novedades 1.5.6: pantalla independiente de Actualizaciones con acceso directo en la barra superior e indicador de nueva Release; papelera para quitar el arma equipada de un set sin borrar el arma personalizada guardada. Actualizaciones ya no aparece dentro de Opciones.
Ajustes 1.5.5: estados del Fatalis negro completados con la fuente MH4G. Constructor de sets: raw volátil y armas/armaduras personalizadas (tablas `custom_weapon` / `custom_armor` en user.db).
Datos 1.5.5: reliquias (87 armas, 126 modelos de armadura), misiones de expedición (64 desbloqueos, 159 misiones de gremio de rango G) y 126 trueques del Abuelo Verdurita, fusionados en la base principal.
Datos 1.5.4: tolerancias de veneno, sueño, parálisis y demás estados completadas para Fatalis Carmesí y Fatalis Blanco con la fuente MH4G.
Limpieza: se quito la tabla `item_to_quest` (34.581 filas) porque la app no la usa.

Rendimiento (beta 1.2): iconos en cache de memoria decodificados fuera del hilo principal (`IconCache` en Common.kt),
barras de filo dibujadas en un solo Canvas, filas de armas sin IntrinsicSize, transiciones de navegacion cortas,
pagina vecina de las pestanas ya preparada y APK release (R8) en el workflow; la debug queda de respaldo.
Armas: ficha con pestanas Detalle y Familia (Familia / Mejoras con nivel / Final), municion, cargas y revestimientos.
Camaradas: las armas de MH4U/MH4G no tienen filo en ninguna fuente; solo se muestra donde hay dato.

Beta 1.3: Objetos se divide en tres pestanas: Objetos, De mision (mapa, suministros de la mision y libros de la lista de monstruos; columna `items.category`)
y DLC Japon (25 objetos exclusivos de la version japonesa, con su nombre original en japones; antes decian "42").
Dano de monstruos: tablas como la guia de referencia (iconos, negrita en zonas debiles >=45 fisico / >=25 elemental, partes y estados en espanol)
y tabla de estados (inicial, incremento, maximo, duracion, dano). Se agrego `status_ko.png`.
Armas: cada fila se prepara fuera del hilo principal (`WRow`), 3 textos + 1 Canvas por fila, indice `idx_weap_family`.


Firma y actualizaciones: la APK Release usa una clave permanente configurada mediante secretos de GitHub. Consulta `FIRMA_GITHUB.md` antes de ejecutar el workflow por primera vez. Instala el artefacto Release, no Debug.


## Hoja de ruta
- **1.5 (estable):** calculadora de daño (sección propia), modo claro/oscuro y color del texto, sección Acerca de con créditos,
  armas con iconos de elemento y martillito de fabricación, armadura de camaradas en sets, 38 misiones de evento nuevas.
- **1.6 (pendiente):** hitzones: elegir la parte de un monstruo en la calculadora y rellenar las zonas de golpe solas;
  mejoras pendientes de hitzones y enlace al GitHub del proyecto en Acerca de.


## Créditos y agradecimientos

Gracias a [Kiranico](https://kiranico.com/es/mh4u/), [kamegami13](https://github.com/kamegami13/MonsterHunter4UDatabase), [Gathering Hall Studios](https://github.com/gatheringhallstudios), la [MH4U Wiki](https://monsterhunter.fandom.com/es/wiki/Monster_Hunter_4_Ultimate), [The Calculating Palico](https://github.com/mrmin123/the-calculating-palico), [MH4U Effective Power Calc](https://github.com/jordanranson/mh4u-effective-power-calc) por sus recursos, datos y aportaciones.

**Developer:** [Jesuito241](https://github.com/Jesuito241)


## Actualizador y Releases
La app consulta las Releases de https://github.com/Jesuito241/MH4uDatabase. Para publicar una versión nueva (1.5.6, 1.6.0…) lee `ACTUALIZACIONES.md`.
