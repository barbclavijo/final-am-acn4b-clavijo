# ClubApp — Final (Aplicaciones Móviles)

Aplicación Android para socios de un club social y deportivo. Permite crear una cuenta, iniciar sesión, ver el carnet y la membresía, reservar actividades, anotarse a eventos y editar los datos personales. Los datos de cada socio y sus inscripciones se guardan en Firebase.

## Pantallas
| Pantalla        | Qué hace                                                                                                                                           |
|-----------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| **Login**       | Inicio de sesión con email y contraseña (Firebase Authentication), recordar sesión y recuperar la contraseña por mail. Desde acá se abre Registro. |
| **Registro**    | Alta de un socio nuevo: crea el usuario en Authentication y su ficha en Firestore, con N° de socio y membresía.                                    |
| **Inicio**      | Carnet del socio, sus actividades, "Mis Inscripciones Confirmadas" y próximos eventos.                                                             |
| **Actividades** | Buscador y filtros por categoría. Permite reservar una actividad.                                                                                  |
| **Eventos**     | Torneos y eventos sociales descargados desde internet. Permite anotarse.                                                                           |
| **Perfil**      | Membresía, datos personales, cambio de foto de perfil y cierre de sesión.                                                                          |
| **Editar datos**| Permite modificar nombre, DNI y teléfono, y actualiza la ficha en Firestore.                                                                       |

La navegación entre pantallas se hace con una barra inferior fija. El ícono
del encabezado de Inicio también abre el Perfil.

## Funcionalidades
- **Firebase Authentication**: registro, login, recordar sesión, recuperar contraseña y cierre de sesión.
- **Cloud Firestore**: la ficha del socio y sus inscripciones se guardan por usuario (ver estructura más abajo). Se leen, se crean, se actualizan y se borran desde la app.
- **Estado compartido entre pantallas**: lo que el socio reserva en Actividades
  o Eventos aparece en "Mis Inscripciones Confirmadas" de Inicio, donde puede
  cancelarse. Los botones se actualizan en todas las pantallas.
- **Eventos desde URL**: se leen de un archivo JSON publicado en este
  repositorio (`data/events.json`) con OkHttp y Gson. Si no hay conexión, se
  muestran los últimos eventos guardados en la app.
- **Imágenes desde URL**: con Glide, y foto de perfil elegida desde la galería (una por usuario).
- **Foto de perfil**: se elige desde la galería del celular, se guarda en la app
  y se muestra en Perfil y en el carnet de Inicio.
- **Datos entre pantallas**: Login y Registro pasan el uid y el email a Inicio como extras del Intent. Perfil envía los datos actuales a Editar datos y, cuando se guardan, esta pantalla devuelve el resultado (RESULT_OK) y Perfil se actualiza.
- **Buscadores y filtros** en Actividades y Eventos.

## Tecnologías
- Java + XML (ConstraintLayout, LinearLayout, ScrollView, Button, TextView)
- Firebase Authentication y Cloud Firestore
- OkHttp + Gson
- Glide

## Cómo probarla
Cuenta de prueba: `mariano@clubdeportivo.com` / `club2026`

## Documentación
- Figma: https://www.figma.com/design/SnhrF6bN1Gf0BeMzxbJTzS/ClubApp?node-id=0-1&p=f&t=q43mXr4zFYS8abFS-0
- [Informe Final](docs/ClubApp_Final.pdf)

## Alumna
Barbara Linda Clavijo
