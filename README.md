# Magic LockScreen - Truco de Magia

Aplicación Android que simula una pantalla de bloqueo para trucos de magia con manipulación del tiempo.

## Descripción

Esta app permite simular una pantalla de bloqueo de Android con la capacidad de modificar la hora mostrada de forma secreta, perfecta para trucos de magia donde necesitas "predecir" o "controlar" el tiempo.

## Características

- **Pantalla de bloqueo realista**: Diseño que imita la pantalla de bloqueo de Android 12+
- **Fullscreen completo**: Sin barras de navegación ni de estado
- **Teclado numérico oculto**: Fondo negro con números para configurar el truco
- **Minutos preconfigurados**: Establece una base de minutos a sumar/restar
- **Retardo configurable**: Segundos antes de mostrar el reloj
- **Fondo personalizable**: Usa cualquier imagen como wallpaper

## Cómo funciona el truco

1. **Configuración previa** (Panel oculto - mantén pulsado 5s en el centro):
   - Establece los minutos preconfigurados (ej: 5)
   - Establece el retardo en segundos (ej: 3)
   - Selecciona el fondo de pantalla

2. **Durante el truco**:
   - Abre la app → aparece teclado numérico negro
   - Pulsa `+` o `-` para definir la operación
   - Pulsa un número (0-9)
   - El tiempo mostrado será: `hora_real +/- (preconfigurados + número_pulsado)`

3. **Ejemplo**:
   - Preconfigurados: 5 minutos
   - Hora real: 20:00
   - Pulsas: `+` y luego `2`
   - Total a restar: 5 + 2 = 7 minutos
   - Hora mostrada: 19:53

## Compilación

### Opción 1: GitHub Actions (Recomendado)
1. Haz push del código a GitHub
2. Ve a Actions → Build Android APK
3. Descarga el APK desde los artifacts

### Opción 2: Android Studio
1. Abre el proyecto en Android Studio
2. Build → Build Bundle(s) / APK(s) → Build APK(s)

### Opción 3: Línea de comandos
```bash
# Requiere Android SDK instalado
./build_apk.sh
```

## Estructura del proyecto

```
├── app/
│   ├── src/main/
│   │   ├── java/com/magic/lockscreen/
│   │   │   ├── MainActivity.kt       # Teclado numérico
│   │   │   ├── LockScreenActivity.kt # Pantalla de bloqueo
│   │   │   └── SettingsActivity.kt   # Configuración oculta
│   │   ├── res/
│   │   │   ├── layout/               # Diseños XML
│   │   │   ├── values/               # Colores, strings, temas
│   │   │   └── drawable/             # Recursos gráficos
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── .github/workflows/build-apk.yml   # CI/CD
└── build_apk.sh                       # Script de compilación
```

## Requisitos

- Android 7.0+ (API 24)
- Permisos: Lectura de almacenamiento (para fondos personalizados)

## Notas

- La app está diseñada para ser fullscreen sin escapatoria visible
- Para acceder a configuración: mantén pulsado el 5 durante 5 segundos
- Para volver al teclado desde la pantalla de bloqueo: usa el botón atrás del sistema
