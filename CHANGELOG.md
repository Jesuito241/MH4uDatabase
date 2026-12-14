## 1.6.1 (cambios nuevos) — Ballestas, Constructor Automático y defensas

- **Armas · ballestas**: se quitan los filtros de elemento/estado y «Con despertar» (las ballestas no los usan). Ahora hay filtros propios: **Disparo rápido** (ballesta ligera) o **Fuego en cuclillas** (ballesta pesada, la munición que dispara seguida agachada) y **Munición** (lo que lleva cargado). Se elige el tipo (Normal, Perforante, Perdigón, Explosivo, Grupo, Veneno, Parálisis, Sueño, Fatiga, Recuperación, Fuego, Agua, Rayo, Hielo, Dragón, Cortante, Explosión…), opcionalmente el nivel, y se ordena de menos a más (o al revés). Cada fila muestra el dato filtrado (p. ej. «Fuego · 3 disparos · Corto»). Solo salen los tipos que existen en esa ballesta.
- **Constructor Automático** (buscador rehecho):
  - Busca para cada combinación de 5 piezas la colocación que **gasta menos ranuras** (una joya pequeña que justo llega al nivel gana a una grande que se pasa), así aprovecha las armaduras que ya traen los puntos y deja ranuras libres para otras habilidades.
  - Las ranuras de cada pieza y del amuleto se rellenan según las joyas colocadas (como en Sets personalizados).
  - Aviso bajo «Resultados»: «Búsqueda completa» (son los mejores posibles) o «Se agotó el tiempo».
  - Con 4 o más habilidades pedidas busca más tiempo (20 s en vez de 8 s) para ser más meticuloso.
  - Ya no se queda en la primera zona de combinaciones: poda por puntuación (defensa máxima − ranuras gastadas) y guarda las 60 mejores.
  - Reordena con sinergia: suma habilidades extra que quedan activas y resta habilidades negativas activas.
  - Descarta piezas dominadas también por sus penalizaciones en otros árboles.
  - Los 5 resultados son distintos entre sí (cada uno cambia al menos 2 piezas) y el título del set indica cuántas joyas usa.
  - El rango ahora se decide por la rareza de **cada pieza** (8 o más = G): piezas de rareza 10 (p. ej. «Reina Rebelde J») se colaban en rango alto.
- **Base de datos** (verificada contra la base recuperada de MH4G Dex):
  - 41 piezas de rareza 9-10 (GX Hunter's, Esurient, Tempest, Welkin, Fatalis carmesí… y Amplifeathers) no tenían defensa máxima: se rellenan.
  - Lagombi Greaves S: defensa máxima 118 → 120.
  - Seltas Guards S: resistencia al dragón −4 → 4.
  - 49 piezas colaboración que salían en japonés (Zodias, Booyah, Legend J, Treason King, Champion's…) pasan a tener nombre en inglés/español (se conserva el japonés en `name_ja`).
  - Versión interna de la base de datos 28 → 29.

## 1.6.1 — Familias de armas, enlaces, filtros y Constructor Automático

- **Armas · familia**: la pestaña Familia ya no muestra el árbol completo. Una arma primaria enseña toda su familia; cualquier otra enseña solo su línea (ancestros, ella misma y sus mejoras alternativas/ramas posteriores).
- **Armas · filtros**: chips de elemento y estado (Fuego, Agua, Rayo, Hielo, Dragón, Veneno, Parálisis, Sueño, Explosión) con orden de más débil a más fuerte (o inverso) y opción «Con despertar». Funciona junto a «Solo formas finales».
- **Monstruos**: las misiones de la pestaña Misiones abren la ficha de la misión.
- **Sets de armaduras**: al tocar una habilidad (en SET y en cada pieza) se abre su ficha.
- **Constructor Automático** (nuevo, en el menú): eliges rango (bajo, alto, G), cazador, género, ranuras del amuleto (sin habilidades) y las habilidades deseadas. Busca sets con joyas que las consigan, o indica «Imposible». Los resultados se pueden guardar en el Constructor de Sets.
- **Base de datos**: nueva columna `armor_families.rank` (LR/HR/G, estimada). Versión interna 27 → 28.

## 1.6 — Gore Magala, idioma sin reinicio y armas finales

- **Mapas de daño**: se añaden los mapas de **Gore Magala** y **Gore Magala caótico** (monstruos 86 y 87) a `monster_zone_maps`, con la leyenda en inglés como el resto. En esos dos mapas el cuerpo, el muslo trasero y la cola de abajo venían sin color y se rellenaron con el color de su parte. Fatalis, Fatalis Carmesí y Fatalis Blanco no se tocan.
- **Cambio de idioma**: ya no se cierra ni se mata la app. Al confirmar, se guardan el idioma y se limpia la caché, y la interfaz se reconstruye al momento (vuelves a la pantalla de inicio). Se eliminó `restartFromScratch()`.
- **Pestañas**: las pantallas con 2 o 3 pestañas (Reliquias, Intercambio, Constructor de sets, Calculadora) ocupan ahora todo el ancho con el mismo tamaño, en vez de quedar pegadas en el centro/izquierda.
- **Armas**: cada tipo de arma tiene un botón **Solo formas finales** al principio de su lista (arma sin mejoras posteriores de cada rama), con contador. Se muestran sin sangría de árbol.
- **Reliquias · nombres en español**: se alinean con los de la sección Armas los nombres de las 30 armas de reliquia que existen también como armas normales. Por ejemplo Elendskraft pasa de «Poder de la Desdicha» a «Pena». Cambios:
  - Jawblade: «Hoja Mandibular» → «Hoja de mandíbula»
  - Poison Battleaxe: «Hacha de Batalla Venenosa» → «Hacha guerra venen.»
  - Golden Falchion: «Falchión Dorado» → «Falcata de oro»
  - Guild Knight Sabers: «Sables del Caballero del Gremio» → «Sables cab. gremio»
  - Vprey Claws: «Garras de Vprey» → «Garras de Velociprey»
  - Leonid Starcrusher: «Leonid Rompeestrellas» → «Leonid Partestrellas»
  - Gold Chordmaker: «Creador de Acordes Dorados» → «Armonizador de oro»
  - Basarios Rock: «Roca de Basarios» → «Roca Basarios»
  - Babel Spear: «Lanza de Babel» → «Venablo de Babel»
  - Silver Prominence: «Prominencia Plateada» → «Prominencia de plata»
  - Tusk Lance: «Lanza Colmillo» → «Lanza colmillo»
  - General's Arbalance: «Arbalance del General» → «Arbalanza general»
  - Silver Rook: «Torre Plateada» → «Grajo de plata»
  - Full Voltage: «Voltaje Máximo» → «Voltaje máximo»
  - Tyrannenarm: «Brazo del Tirano» → «Arma tiránica»
  - Princess Panoply: «Panoplia de la Princesa» → «Panoplia de princesa»
  - Dragonmaiden Axe: «Hacha de la Doncella Dragón» → «Hacha dracodoncella»
  - Rough Edge: «Filo Tosco» → «Filo grueso»
  - Elite Blade: «Hoja de Élite» → «Filo de élite»
  - Dear Lutemis: «Querida Lutemis» → «Caro Lutemis»
  - Elendskraft: «Poder de la Desdicha» → «Pena»
  - Bone Staff: «Bastón Óseo» → «Bastón de hueso»
  - Leumundslist: «Leumundslist» → «Truco maestro»
  - Metal Mauler: «Vapuleador Metálico» → «Machacametales»
  - Barro Barrel: «Cañón de Barroth» → «Cañón de barro»
  - Dual Threat: «Doble Amenaza» → «Doble amenaza»
  - Chaos Wing: «Ala del Caos» → «Ala del caos»
  - Icesteel Bow: «Arco de Acero Helado» → «Arco de acero gélido»
  - Akantor Bow: «Arco de Akantor» → «Arco Akantor»
  - Bow of Rack & Ruin: «Arco de la Ruina Total» → «Dolor y calamidad»
- Las 53 armas de reliquia que no existen en la sección Armas no se han tocado.
- Versión interna de la base de datos 26 → 27.

## 1.5.9 — Idioma y mapas de zonas de daño

- **Idiomas**: se vacía la caché de consultas al cambiar de idioma. Así se vuelven a cargar en inglés o español los nombres y descripciones de objetos del Intercambio, las zonas, los hábitats y los textos explicativos, en lugar de conservar los valores del idioma anterior.
- **Mapas de daño**: se integran 78 mapas por ID de monstruo en la base SQLite (`monster_zone_maps`), con las imágenes WebP dentro de la propia base como BLOB.
- **Monstruos**: la pestaña Daño muestra la vista previa del mapa debajo de las tablas de daño físico/elemental y encima de la tabla de resistencias a estados. Al tocar la vista previa se abre la imagen ampliada.
- **Leyendas**: el título y los cuatro niveles de daño incrustados en las imágenes se traducen al inglés.
- **Cobertura**: Gore Magala, Gore Magala caótico y Fatalis/Fatalis Carmesí/Fatalis Blanco no tienen mapa en los archivos recibidos, así que no se generaron imágenes falsas.
- Versión interna de la base de datos 25 → 26.

## 1.5.8 — Wyporium

- **Intercambio**: la pantalla tiene ahora dos pestañas, "Abuelo Verdurita" (como antes) y **Wyporium**. Wyporium muestra los 128 intercambios con icono y nombre de cada objeto (en español o inglés según el idioma de la app), agrupados por la misión que los desbloquea. Los 24 intercambios que piden **dos objetos** los muestran ambos. Buscador por objeto o misión; tocar un objeto abre su ficha y tocar la cabecera de la misión abre la misión.
- **Misiones**: nueva sede **Trades** en el desplegable (junto a Aldea, Gremio, Evento y Expedición) con las 39 misiones que desbloquean intercambios del Wyporium, agrupadas por estrellas como el resto de sedes.
- **Datos**: tabla nueva `wyporium_trade` (128 filas, sacada de MH4G) en la base principal; enlaza con `items` y `quests` por id (verificado por nombre en inglés). La tabla antigua `wyporium` no se ha tocado ni se usa. Versión interna de la base 24 → 25.

## 1.5.7 — English data test
- Recovered English names and objectives for 57 event quests from the supplied MH4G SQLite, matched by quest ID.
- Manually translated 14 Japan-only event quest titles for English display; preserved the Japanese title in `name_ja`.
- Recovered Spanish names/objectives where the secondary database had Spanish strings; manually translated the 14 Japan-only titles into Spanish.
- Added English versions of all 10 relic/expedition explanatory entries and made the explanatory panel use English outside Spanish locale.
- Kept the 3 unmatched empty quest placeholders untouched.
- No item, DLC item, Palico equipment, or Palico-scope rows were modified.

## 1.5.6 — Acceso directo a actualizaciones y gestión del arma del set

- **Actualizaciones**: se trasladan de Opciones a una pantalla independiente, accesible con el icono de actualización (reloj con flecha) junto a la lupa en la barra superior.
- **Aviso de actualización**: aparece un punto en el icono cuando se detecta una Release nueva. El punto se marca como visto al abrir la pantalla de Actualizaciones y la versión vista se guarda para no repetir el aviso.
- **Constructor de sets · reliquias personalizadas**: cada arma personalizada tiene ahora una papelera en su propia fila dentro del selector `Elegir arma`. La eliminación borra esa reliquia de `user.db`; si estaba equipada en sets, también se retira de ellos y se limpian las joyas de sus ranuras. El botón de cerrar junto al arma equipada solo la quita del set, sin borrarla de Reliquias.
- **Calculadora de daño**: el selector de armas muestra ataque, afinidad y elemento/estado con su valor, incluidos segundo elemento y elemento de Despertar cuando existen.
- **Opciones**: se elimina de esta pantalla el bloque de Actualizaciones; las opciones de comprobación automática permanecen dentro de la nueva pantalla.
- **Datos**: no se cambia el esquema de la base principal ni de `user.db`.

## 1.5.5 (ajustes) — Fatalis completo, raw volátil y reliquias personalizadas

- **Fatalis (negro)**: el Fatalis normal tenía todos los estados a cero. Se copiaron de la base de MH4G (veneno 400/50/600/40/200, sueño 400/100/900/40, parálisis 400/100/1000/10, explosión 130/45/1030/200 y montura 60/50/460). KO y agotamiento quedan en guiones porque en la fuente son −1 (no le afectan). Salto queda en guiones: los Fatalis no se pueden saltar. Versión interna de la base 22 → 23.
- **Constructor de sets · raw volátil**: junto al ataque del arma sale el raw ("Ataque 345 · Raw 160 (150 +10)"), y una fila nueva con Raw, Raw efect. y Afinidad. Cambia con las habilidades fijas del set: Ataque (+10/+15/+20/+25), Ojo crítico (afinidad) y Filo de cuchilla (color de filo). Las que dependen del combate (Adrenalina, Espíritu, Fortalecer…) no se suman.
- **Armas personalizadas**: botones con el icono de cada tipo (14 tipos), ataque, afinidad, elemento (y segundo elemento en espadas dobles), filo por colores, ranuras y vista previa de Raw. Se crean desde el selector de arma del set o desde Reliquias > Propias; se equipan con id negativo.
- **Armaduras personalizadas**: pieza (cabeza…piernas), defensa inicial y máxima, 5 resistencias, ranuras y hasta 3 habilidades con puntos. Sus habilidades cuentan en el set.
- **Reliquias**: nueva pestaña "Propias" para gestionar (crear, editar, borrar) las armas y armaduras personalizadas.
- **Datos de usuario**: `user.db` pasa a la versión 5 (tablas nuevas `custom_weapon` y `custom_armor`; no se toca nada existente).

## 1.5.5 — Reliquias, expediciones, intercambio, raw y calculadora

- **Base de datos**: la SQLite de reliquias se fusionó en la base principal (tablas `relic_*`, `expedition_*`, `ve_*`; `relic_meta` guarda la `meta` original). Los 53 monstruos, 112 objetos, 9 zonas y 63 de las 64 misiones de desbloqueo se enlazan con las tablas de la app (`app_monster_id`, `app_item_id`, `location_id`, `quest_id`), así que salen con su nombre en español y se pueden abrir. Versión interna de la base 21 → 22 para forzar la extracción. Las tablas originales no se tocaron.
- **Reliquias** (sección nueva del menú): pestañas Armas (14 tipos, 87 reliquias con los monstruos que las dan) y Armadura (3 series × 7 grupos × variantes A-F).
- **Intercambio** (sección nueva): trueques del Abuelo Verdurita por zona, con buscador y enlace a cada objeto.
- **Misiones > Expedición**: nueva sede junto a Aldea, Gremio y Evento, con los desbloqueos de monstruos por rango y las misiones de gremio de rango G.
- **Raw**: texto pequeño "Raw N" bajo cada arma en las listas y filas de Raw y Raw efect. en sus estadísticas (ataque ÷ multiplicador de clase; el efectivo suma afinidad y filo base).
- **Calculadora**: modalidades Automático (eliges arma) y Manual (escribes ataque, afinidad y elementos); resumen con Raw puro y Raw efectivo. Comparar: eliges cuántas armas (2 a 10) y cada una a mano; se quitó "Añadir la actual".
- Pendiente: las 435 imágenes de armas reliquia no venían en los archivos enviados; la tabla `relic_weapon_images` ya está en la base.

## 1.5.4 — Correcciones de base de datos y actualizador

- Copiados desde la base original MH4G los datos de tolerancia a veneno, sueño, parálisis, KO, agotamiento, explosión y montura para Fatalis Carmesí y Fatalis Blanco. El estado Salto queda sin valores porque no tiene fila equivalente en la tabla de MH4G.
- Incrementada la versión interna de la base de datos integrada para forzar la extracción de los datos corregidos en instalaciones existentes.
- Reconstruida la sección de Actualizaciones dentro de Opciones: consulta GitHub Releases, muestra notas, descarga con progreso y verificación SHA-256 y ofrece un botón explícito para instalar.
- Eliminada la sección modal anterior y el manifiesto antiguo `update/latest.json`; no se crean notificaciones ni servicios permanentes.
- El workflow publica la Release automáticamente (ya no queda como borrador) y se puede lanzar desde Actions escribiendo solo la versión. Corregido el error de compilación de `UpdateUi.kt` y eliminado código sin uso del actualizador.

# Cambios recientes

- **Actualizador simplificado**: consulta exclusivamente `https://api.github.com/repos/Jesuito241/MH4uDatabase/releases/latest`. Compara `tag_name` con `versionName` (admite prefijos `v`/`V`); si coinciden, muestra que la app está actualizada. Elimina la dependencia de `latest.json` y del espejo CDN.

# Ajustes adicionales de interfaz — revisión 7 dic 2026

- **Indicador de pestañas**: la línea inferior interpola su posición y anchura usando el desplazamiento actual del `HorizontalPager`; acompaña el gesto horizontal en lugar de esperar a que termine (`settledPage`).
- **Constructor de sets**: los círculos de ranuras ocupadas pasan a la misma fila del arma, cada pieza de armadura y el amuleto. La flecha de esa fila abre/cierra el listado de joyas; se conservan las acciones para añadir y quitar.
- **Persistencia**: no se cambia el esquema de `user.db` ni la base de datos del juego.
- **Validación**: cambios revisados estáticamente; falta compilar con Gradle y probar los gestos y el constructor en Android.

# Cambios adicionales — 1.5.3

- Corrección de las tablas de daño de Fatalis Carmesí y Fatalis Blanco: 32 registros completos, incluidos estados enfurecidos.
- No se modificó Fatalis normal ni el resto de la base de datos.

# Cambios

## Corrección de mantenimiento (actualizador y gestos)
- **Gestos anidados**: Foundation pasa a 1.13.1 estable, que incorpora la corrección de Draggable introducida para el conflicto Pager/Lazy; se activa explícitamente la bandera `isDraggableInitialPassConsumptionFixEnabled`. `Page()` confirma el cambio de pestaña con `settledPage`, no con el objetivo transitorio durante un gesto.
- **Actualizador más resistente**: consulta primero un manifiesto JSON estático en `raw.githubusercontent.com`, después un espejo jsDelivr y deja la API REST de Releases como respaldo. Así deja de depender exclusivamente de la cuota anónima de `api.github.com`.
- **Diagnóstico de red**: diferencia ausencia de red, DNS, timeout, TLS, conexión rechazada, limitación de GitHub, errores de servidor y errores de formato.
- **Integridad**: valida tamaño y SHA-256 del APK antes de pasarlo al instalador cuando el digest está disponible.
- **Permisos**: `INTERNET` ya existía; se añade `ACCESS_NETWORK_STATE` para distinguir una desconexión real.

## 1.5.3
- **Constructor de sets — arma**: ahora se puede seleccionar un arma dentro del set. Sus ranuras y habilidades se cuentan junto con la armadura, el amuleto y las joyas. Al cambiar o quitar el arma se eliminan únicamente las joyas que pertenecían a sus ranuras.
- **Joyas compactas**: las joyas de cada pieza, del amuleto y del arma quedan dentro de una sección plegable. En la vista cerrada se muestran pequeños círculos: cada círculo representa una ranura y se rellena según el tamaño total de las joyas colocadas (por ejemplo, una joya de 2 ranuras rellena dos círculos).
- **Datos del usuario**: `user.db` pasa de la versión 3 a la 4 añadiendo una columna `weapon` a `asb_set`; los sets existentes, listas de deseos, piezas, amuletos y joyas se conservan.
- **Rendimiento**: el selector de armas reutiliza las listas por tipo mediante la caché existente; el cálculo de habilidades del set consulta los IDs equipados sin duplicados. Se revisaron las rutas principales del constructor para evitar trabajo innecesario en cada fila.

## 1.5.2

- **Navegación por pestañas**: corregida la coordinación del gesto horizontal con el desplazamiento vertical en todas las pantallas con pestañas horizontales que usan `Page()`. La navegación usa un único flujo de animación y deja que `HorizontalPager` complete su propio ajuste, sin lanzar una segunda animación de corrección 120 ms después del gesto.
- **Actualizaciones**: los errores de conexión ya no se registran como consultas correctas. Una consulta correcta se vuelve a realizar automáticamente como máximo cada 12 horas; si falla, se permite un nuevo intento automático después de 15 minutos.
- **Estado de versión**: al consultar correctamente y no encontrar una Release más nueva, Opciones muestra “Ya estás en la última versión (x.y.z)”. Los errores de comprobaciones automáticas quedan visibles en Opciones sin mostrar un diálogo al iniciar.

## 1.5.1
- **Actualizador integrado** (Opciones > Actualizaciones): consulta las Releases publicadas de GitHub, compara con la versión instalada
  (`versionName` / `versionCode` del sistema), muestra el registro de cambios de todas las Releases entre la tuya y la nueva, descarga el APK y abre el
  instalador de Android. Ignora borradores, prereleases y tags sin Release; no ofrece nada si la Release no trae un APK compatible. Antes de instalar
  comprueba que el APK tiene el mismo `applicationId`, una firma compatible y un `versionCode` superior. Funciona igual para 1.5.3, 1.6.0 y las siguientes:
  ninguna versión va fija en el código. Puede consultar al abrir la app (máximo cada 12 h; se desactiva en Opciones).
- **Constructor de sets: amuleto personalizado** debajo de las piezas: tú eliges las ranuras (0-3) y hasta dos habilidades con sus puntos
  (positivos o negativos), porque el juego no trae tabla de amuletos. Cuenta para las habilidades del set.
- **Constructor de sets: joyas** en las ranuras libres de cada pieza y del amuleto (una joya de 2 ranuras ocupa 2). Las habilidades de las joyas se
  suman al total y se muestran las ranuras libres. Al cambiar una pieza se quitan sus joyas.
- **Monstruos**: arreglado el bloqueo al deslizar de la tabla de daño a los drops (la pestaña quedaba a medias y no dejaba bajar).
  También se corrigió una carrera entre el gesto y la animación de pestañas que podía pasar en cualquier pantalla con pestañas.
- Los sets, listas de deseos y demás datos del usuario se conservan (la base de usuario pasa a la versión 3 solo añadiendo tablas).
- Permisos nuevos: internet y "instalar apps" (solo para el actualizador). Los datos del juego siguen siendo sin conexión.

## 1.5 (estable)
- **Calculadora de daño** (barra lateral): calculadora con todas las habilidades y objetos de The Calculating Palico, daño por movimiento,
  elección de arma de la base de datos, y pestaña Comparar con ranking por daño real.
- **Apariencia** (Opciones): modo oscuro/claro y color del texto con paleta.
- **Acerca de**: versión, descripción, agradecimientos y créditos con icono de ticket.
- **Armas**: elementos y estados con icono y su valor, icono del arma, martillito en las armas que se fabrican directamente.
- **Camaradas**: la armadura se agrupa en sets (casco + armadura) por rareza, como en Armaduras.
- **Sets de Armaduras**: pestañas Espadachín/Artillero a todo el ancho, como en Monstruos.
- **Misiones de evento**: se ocultan las vacías y se añaden 38 faltantes de la wiki (35 de rango G y 3 episódicas).
- La base de datos se vuelve a extraer al actualizar (versión 18); tus listas y sets no se tocan.

## Pendiente para 1.6
- Hitzones en la calculadora y enlace al GitHub del proyecto en Acerca de.
