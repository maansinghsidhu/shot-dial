# Política de Privacidad de ShotDial

**Fecha de vigencia:** Diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, UK  
**Correo de contacto / facturación:** maanindersinghsidhu@gmail.com  
**Teléfono:** +447821354276

## 1. Funcionamiento Offline y Almacenamiento Local
ShotDial está diseñado con un enfoque offline-first. Tu bóveda de granos de café, registros de extracción, cálculos de refractómetro TDS/EY, calibraciones de muelas y preferencias se almacenan localmente en tu dispositivo mediante Android Room y DataStore. Las funciones principales no requieren cuenta ni conexión a internet.

## 2. Sincronización Cloud Opcional y Autenticación de Google
Si decides explícitamente iniciar sesión con Google en las Preferencias del Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial se autentica mediante Google Credential Manager y la plataforma de identidad de Firebase aislada por inquilino (`shot-dial-8qdbo`). Solo tus perfiles de granos, calibraciones y registros de extracción se sincronizan en tu documento de usuario privado en Cloud Firestore (`shot-dial`). Puedes cerrar sesión en cualquier momento y seguir usando ShotDial 100% de forma local.

## 3. Escáner IA de Etiquetas de Café
Cuando tocas **Escanear Foto de Bolsa** bajo el desbloqueo Pro, la imagen seleccionada se transmite de forma segura a Firebase AI Logic (Gemini 2.5 Flash) únicamente para extraer el tostador, origen, proceso, fecha de tueste, altitud y notas de cata. No se produce acceso continuo a la cámara ni recopilación en segundo plano.

## 4. Pagos y Google Play Billing
Las suscripciones y desbloqueos Pro de por vida se procesan exclusivamente a través de Google Play Billing. Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.

## 5. Exportaciones y Control del Usuario
Puedes exportar tus registros de granos y shots en cualquier momento como CSV, respaldo JSON, tarjetas de receta en Markdown o hojas SOP en PDF, o eliminar granos y registros individuales dentro de la app.

## 6. Contacto
Para consultas de privacidad o solicitudes de eliminación de datos, contacta a **maanindersinghsidhu@gmail.com**.