# DocVault — Documentos confidenciales con protección biométrica

App Android para gestionar documentos sensibles (PDF e imágenes) con desbloqueo por huella o rostro, encriptación y registro de accesos.

---

## Sobre este proyecto

Soy desarrollador con foco en **Flutter** y experiencia en **Kotlin/Android**. Para este reto, desarrolle el aplicativo primero el flutter para Android e iOS, y luego migre a kotlin. En Flutter trabajo siempre arquitectura limpia, inyección de dependencias y diseño declarativo, además he propuesto arquitecturas adaptadas a necesidades corporativas escalables, como monorepo, packages, basada en features o capas, dependiendo del tamaño y expertis del equipo, tiempo de vida del proyecto, entre otros factores asociados al dominio del negocio; aquí quise aplicar las mismas ideas en Android: al ser una prueba use un estructura por capas, con capas bien separadas, casos de uso que orquestan la lógica y una UI moderna con Jetpack Compose, que en muchos aspectos se acerca al modelo de widgets y estado que usamos en Flutter.

---

## Challenge

### Pantalla inicial

- **Lista de documentos** en grid de 2 columnas con cards (ícono según tipo, nombre, fecha).
- **Filtro por tipo**: chips para Todos, PDF e Imagen.
- **Agregar documento**: FAB que abre un bottom sheet con tres opciones — **Desde galería**, **Tomar foto** y **Archivo PDF**.
- **Almacenamiento seguro**: los archivos se guardan en el directorio interno de la app (`filesDir`), no en almacenamiento externo. El contenido se encripta con **AES-256** antes de escribirse; la lista de metadatos vive en **EncryptedSharedPreferences** (también AES-256)

### Pantalla de detalle

- **Autenticación biométrica**: para ver el contenido se pide huella; sin biometría no se muestra el documento.
- **Anti screenshots**: con el contenido visible se activa `FLAG_SECURE` en la ventana para evitar capturas y no incluir la app en recientes con contenido sensible.
- **Visualización**: imágenes con **pinch-to-zoom** (gestos de escala y arrastre); PDF mostrando la primera página renderizada.
- **Marca de agua**: texto semi-transparente en diagonal con la **ubicación (nombre de calle)** cuando está disponible (geocodificación al agregar el documento).
- **Últimos accesos**: botón de historial en el header que abre un bottom sheet con la lista de accesos (fecha y hora).
- **Eliminar documento**: botón en el header que muestra un diálogo de confirmación; al confirmar se pide de nuevo biometría y luego se borra el documento del almacenamiento seguro.

### Requisitos técnicos

- **Kotlin** en todo el proyecto.
- **Cifrado AES-256**: contenido de archivos con AES/GCM/NoPadding (clave de 256 bits en Android Keystore); metadatos en EncryptedSharedPreferences con AES256-GCM/SIV.

---

## Arquitectura y patrones

### Estructura por capas (inspirada en Clean Architecture)

- **`domain`**: entidades, repositorios (interfaces) y casos de uso. Sin dependencias de Android ni de frameworks de UI.
- **`data`**: implementación del repositorio, datasources y modelos
- **`presentation`**: pantallas en Compose, ViewModels y navegación.

La UI solo conoce ViewModels y estados; la lógica de negocio y el acceso a datos viven en use cases y repositorios. Me basé en Flutter cuando separamos la lógica con BLoC, repositorios y entidades.

### Patrones usados

- **Repository**: una única fuente de verdad para documentos; el repositorio orquesta encriptación, almacenamiento local y metadatos.
- **Use cases**: cada acción relevante (GetDocuments, GetDocumentById, AddDocument, GetDocumentContent, LogAccess, RemoveDocument, etc.) está en un caso de uso. Facilita pruebas y reutilización.
- **Result / sealed classes**: en lugar de lanzar excepciones o usar `null` para errores, se usa un tipo `Result<T>` (Success/Error) y estados sellados en la UI (Loading, Loaded, Error, ContentLoaded, etc.), similar a `Either` o resultados tipados en otros lenguajes.
- **Inyección de dependencias (Hilt)**: repositorios, datasources y ViewModels se inyectan; no hay `new` ni singletons manuales en la capa de presentación.
- **StateFlow + UI state**: los ViewModels exponen un único `StateFlow` con el estado de la pantalla; la UI reacciona con `collectAsState()`. Muy parecido a un stream de estado en Flutter (Bloc/Cubit o Riverpod).

### Navegación

- **Navigation Compose** con una sola `NavHost`: lista → detalle por `documentId`. El detalle recibe el ID por argumento y el ViewModel se scoped al back stack entry para no perder estado al rotar.

---

## Librerías y decisiones

| Área      | Elección                                                                                              | Motivo                                                                                                                      |
| --------- | ----------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| UI        | **Jetpack Compose** + Material 3                                                                      | UI declarativa y consistente con el ecosistema Android actual.                                                              |
| DI        | **Hilt**                                                                                              | DI estándar en Android; menos boilerplate que Dagger a mano.                                                                |
| Seguridad | **AndroidX Security Crypto** (EncryptedSharedPreferences, MasterKey) + **Android Keystore** (AES key) | Cumplir con AES-256 y buenas prácticas: claves en hardware cuando existe, preferencias y contenido de archivos encriptados. |
| Biometría | **AndroidX Biometric**                                                                                | API unificada para huella y Face ID.                                                                                        |
| Imágenes  | **Coil** (Compose)                                                                                    | Carga y caché de imágenes desde bytes; API sencilla.                                                                        |
| JSON      | **Gson**                                                                                              | Serialización de la lista de metadatos en preferencias; ya presente en el stack.                                            |
| Tests     | **JUnit 4** + **MockK** + **kotlinx-coroutines-test**                                                 | Tests unitarios de casos de uso con mocks y `runTest` para corrutinas.                                                      |

El **design system** (colores, espaciado, formas) se carga desde un JSON en `assets/design_system/docvault_theme.json`, de forma que se pueda ajustar el tema sin tocar código (extraje con IA un design system similar a Yape).

---

## Pruebas

- **Unitarias**: en `app/src/test/` hay tests para los casos de uso (GetDocuments, GetDocumentById, AddDocument, RemoveDocument). Se mockea el repositorio y se comprueba que los use cases devuelven el `Result` esperado.

## Resumen de requisitos del challenge

| Requisito                                    | Estado                                                                  |
| -------------------------------------------- | ----------------------------------------------------------------------- |
| Lista de documentos                          | ✅ Grid con cards (nombre, tipo, fecha)                                 |
| Filtro PDF / Imágenes                        | ✅ Chips en pantalla inicial                                            |
| Agregar desde galería y cámara               | ✅ + opción PDF en el mismo flujo                                       |
| Almacenamiento en zona segura + encriptación | ✅ `filesDir` + AES-256 para contenido y metadatos                      |
| Autenticación biométrica para ver documento  | ✅ Antes de cargar contenido                                            |
| Prevención de screenshots/capturas           | ✅ `FLAG_SECURE` con contenido visible                                  |
| Pinch-to-zoom en imágenes                    | ✅ Gestos de escala y pan en el visor                                   |
| Marca de agua con geolocalización (calle)    | ✅ Texto semi-transparente en diagonal                                  |
| Registro de últimos accesos (fecha y hora)   | ✅ Log al desbloquear + sheet “Últimos accesos”                         |
| Eliminación con biometría                    | ✅ Diálogo de confirmación + biometría antes de borrar                  |
| Kotlin                                       | ✅ 100% Kotlin                                                          |
| Cifrado AES-256                              | ✅ Contenido: AES/GCM 256; metadatos: EncryptedSharedPreferences AES256 |
| README con decisiones                        | ✅ Este documento                                                       |
