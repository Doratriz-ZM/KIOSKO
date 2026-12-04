# Kiosko POS

Sistema de punto de venta con facturación electrónica para colmados y pequeños comercios de la República Dominicana.

Kiosko POS ayuda a emprendedores y comerciantes a cumplir con la obligación de emitir **Comprobantes Fiscales Electrónicos (e-CF)** establecida por la **Ley 32-23** de la DGII. Lo hace con una aplicación de escritorio sencilla, pensada para el día a día de un negocio pequeño.

![Diagrama de clases](docs/diagrama_clases_kiosko.png)

---

## Contenido

- [Características](#características)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Requisitos](#requisitos)
- [Instalación y configuración](#instalación-y-configuración)
- [Ejecución](#ejecución)
- [Roles y permisos](#roles-y-permisos)
- [Equipo](#equipo)

---

## Características

- **Ventas y facturación electrónica**: emisión de facturas de crédito fiscal y de consumo, con cálculo automático de subtotal, ITBIS y total.
- **Notas de crédito**: anulación total o parcial de una factura ya emitida.
- **Control de secuencias e-NCF**: rangos autorizados por tipo de comprobante y vencimiento.
- **Estado ante la DGII**: seguimiento de cada comprobante (aceptado, en proceso, rechazado, aceptado condicional, anulado).
- **Productos e inventario**: precios de compra y venta, ITBIS, existencia, vencimiento y foto del producto.
- **Clientes**: registro por RNC o cédula, consumidor final y facturas por cliente.
- **Cajas y turnos**: apertura con fondo inicial, cierre con efectivo contado y cuadre (esperado contra contado).
- **Cierre consolidado**: resumen diario de las ventas del colmado.
- **Reportes**: ventas por día, productos más vendidos y resúmenes por período.
- **Exportaciones**: Excel (.xlsx), CSV, PDF, XML del e-CF y paquetes ZIP.
- **Usuarios y sesión**: inicio de sesión con usuario y contraseña, roles, perfil y cambio de contraseña.
- **Interfaz moderna**: tema claro con FlatLaf, notificaciones, ayuda integrada y diseño adaptable.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 21 |
| Swing + [FlatLaf](https://www.formdev.com/flatlaf/) | 3.7.2 |
| FlatLaf Fonts (Inter) | 4.1 |
| [MigLayout](https://www.miglayout.com/) | 11.4.2 |
| SQL Server + Microsoft JDBC Driver | 13.6.0 |

Las librerías están incluidas en la carpeta `lib/`.

## Arquitectura

El proyecto se organiza en capas:

```
vista  →  Service  →  repository  →  model
                 ↘     util     ↙
```

| Paquete | Responsabilidad |
|---|---|
| `model` | Entidades del dominio: `Persona`, `Cliente`, `Empleado`, `Rol`, `Producto`, `ComprobanteFiscal`, `FacturaElectronica`, `NotaCredito`, `CierreConsolidadoColmado`, `DetalleVenta`, `Caja`, `Turno`, `EstadoDGII`. |
| `model.abstractas` | Clases base abstractas (`Persona`, `ComprobanteFiscal`). |
| `model.interfaces` | Contratos `ValidableDGII` y `ExportableComprobante`. |
| `Service` | Lógica de negocio: facturación, envío a la DGII, productos, clientes, empleados, cajas y turnos, cierres, secuencias, exportaciones y sesión. |
| `repository` | Acceso a datos en SQL Server (`ConexionBD`, `ProductoBD`, `ClienteBD`, `EmpleadoBD`, `CajaBD`, `SecuenciaBD`, `ComprobantesBD`, `AlmacenDatos`, `Esquema`). |
| `util` | Utilidades: `GeneradorNCF`, `ExcelXlsx`, `PdfImagenes`. |
| `vista` | Interfaz gráfica: marco principal, páginas, diálogos, componentes y tema. |

El diagrama de clases completo está en [`docs/diagrama_clases_kiosko.png`](docs/diagrama_clases_kiosko.png).

## Estructura del proyecto

```
KioskoProject/
├── basedatos/              Scripts de SQL Server (ejecutar en orden)
├── docs/                   Diagrama de clases
├── lib/                    Librerías (FlatLaf, MigLayout, mssql-jdbc)
├── recursos/
│   └── productos/          Fotos de los productos
├── src/
│   ├── model/
│   │   ├── abstractas/
│   │   └── interfaces/
│   ├── Service/
│   ├── repository/
│   ├── util/
│   └── vista/
│       ├── App.java        Punto de entrada
│       ├── marco/          Ventana principal, encabezado y menú lateral
│       ├── paginas/        Inicio, Ventas, Productos, Clientes, Comprobantes, Reportes, Ajustes, Login
│       ├── dialogos/       Facturación, productos, clientes, notas de crédito, exportación y ayuda
│       ├── componentes/    Botones, campos, tablas, gráficas, tarjetas
│       └── tema/           Paleta, tipografía, iconos, ilustraciones y logos
├── kiosko.properties.ejemplo
└── README.md
```

## Requisitos

- JDK 21 o superior
- SQL Server 2019 o superior (también funciona SQL Server Express)
- Eclipse o IntelliJ IDEA (el repositorio incluye la configuración de ambos)

## Instalación y configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/Doratriz-ZM/KIOSKO.git
```

### 2. Crear la base de datos

Los scripts están en la carpeta `basedatos/`. Ábrelos en SQL Server Management Studio y ejecútalos en orden:

| Orden | Script | Qué hace |
|---|---|---|
| 1 | `01_kiosko_db.sql` | Crea la base `Kiosko` con sus tablas, tipos de comprobante, secuencias y el procedimiento `usp_GenerarEncf`. |
| 2 | `02_kiosko_login.sql` | Crea el usuario de SQL Server `kiosko_app` que usa la aplicación. |
| 3 | `03_kiosko_usuarios.sql` | Crea empleados, cajas, turnos y contactos, junto con el usuario administrador inicial. |
| 4 | `04_kiosko_turnos.sql` | Relaciona cada comprobante con el turno en que se emitió. |
| 5 | `05_kiosko_permisos.sql` | Da a `kiosko_app` los permisos sobre las tablas y el procedimiento. |

> El modo de autenticación de SQL Server debe ser **SQL Server y Windows** (Propiedades del servidor → Seguridad) para que `kiosko_app` pueda iniciar sesión.

### 3. Configurar la conexión

La aplicación trae una conexión por defecto. Si tu servidor de SQL Server tiene otro nombre, copia `kiosko.properties.ejemplo`, renombra la copia a `kiosko.properties` y cambia los datos:

```properties
servidor=localhost\\SQLEXPRESS
base=Kiosko
seguridadIntegrada=false
usuario=kiosko_app
clave=casita23!
```

- `servidor`: nombre del equipo y de la instancia, con la barra invertida doble (`\\`).
- `seguridadIntegrada=true` usa la autenticación de Windows, y en ese caso `usuario` y `clave` no hacen falta.
- `empresa.nombre`, `empresa.rnc`, `empresa.telefono` y `empresa.direccion` son los datos del negocio que salen en el ticket, el XML y el PDF.

`kiosko.properties` está en el `.gitignore`, así que la configuración de cada computadora no se sube al repositorio.

### 4. Agregar las librerías

Si el IDE no las detecta solo, agrega al *build path* todos los `.jar` de la carpeta `lib/`.

## Ejecución

Ejecuta la clase principal:

```
vista.App
```

Usuario inicial:

| Usuario | Contraseña | Rol |
|---|---|---|
| `jpedro` | `1234` | Administrador |

Cambia la contraseña desde **Perfil** después del primer inicio de sesión. Si no hay un turno abierto, la aplicación te pide elegir una caja y abrir uno antes de facturar.

## Roles y permisos

| Rol | Acceso |
|---|---|
| **Administrador** | Todo el sistema: ventas, inventario, reportes, ajustes y usuarios. |
| **Supervisor** | Ventas, notas de crédito, inventario, reportes y cierres. |
| **Cajero** | Vender, facturar y consultar clientes y productos. |

## Equipo

| Integrante | GitHub | Aportes |
|---|---|---|
| Doratriz Martínez | [@Doratriz-ZM](https://github.com/Doratriz-ZM) | Base de datos · Apartado visual y sus funciones · Revisión y corrección de errores |
| Joel F. Mariano | [@joelfmariano](https://github.com/joelfmariano) | Funciones internas del proyecto |
| Sebastián Guzmán | [@guzmanwolf6](https://github.com/guzmanwolf6) | Funciones internas del proyecto |
| Axel Paula | [@Axllll](https://github.com/Axllll) | Funciones internas del proyecto |
| Noel Familia | [@noel9092-afk](https://github.com/noel9092-afk) | Funciones internas del proyecto |

Proyecto desarrollado como solución a la facturación electrónica obligatoria en la República Dominicana (Ley 32-23, DGII).
