# Fast Player

<p align="center">
	<a href="https://github.com/sergiocunduri/FastPlayer/releases/latest/download/FastPlayer.apk"><img src="https://img.shields.io/badge/Descargar-FastPlayer.apk-2ea44f?style=for-the-badge&logo=android" alt="Descargar APK de Fast Player" /></a>
	<a href="https://github.com/sergiocunduri/FastPlayer/releases/latest"><img src="https://img.shields.io/github/v/release/sergiocunduri/FastPlayer?display_name=tag&style=for-the-badge&color=0f766e" alt="Última versión de Fast Player" /></a>
	<a href="https://github.com/sergiocunduri/FastPlayer/releases"><img src="https://img.shields.io/github/downloads/sergiocunduri/FastPlayer/total?style=for-the-badge&color=8b5cf6" alt="Descargas totales" /></a>
	<a href="LICENSE"><img src="https://img.shields.io/badge/Licencia-MIT-0284c7?style=for-the-badge" alt="Licencia MIT" /></a>
	<a href="https://ko-fi.com/sergiocunduri"><img src="https://img.shields.io/badge/Apoyar-Ko--fi-ff5e5b?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Apoyar en Ko-fi" /></a>
</p>

**Fast Player** es un reproductor multimedia diseñado para Android TV, desarrollado con Kotlin, Jetpack Compose, Room, Hilt y Media3.

Creado por **Sergio Cunduri**, está pensado para listas grandes, navegación cómoda con control remoto (D-pad), enriquecimiento de metadatos con TMDB configurado por el usuario, sincronización de progreso con Trakt.tv, reproducción estable en 4K/HDR y una experiencia limpia para la sala. Actualmente está enfocado en proveedores `Xtream Codes`, con secciones dedicadas para `TV en vivo`, `Plataformas`, `Películas` y `Series`.

## Características principales

- Interfaz optimizada para Android TV con foco amigable para D-pad, navegación contextual hacia atrás y encabezados hero de pantalla completa con lo último reproducido
- Soporte para proveedores `Xtream Codes` con configuración rápida mediante código QR desde el teléfono en la red local (LAN)
- Enriquecimiento opcional de metadatos de TMDB (pósters, fondos, sinopsis, calificaciones, reparto y episodios) usando tu propia clave API (BYOK), almacenada en caché local con Room
- Sincronización con Trakt.tv (Device Code Flow) para *Continuar viendo*, historial y listas entre dispositivos
- Vista de `Plataformas` que organiza películas y series por servicio de streaming
- Navegación rápida en TV en vivo con vista previa controlada, favoritos, canales recientes, grupos personalizados y guía EPG superpuesta
- Reproducción acelerada por hardware en 4K/HDR/HEVC con cambio automático de `SurfaceView`, respaldo de códecs y opción de reproductor externo
- Copias de seguridad locales y en Google Drive, control parental y actualizaciones dentro de la app mediante GitHub Releases (`sergiocunduri/FastPlayer`)

## Descarga y actualizaciones

- Versiones oficiales: [https://github.com/sergiocunduri/FastPlayer/releases](https://github.com/sergiocunduri/FastPlayer/releases)
- Último APK: [FastPlayer.apk](https://github.com/sergiocunduri/FastPlayer/releases/latest/download/FastPlayer.apk)
- Descarga mediante **Downloader** (código): `8876913`
- URL de descarga **Downloader**: `http://aftv.news/8876913`
- Fast Player comprueba automáticamente `https://api.github.com/repos/sergiocunduri/FastPlayer/releases/latest` (y `releases?per_page=20` para versiones beta) y te notifica en la app cuando hay una versión más reciente disponible.


## Compilación

Requisitos:
- Android Studio
- Android SDK
- JDK 17+

```bash
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew testDebugUnitTest
```

## Notas

- Fast Player es un cliente reproductor multimedia, no un proveedor de contenido.
- Usa únicamente listas, streams y fuentes de guía a las que tengas derecho de acceso.
- Los metadatos de TMDB requieren tu propia clave/token de API (la app no incluye ninguna clave compartida).
- Las claves API locales y los archivos de firma (`local.properties`, `keystore.properties`) están excluidos del control de versiones.

## Licencia

MIT License — Copyright (c) 2026 Sergio Cunduri. Ver [LICENSE](LICENSE) para detalles completos.

## Créditos

Este proyecto se inspiró y tomó como referencia el trabajo original de **StreamVault** y su desarrollador **Davidona**.
