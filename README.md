# Vacones Android

Aplicación Android de Vacones, escrita en Kotlin y Jetpack Compose.

## Compilar

Abre este proyecto en Android Studio y deja que instale el SDK 36.1, o ejecuta:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

El backend predeterminado es `https://backend-production-1e9754f9.up.railway.app`.
Puedes cambiarlo sin editar código:

```bash
./gradlew :app:assembleDebug -PVACONES_API_BASE_URL="http://10.0.2.2:3000"
```

La URL local del emulador (`10.0.2.2`) apunta al backend de tu computadora.
`local.properties`, credenciales, compilaciones y claves de firma no se publican.

## Invitaciones de rancho

El usuario que todavía no tiene rancho puede abrir **Unirme a un rancho → Ver mis invitaciones**.
Quien ya tiene acceso encuentra **Ajustes → Invitaciones** para aceptar o rechazar solicitudes.
Propietarios y encargados también pueden invitar a una cuenta registrada desde esa pantalla o desde **Mi rancho**.
La app no envía correos ni solicita códigos; requiere el backend con la migración `004_ranch_invitations.sql`.

## Ramas

`main` contiene la versión estable. Los módulos se integran mediante PR
`feat/* → develop` y, al completar la versión, `develop → main`.
