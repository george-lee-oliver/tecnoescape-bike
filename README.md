# TecnoescapeBike

App Android de una tienda de equipamiento y accesorios para moto, con catálogo, carrito, pedidos y devoluciones.

Proyecto académico de Programación Multimedia y Dispositivos Móviles (2º DAM), hecho en pareja con un compañero de clase. Los pagos son simulados.

<!-- CAPTURAS: crea una carpeta "capturas", mete las imágenes y borra esta línea y la última de este bloque.
| Inicio | Catálogo | Carrito |
|---|---|---|
| ![Inicio](capturas/inicio.png) | ![Catálogo](capturas/catalogo.png) | ![Carrito](capturas/carrito.png) |
-->

## Funcionalidades

- **Acceso** con correo y contraseña, Google o Facebook (Firebase Authentication).
- **Catálogo** por categorías, con los últimos datos guardados en el móvil para poder verlo sin conexión.
- **Carrito y favoritos**, que se conservan al cerrar la app.
- **Pedidos** con seguimiento del estado: Preparando, Enviado y Entregado.
- **Devoluciones**: solo de pedidos propios, ya entregados y sin una devolución anterior.
- **Gestión de productos**: crear, consultar, editar y eliminar.
- **Notificaciones** al comprar y al cambiar el estado de un pedido, y avisos de ofertas con Firebase Cloud Messaging.
- **Sensores**: el modo oscuro se activa con poca luz y el carrito se vacía al agitar el móvil.
- **Contacto** con mapa de Google Maps y accesos para llamar o escribir.

## Tecnologías

Kotlin · Android SDK (mínimo Android 7.0) · Data Binding · MySQL con JDBC · Firebase Authentication y Cloud Messaging · Google Maps · Facebook Login · SharedPreferences

## Mi parte

- Acceso con Google y Facebook.
- Pantallas de pedidos, devoluciones, favoritos y contacto con el mapa.
- Gestión de productos y base de datos.
- Notificaciones y sensores.

Mi compañero creó el proyecto inicial y se encargó de los banners y del diseño de las pantallas de inicio y acceso.

## Cómo ejecutarla

Necesitas Android Studio, MySQL 8 y un proyecto propio de Firebase.

1. Clona el repositorio y ábrelo en Android Studio.
2. Ejecuta `TecnoescapeBike.sql` en MySQL. Crea la base de datos, los productos de ejemplo y un usuario solo para pruebas en local.
3. En Firebase, registra una app Android con el paquete `com.example.tecnoescapebike`, activa los métodos de acceso y guarda `google-services.json` en la carpeta `app/`.
4. Copia en `local.properties` las claves que aparecen en `local.properties.example`.
5. Para el acceso con Facebook, cambia también `facebook_app_id` y `fb_login_protocol_scheme` en `strings.xml` por los de tu app.
6. Ejecuta la app en un **emulador**. La conexión usa `10.0.2.2`, la dirección con la que el emulador llega al ordenador, así que en un móvil físico hay que cambiarla en `ConexionMySQL.kt`.

## Limitaciones y mejoras pendientes

- La app se conecta directamente a MySQL, algo válido solo para una práctica en local. En una app real pondría una API REST entre la app y la base de datos.
- Cualquier usuario puede entrar en la gestión de productos. Faltan los roles de cliente y administrador.
- Al comprar no se descuenta el stock.
- La consulta de productos está repetida en varias pantallas. La pasaría a una sola clase.
