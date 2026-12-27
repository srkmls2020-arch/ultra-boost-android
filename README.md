# ULTRA BOOST — Android Extreme Optimizer

Proyecto Android real desarrollado en **Kotlin + Jetpack Compose + Material 3 + Coroutines + MVVM**.

## Arquitectura modular

- `core/hardware/HardwareDetector.kt`: Detección real de fabricante/OEM (Samsung, Xiaomi/Redmi/POCO, Huawei, Honor, Motorola, OPPO, Realme, Vivo, Pixel, OnePlus), Android/API, kernel, SoC, GPU, Hz de pantalla, RAM, almacenamiento y estado térmico.
- `core/root/RootManager.kt`: Detección de root y Magisk, lectura de gobernadores/parámetros de kernel, escritura segura y **reversible** con bloqueo explícito de rutas térmicas, voltaje y SELinux.
- `core/optimizer/OptimizationEngine.kt`: Flujo real `OPTIMIZE ALL` que analiza, comprueba root, ejecuta acciones permitidas, verifica resultados y genera un informe auditable.
- `core/gaming/GamingBoostManager.kt`: Detección de juegos instalados, perfiles `BALANCED` / `PERFORMANCE` / `EXTREME` y modo No Molestar (si el usuario otorga permiso).
- `core/network/NetworkBooster.kt`: Diagnóstico real de latencia TCP (ping), jitter, pérdida de paquetes, estimación de estabilidad/bufferbloat y DNS recomendados (sin prometer falsos milagros en ping de juegos).
- `core/managers/`: `RamManager.kt`, `BatteryManagerHelper.kt`, `StorageCleaner.kt`.
- `core/data/LogRepository.kt`: Registro persistente de operaciones con soporte de restauración.
- `ui/`: Tema oscuro futurista (`UltraBoostTheme`), 6 pantallas Compose (`Dashboard`, `Gaming`, `Network`, `Hardware`, `Managers`, `Settings`) y `MainViewModel`.

## Cómo compilar el APK

En **Android Studio** (Koala/Ladybug o superior) o por línea de comandos con el Android SDK y Gradle instalados:

```bash
cd ultra-boost
./gradlew assembleDebug
```

El APK debug se generará en `app/build/outputs/apk/debug/app-debug.apk`.

## Permisos y limitaciones reales de Android

- **Sin root (Modo Universal)**: Android restringe la lectura de `/sys/devices/system/cpu/*/cpufreq` en algunos kernels, la limpieza de cachés de terceros y la modificación directa de frecuencias/gobernadores. La app lo informa honestamente en el informe y en cada pantalla.
- **Con root (Magisk)**: Permite lectura/escritura controlada en parámetros seguros del kernel, siempre registrando el valor original para poder revertirlo.
- **Seguridad garantizada**: Nunca desactiva thermal throttling, protecciones térmicas ni SELinux.
