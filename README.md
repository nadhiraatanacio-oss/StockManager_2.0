# StockManager

**Equipo:** Alejandra Atanacio / Yakeli Jiménez
**Curso:** Programación en Móviles — Tecsup
**Temática:** Inventario de productos para un pequeño negocio

Aplicación Android nativa (Kotlin + Jetpack Compose) para registrar productos,
controlar stock y recibir alertas cuando el inventario llega a su nivel mínimo.

## Stack técnico

- **UI:** Jetpack Compose + Material3, navegación con Navigation Compose
- **Arquitectura:** MVVM (Vista → ViewModel → Repository)
- **Persistencia local:** Room (caché offline)
- **Nube:** Firebase Authentication + Cloud Firestore (datos separados por usuario)
- **API pública:** Retrofit consumiendo ExchangeRate API (conversión S/ → USD)
- **Notificaciones:** notificación local de stock crítico (canal + permiso
  `POST_NOTIFICATIONS`) y push con Firebase Cloud Messaging

## Cómo aplicamos MVVM

Cada pantalla principal (lista, detalle, formulario, estadísticas, autenticación)
tiene su propio `ViewModel` que expone un `UiState` mediante `StateFlow`. Los
Composables solo observan ese estado con `collectAsState()` y delegan toda
acción (guardar, eliminar, iniciar sesión) al ViewModel. El `ProductRepository`
es la única fuente de datos: decide si leer/escribir en Room (caché local) o en
Firestore (nube), por lo que ni la Vista ni el ViewModel acceden directamente a
ninguna base de datos.

## Parte 2 — Firebase y notificaciones

- **Firebase Authentication:** registro e inicio de sesión con correo y
  contraseña (`AuthScreen` + `AuthViewModel` + `AuthRepository`). La sesión
  persiste entre aperturas de la app y se puede cerrar desde la lista de
  productos.
- **Cloud Firestore:** cada producto se guarda en
  `usuarios/{uid}/productos/{id}`, así cada usuario ve únicamente su propio
  inventario. Room sigue funcionando como caché local para que la app
  funcione sin internet.
- **Notificación local:** al guardar un producto cuyo stock queda por debajo
  del mínimo, se dispara una notificación a través del canal
  `stock_alerts` que abre la pantalla de Estadísticas al tocarla.
- **Notificación push (FCM):** `StockManagerMessagingService` recibe
  notificaciones enviadas desde la consola de Firebase, tanto en primer
  como en segundo plano.

## Configurar Firebase (obligatorio antes de compilar)

Este repositorio incluye un `app/google-services.json` de **relleno** que NO
funciona. Para compilar deben:

1. Crear un proyecto en [Firebase Console](https://console.firebase.google.com).
2. Agregar una app Android con `applicationId = com.tecsup.stockmanager`.
3. Habilitar **Authentication** (proveedor correo/contraseña), **Cloud
   Firestore** y **Cloud Messaging**.
4. Descargar el `google-services.json` real y reemplazar el de
   `app/google-services.json`.
5. Sincronizar el proyecto en Android Studio.

## Capturas de pantalla

_(agregar aquí las capturas de: login/registro, lista, detalle, formulario,
estadísticas y notificación)_
