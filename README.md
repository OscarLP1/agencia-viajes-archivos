# Brújula Viajes

Aplicación de escritorio para consultar vuelos, crear reservas y gestionar boletos con Java Swing. Los datos se guardan localmente en archivos serializados (`.ser`).

> Proyecto académico. No está preparado para manejar cuentas ni pagos reales.

## Interfaz

![Panel del viajero de Brújula Viajes con accesos a vuelos, reservas, boletos y tarjetas](docs/assets/panel.png)

| Inicio de sesión | Consulta de vuelos |
| --- | --- |
| ![Pantalla de acceso a Brújula Viajes](docs/assets/acceso.png) | ![Tabla de vuelos con filtros de origen, destino y precio](docs/assets/vuelos.png) |

## Funcionalidades

- Registro e inicio de sesión de clientes.
- Edición de la información de usuario.
- Consulta y filtrado de vuelos por tarifa, horario, origen, destino y estado.
- Reserva de uno o varios vuelos y selección de asientos.
- Registro de tarjetas y flujo de pago simulado dentro de la aplicación.
- Gestión de vuelos desde una pantalla de administración.

## Arquitectura

La interfaz Swing invoca la lógica de la aplicación. La lógica lee y escribe objetos Java serializados en el directorio de trabajo; no hay servidor HTTP ni base de datos.

```mermaid
flowchart LR
    Usuario[Cliente o administrador] --> UI[Interfaz Java Swing]
    UI --> Logica[Clases de lógica y modelos]
    Logica --> Archivos[(Archivos .ser locales)]
    Logica --> Datos[BaseDatos.txt: datos iniciales de vuelos]
```

### Modelo de objetos

`Usuario` contiene tarjetas y se relaciona con reservas mediante la cédula. `ItinerarioReserva` conserva los identificadores de vuelos y asientos. `Vuelo` contiene sus asientos y `CompraBoleto` referencia una reserva.

```mermaid
classDiagram
    class Usuario {
        cedula
        nombre
        correo
        password
    }
    class TarjetaCredito {
        numeroTarjeta
        fechaVencimiento
        codigoSeguridad
    }
    class ItinerarioReserva {
        cedulaCliente
        idVuelos
        idAsientosTomados
    }
    class Vuelo {
        idVuelo
        origen
        destino
        asientos
    }
    class CompraBoleto {
        idReservacion
        precioTotal
    }
    Usuario "1" --> "0..*" TarjetaCredito
    Usuario "1" --> "0..*" ItinerarioReserva : cedulaCliente
    ItinerarioReserva "0..*" --> "1..*" Vuelo : idVuelos
    CompraBoleto "0..*" --> "1" ItinerarioReserva : idReservacion
```

## Tecnologías

- Java 19
- Maven
- Java Swing
- NetBeans AbsoluteLayout (`org.netbeans.external:AbsoluteLayout:RELEASE160`)
- Persistencia local con serialización de objetos Java

## Requisitos

- JDK 19 o compatible con el nivel de compilación configurado.
- Maven instalado y disponible como `mvn`.
- Entorno gráfico de escritorio para abrir la interfaz Swing.

## Instalación y ejecución local

Desde la raíz del repositorio:

```bash
git clone https://github.com/OscarLP1/agencia-viajes-archivos.git
cd agencia-viajes-archivos
mvn clean compile
mvn exec:java "-Dexec.mainClass=com.mycompany.agenciaApp.AgenciaApp"
```

El segundo comando usa la clase principal real. El valor `exec.mainClass` que aparece actualmente en `pom.xml` apunta a un paquete y una clase distintos; por eso se indica explícitamente al ejecutar.

La aplicación crea o modifica archivos de datos en el directorio de trabajo. Haz una copia antes de cambiar o borrar esos archivos.

## Configuración

No se encontraron variables de entorno ni un archivo `.env`. Maven descarga la dependencia declarada en `pom.xml` cuando sea necesario. Los datos y las rutas de almacenamiento se gestionan directamente desde el código.

| Dato | Uso |
| --- | --- |
| `usuarios.ser` | Cuentas de clientes |
| `vuelos.ser` | Vuelos guardados |
| `reservas.ser` | Reservas |
| `boletos.ser` | Boletos |
| `usuario.ser` | Usuario de la sesión |
| `vuelo.ser` | Vuelo seleccionado |
| `vuelosagregados.ser` | Vuelos seleccionados durante el flujo de reserva |
| `tarjetaActual.ser` | Tarjeta seleccionada |
| `BaseDatos.txt` | Datos de vuelos cargados por la lógica de la aplicación |

Los archivos `.ser` son datos locales de ejecución, no configuración. El repositorio contiene actualmente archivos serializados versionados; revisa su contenido y retíralos del control de versiones si incluyen información personal.

## Comandos Maven

| Comando | Propósito |
| --- | --- |
| `mvn clean compile` | Limpia y compila el proyecto |
| `mvn exec:java "-Dexec.mainClass=com.mycompany.agenciaApp.AgenciaApp"` | Inicia la interfaz Swing |
| `mvn test` | Ejecuta pruebas si se agregan; no se encontraron pruebas automatizadas en el repositorio |

## API y flujo principal

La aplicación no expone una API HTTP. El acceso ocurre mediante las pantallas de inicio de sesión, registro, consulta de vuelos, reserva, asientos y pago.

```mermaid
sequenceDiagram
    actor Cliente
    participant UI as Interfaz Swing
    participant Logica as AgenciaDeViajes
    participant Datos as Archivos locales
    Cliente->>UI: Inicia sesión o crea una cuenta
    UI->>Logica: Consulta usuarios y vuelos
    Logica->>Datos: Lee archivos serializados
    Datos-->>Logica: Devuelve los objetos guardados
    Logica-->>UI: Presenta vuelos disponibles
    Cliente->>UI: Selecciona vuelos y asientos
    UI->>Logica: Guarda la reserva y el boleto
    Logica->>Datos: Escribe archivos serializados
```

## Pruebas

No se encontraron pruebas automatizadas en el repositorio.

## Despliegue

No se encontró configuración de empaquetado ejecutable, contenedor o despliegue remoto. Para usar la aplicación, compílala en un equipo con escritorio Java. Los archivos `.ser` se guardan en el directorio desde el que se inicia el proceso.

## Seguridad y limitaciones

- El código guarda contraseñas y datos completos de tarjetas en objetos serializados sin cifrado. No uses datos reales.
- El acceso administrativo está definido directamente en el código. Debe reemplazarse por una gestión de roles y credenciales segura antes de cualquier uso real.
- `ObjectInputStream` no debe leer archivos no confiables; la deserialización de objetos puede ejecutar comportamientos no deseados.
- Los archivos de persistencia están en el directorio de trabajo y algunos ya están versionados en este repositorio. No subas archivos con datos personales.
- No hay autenticación HTTP, CORS ni secretos de entorno porque el proyecto es una aplicación local de escritorio.
- La interfaz usa posiciones y tamaños absolutos en varias pantallas. El diseño puede variar al cambiar la resolución, la escala del sistema o el tamaño de fuente.
