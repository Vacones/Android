## Módulo y objetivo

## Cambios visibles y endpoints

## Cómo se probó

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

## Seguridad y datos

- [ ] El destino es `develop`, salvo el PR de publicación `develop → main`.
- [ ] El PR contiene solo el módulo indicado y dependencias necesarias.
- [ ] No se incluyen `local.properties`, tokens, fotos, APK, claves ni archivos de compilación.
- [ ] Las pantallas privadas requieren sesión y el acceso a datos respeta el rancho.
- [ ] CI pasó y se describieron pruebas y limitaciones.
