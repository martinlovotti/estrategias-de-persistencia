# TP 6 - El Eco del Abismo - Elasticsearch

## Intro

El portal palpitaba a nuestras espaldas, una herida en la realidad que RDJ había atravesado voluntariamente. No podíamos seguirlo, pero tampoco podíamos quedarnos en el Aula 60 mientras las paredes sangraban aquel alfabeto incomprensible.

Corrimos. No hacia la salida —sabíamos que la salida ya no existía— sino hacia abajo. Hacia las entrañas mismas de la universidad.

Descendimos por escaleras que no deberían estar allí, bajando más niveles de los que los planos arquitectónicos de la UNQ admiten. El aire se volvió metálico, cargado de estática y ozono. Allí, en un subsuelo olvidado, protegido por runas de silicio y cobre, encontramos "El Archivo Muerto".

No era una biblioteca. Era una sala de servidores. Monolitos negros zumbando con una frecuencia que hacía vibrar nuestros dientes. Pantallas de fósforo verde parpadeaban mostrando datos a velocidades inhumanas.

"Alguien sabía que esto pasaría..." —susurró uno de nosotros—. "Alguien instaló estos registros para documentar nuestra caída".

Comprendimos entonces que nuestras acciones (exorcismos e invocaciones) generaban ondas en el tejido de la realidad. Y estas máquinas estaban diseñadas para capturar esos ecos.

### La Resonancia de los Nombres

Entre los zumbidos de los servidores, encontramos notas manuscritas, frenéticas, pegadas a los monitores. Hablaban de la Ley de la Simpatía Onomástica.

*"Los nombres tienen poder. Las letras no son arbitrarias. La forma en que suena un nombre humano crea una vibración específica que atrae a ciertos entes."*

Descubrimos que no es coincidencia qué espíritu posee a qué médium. Hay una atracción léxica. Una búsqueda difusa en el caos. Si logramos indexar los nombres de los espíritus y compararlos fonética y morfológicamente con los de los médiums, podríamos predecir la próxima posesión.

Nuestros ojos se posaron en una terminal central. Un cursor parpadeaba esperando una consulta. No buscaba datos exactos. Buscaba significados, aproximaciones, intenciones.

Necesitábamos un motor capaz de buscar en el caos.

<p align="center">
  <img src="elastic.png" />
</p>

## 1. El Registro de los Ecos (Logging de Eventos)

Se descubrió que los servidores del subsuelo tienen sensores pasivos conectados a la estructura misma de la universidad. Esto significa que no necesitamos crear nuevos sensores manualmente. El propio sistema captura la ejecución de nuestras acciones y las geolocaliza.

### Se pide:
Implementar un mecanismo de persistencia en **Elasticsearch** que actúe como "caja negra". Cada vez que ocurra un evento crítico (`invocar` y `exorcizar`), el sistema debe indexar automáticamente un documento `EventoLog` que contenga:
- `tipoEvento`: Qué acción se realizó.
- `timestamp`: El momento exacto de la perturbación.
- `coordenada`: Geo-point (lat/lon) donde sucedió el evento.
- `ìdMedium`: Identificador del Medium.
- `nombreMedium`: Nombre del Medium que provocó el evento.

---

## 2. La Terminal de Búsqueda (Search Services)

Hemos logrado reactivar una consola de mando. Necesitamos exponer estos datos a través de una interfaz controlada para que nuestros analistas puedan consultar las bases de datos de `Espíritus` y `Ubicaciones` sin perder la cordura.

### Se pide:
Implementar la clase `BusquedaService` que centralice la comunicación con el cluster de Elastic, exponiendo los siguientes métodos para la recuperación de información:

#### Búsquedas de Espíritu (`EspirituES`)

* `List<EspirituES> buscarEspirituSimpatia(String nombreMedium)`
  * **Lógica:** Implementar la "Simpatía Onomástica". Debe buscar espíritus de tipo **DEMONIACO** cuyo nombre tenga una similitud fonética/escrita (Fuzzy Search) con el nombre del médium dado.

* `List<EspirituES> buscarEspirituFuzzy(String texto)`
  * **Lógica:** Búsqueda difusa sobre la descripción del espíritu, tolerando errores tipográficos humanos (ideal para cuando el terror nos hace escribir mal).

* `List<EspirituES> buscarEspirituExacto(String texto)`
  * **Lógica:** Búsqueda binaria precisa (Term Query). El texto debe coincidir exactamente con el token almacenado.

* `List<EspirituES> buscarEspirituFrase(String frase)`
  * **Lógica:** Búsqueda de frase (Match Phrase). Debe encontrar la secuencia exacta de palabras en el orden dado.

* `List<EspirituES> buscarEspirituSemantico(String concepto)`
  * **Lógica:** "Interpretación de la Voluntad". Utilizar el modelo de IA **ELSER** para vectorizar la consulta y encontrar coincidencias por *significado* y no por palabras clave (ej: buscar "agua" y encontrar "río").

* `List<EspirituES> buscarEspirituHibrido(String busqueda)`
  * **Lógica:** Combinación de estrategias. Debe ejecutar una búsqueda léxica y una semántica en paralelo, unificando los resultados mediante un ranking de relevancia.

* `List<EspirituES> buscarEspirituHibridoPorTipo(String tipo, String descripcion)`
  * **Lógica:** Filtro Espectral. Debe filtrar rígidamente por `tipo` (ej: ANGELICAL) y dentro de ese subconjunto aplicar la búsqueda híbrida sobre la descripción.

* `List<EspirituES> buscarEspiritusSimilares(String id)`
  * **Lógica:** Rastreo de Resonancia (More Like This). Dado un ID, debe devolver otros espíritus que compartan la misma "firma energética" (palabras clave relevantes) en su descripción.

#### Búsquedas de Ubicación (`UbicacionES`)

* `List<UbicacionES> buscarUbicacionFuzzy(String texto)`
  * **Lógica:** Búsqueda difusa. Permite encontrar lugares como "Sementerio" o "Bibloteca" tolerando errores de tipeo en el reporte.

* `List<UbicacionES> buscarUbicacionExacta(String texto)`
  * **Lógica:** Búsqueda exacta. Fundamental para encontrar códigos de aula específicos (ej: "AULA_60") o etiquetas rígidas.

* `List<UbicacionES> buscarUbicacionFrase(String frase)`
  * **Lógica:** Búsqueda de frase. Encuentra coincidencias exactas de sentencias completas en las descripciones de los lugares.

* `List<UbicacionES> buscarUbicacionSemantico(String concepto)`
  * **Lógica:** "Geografía del Terror". Utiliza IA (ELSER) para encontrar lugares por su "vibe" o descripción conceptual. Ej: buscar "lugar donde se siente mucha paz" y encontrar la "Capilla", aunque no diga la palabra "paz".

* `List<UbicacionES> buscarUbicacionHibrido(String busqueda)`
  * **Lógica:** Estrategia combinada. Suma la relevancia de la coincidencia textual con la relevancia conceptual para un ranking más preciso.

* `List<UbicacionES> buscarUbicacionHibridoPorTipo(String tipo, String descripcion)`
  * **Lógica:** Permite filtrar por tipo de lugar (ej: CEMENTERIO) y buscar características específicas en su descripción mediante IA.

* `List<UbicacionES> buscarUbicacionesSimilares(String id)`
  * **Lógica:** Rastreo de Resonancia. Dado un lugar maldito, encuentra otros lugares en el campus que tengan una descripción con la misma "carga negativa" o palabras clave similares.

---

## 3. Cartografía del Fin (Visualización)

Las pantallas del subsuelo proyectan manchas rojas sobre el mapa de la UNQ. No es calor térmico. Es calor espectral.

### Se pide:
Configurar un **Dashboard en Kibana** conectado al clúster de Elasticsearch que permita visualizar:
1.  **Mapa de Calor:** Visualización geoespacial de la densidad de eventos (Invocaciones/Exorcismos) sobre el campus.
2.  **Métricas de Actividad:** Gráficos que muestren el ranking de médiums más activos y la distribución de tipos de eventos.

---

## 4. La Activación (Data Ingestion)

Tenemos dos fuentes de verdad. El pasado muerto y el presente vivo.

### El Archivo Muerto (`DataSeeder`)
Para calibrar los sensores, hemos recuperado un disco rígido con la etiqueta **"CICLO_ANTERIOR_DATA_RECOVERY"**. Contiene registros de los alrededores de la UNQ antes del incidente.

**Se pide:**
Implementar una clase `DataSeeder` (`CommandLineRunner`) que se encargue de:
1.  **Limpiar** los índices al iniciar la aplicación para evitar inconsistencias.
2.  **Generar Ecos:** Simular logs de eventos pasados geolocalizados en los alrededores de la UNQ para alimentar los mapas de calor iniciales.
3.  **Persistir el Catálogo:** Inyectar una lista inicial de Espíritus y Ubicaciones con descripciones ricas en texto (necesarias para que ELSER funcione).

### El Pulso Espectral (`SpectralListenerJob`)
Al conectar los servidores a la red eléctrica de la UNQ, notamos que los sensores pasivos no estaban rotos; estaban durmiendo. Ahora que el sistema está en línea, han comenzado a transmitir.

**Se pide:**
Implementar un proceso programado (`@Scheduled`) que simule la ingesta de datos en tiempo real.
* Debe generar eventos de `INVOCACION` y `EXORCISMO` periódicamente.
* Las coordenadas deben estar estrictamente geolocalizadas dentro del campus de la UNQ, alimentando el Mapa de Calor en vivo.

---

## Consideraciones Finales

RDJ saltó al portal para darnos tiempo. No lo desperdicien optimizando consultas SQL. El futuro es vectorial.

Si miran fijamente al Dashboard y ven que los puntos en el mapa comienzan a formar una figura conocida... **apaguen el servidor inmediatamente**.

NO BUSQUEN LO QUE NO QUIEREN ENCONTRAR.

¿Indexar? ¿O ser indexado?