# Sistema de gestión comercial con microservicios

Proyecto con backend Java y Spring Cloud y una interfaz Angular. Organiza catálogo, productos, inventario, compras, ventas, caja y usuarios en servicios separados.

## Arquitectura

```mermaid
flowchart LR
    UI[Frontend Angular] --> Gateway[API Gateway]
    Gateway --> Servicios[Servicios de negocio]
    Servicios --> PostgreSQL[(PostgreSQL)]
    Servicios --> MySQL[(MySQL)]
    Gateway -. descubrimiento .-> Eureka[Eureka]
    Servicios -. registro .-> Eureka
    Config[Config Server] -. configuración .-> Servicios
```

## Módulos

| Carpeta | Responsabilidad |
|---|---|
| `ms-frontend` | Interfaz web Angular |
| `ms-config-server` | Configuración centralizada |
| `ms-eureka-server` | Registro y descubrimiento de servicios |
| `ms-gateway-server` | Entrada a las APIs y documentación agregada |
| `ms-catalogo-service` | Categorías del catálogo |
| `ms-producto-service` | Productos |
| `ms-inventario-service` | Inventario |
| `ms-compras-service` | Compras |
| `ms-ventas-service` | Ventas |
| `ms-caja-service` | Caja |
| `ms-usuarios-service` | Usuarios y autenticación |
| `config-data` | Configuraciones de desarrollo |

## Requisitos

- JDK 17, según los archivos `pom.xml`, y Maven instalado.
- Node.js y npm compatibles con las versiones de Angular de [package.json](ms-frontend/package.json).
- PostgreSQL y MySQL locales.
- Acceso a los repositorios y dependencias que utiliza Config Server.

## Preparar la configuración

Antes de iniciar, revisa `src/main/resources/application.yml` en cada servicio y los archivos de `config-data`:

1. Configura los accesos a las bases de datos. PostgreSQL utiliza `ms_catalogo`, `ms_inventario`, `ms_caja` y `ms_usuarios`; MySQL utiliza `ms_producto`, `ms_compras` y `ms_ventas`.
2. Unifica el puerto de Config Server: su archivo local declara **7071**, pero los clientes buscan **7070**. Puedes iniciarlo con `SERVER_PORT=7070 mvn spring-boot:run` desde su carpeta.
3. Revisa la URL Git de Config Server: actualmente apunta a otro repositorio (`TiconaLuisY/UNAJIngSoftware`), no a esta copia. El contenido de ese repositorio determina la configuración remota que reciben los servicios.
4. Unifica la URL de la API: el Gateway declara **8080**, mientras `ms-frontend/src/environments/environment.development.ts` apunta a **8090**. Para usar el Gateway por defecto, cambia esa URL a `http://localhost:8080`.
5. Revisa la configuración remota del Gateway: define rutas explícitas para categorías y productos. Comprueba también las rutas de los demás módulos antes de probar sus pantallas.

Los archivos contienen valores predeterminados de desarrollo. Configura credenciales propias y un `APP_SECRETO` compartido entre Gateway y usuarios antes de un despliegue.

## Iniciar el backend

Cada servicio tiene su propio `pom.xml`; no hay un comando Maven único en la raíz. Abre una terminal por servicio y ejecuta desde su carpeta:

```bash
mvn spring-boot:run
```

Orden recomendado, después de preparar las bases de datos:

1. `ms-config-server`, con el puerto acordado en el paso anterior.
2. `ms-eureka-server`.
3. Servicios de negocio: catálogo, producto, inventario, usuarios, caja, compras y ventas.
4. `ms-gateway-server`.

Espera a que cada proceso termine de arrancar. Los servicios con puerto dinámico muestran el puerto asignado en sus registros; confirma su registro en Eureka.

## Iniciar la interfaz

Después de ajustar la URL de desarrollo de la API:

```bash
cd ms-frontend
npm ci
npm start
```

Abre <http://localhost:4200>. La guía de la interfaz está en [ms-frontend/README.md](ms-frontend/README.md).

## Comprobar la instalación

- Eureka: <http://localhost:8761>.
- Swagger del Gateway: <http://localhost:8080/doc/swagger-ui.html>, si conservas su puerto por defecto.
- Comprueba que los servicios aparezcan en Eureka y que las solicitudes del frontend lleguen al Gateway.

Las instrucciones se elaboraron revisando los archivos del proyecto; no constituyen una ejecución validada de todos los servicios. No se incluye un despliegue automático ni una demo pública en esta guía.
