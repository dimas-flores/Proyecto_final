# Interfaz de gestión comercial

Frontend Angular del [sistema de gestión comercial con microservicios](../README.md). Consume las APIs del backend a través del Gateway.

## Desarrollo local

Necesitas Node.js y npm compatibles con [package.json](package.json), además del backend iniciado según la guía principal.

1. Ajusta `apiUrl` en `src/environments/environment.development.ts` al puerto del Gateway. Actualmente apunta a `http://localhost:8090`; el backend declara 8080 por defecto.
2. Instala las dependencias e inicia Angular:

```bash
npm ci
npm start
```

Abre <http://localhost:4200>.

## Compilación y pruebas

```bash
npm run build
npm test
```

La compilación de producción utiliza `src/environments/environment.ts`, donde también debes revisar la URL de la API. Los archivos de salida se generan en `dist/`.

El comando de pruebas ejecuta la configuración de Vitest del proyecto; la existencia del comando no implica que todos los flujos funcionales estén cubiertos.
