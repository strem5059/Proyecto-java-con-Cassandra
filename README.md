# CASSANDRA - CRUD de Personas

Aplicacion web CRUD para gestionar personas, construida con **Jakarta EE 11**, **Apache Cassandra** (corriendo en Docker) y desplegada en **WildFly 41**.

---

## Requisitos Previos

| Requisito | Version |
|-----------|---------|
| Java JDK | 17 o superior |
| Apache Maven | 3.8+ |
| Docker | Cualquier version reciente |
| NetBeans | 28+ (con soporte Jakarta EE) |
| WildFly | 41.0.0.Beta1 |

---

## Paso 1: Levantar Cassandra en Docker

```bash
docker run -d --name personadb -p 9042:9042 -e CASSANDRA_BROADCAST_RPC_ADDRESS=127.0.0.1 cassandra:latest
```

Esperar aproximadamente 45-60 segundos a que Cassandra este completamente iniciado. Verificar con:

```bash
docker exec personadb cqlsh -e "DESCRIBE KEYSPACES;"
```

---

## Paso 2: Crear la Base de Datos en Cassandra

```sql
docker exec personadb cqlsh -e "CREATE KEYSPACE IF NOT EXISTS personas_db WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};"
```

```sql
docker exec personadb cqlsh -e "CREATE TABLE IF NOT EXISTS personas_db.personas (id UUID PRIMARY KEY, nombres TEXT, apellidos TEXT, fecha_nac TIMESTAMP, experiencia INT);"
```

Verificar que la tabla se creo correctamente:

```sql
docker exec personadb cqlsh -e "DESCRIBE TABLE personas_db.personas;"
```

---

## Paso 3: Compilar y Ejecutar el Proyecto

1. Abrir el proyecto en NetBeans
2. **Clean and Build** (o ejecutar `mvn clean package`)
3. Desplegar el WAR en WildFly 41
4. Abrir en el navegador: `http://localhost:8080/CASSANDRA-1.0-SNAPSHOT/`

---

## Estructura del Proyecto

```
CASSANDRA/
├── pom.xml
├── src/main/java/
│   ├── bean/
│   │   └── CassandraBean.java
│   ├── controllador/
│   │   └── PersonasControllers.java
│   ├── com/mycompany/mongoverano2026/utiles/
│   │   ├── Conexion_Cassandra.java
│   │   └── ConfigFile.java
│   ├── modelo/
│   │   ├── Persona.java
│   │   └── PersonaRequest.java
│   └── persistencia/
│       └── PersonaDB.java
├── src/main/webapp/
│   ├── WEB-INF/
│   │   ├── beans.xml
│   │   ├── web.xml
│   │   └── jboss-deployment-structure.xml
│   ├── personas.jsp
│   └── formulariopersona.jsp
└── src/main/resources/
    ├── LogBack.xml
    └── mongodb.properties
```

---

## Documentacion de Clases

### `Conexion_Cassandra.java`
**Paquete:** `com.mycompany.mongoverano2026.utiles`

Se encarga de establecer y gestionar la conexion con el servidor de Apache Cassandra usando el driver DataStax (CqlSession).

**Por que se hace asi:**
- Cassandra funciona con un protocolo propio (CQL) diferente al SQL tradicional. El driver DataStax (`CqlSession`) es la forma estandar de conectarse desde Java.
- Se configura el `contact point` (IP y puerto 9042), el `datacenter` local y el `keyspace` por defecto.
- La clase es independiente del ciclo de vida de la aplicacion, permitiendo reutilizar la conexion.

**Metodos principales:**
- `crearConexion()` - Crea el `CqlSession` conectando a Cassandra en `127.0.0.1:9042`
- `getSession()` - Retorna la sesion activa
- `cerrarConexion()` - Cierra la sesion liberando recursos

---

### `CassandraBean.java`
**Paquete:** `bean`

Bean CDI de alcance `@ApplicationScoped` que gestiona el ciclo de vida de la conexion a Cassandra dentro de la aplicacion Jakarta EE.

**Por que se hace asi:**
- Jakarta EE usa CDI (Contexts and Dependency Injection) para gestionar beans que deben vivir durante toda la aplicacion.
- `@ApplicationScoped` asegura que solo exista UNA instancia de la conexion compartida por todos los servlets.
- `@PostConstruct` inicializa la conexion cuando el bean se crea (al arrancar la app).
- `@PreDestroy` cierra la conexion cuando la app se apaga, evitando fugas de memoria.

---

### `PersonasControllers.java`
**Paquete:** `controllador`

Servlet principal que maneja todas las peticiones HTTP (GET y POST) relacionadas con personas. Implementa el patron CRUD completo.

**Por que se hace asi:**
- Un solo Servlet centraliza toda la logica de navegacion, evitando multiplos servlets.
- Se usa `@WebServlet` con dos URL patterns (`/PersonasController` y `/personas`) para flexibilidad.
- El metodo `procesar()` usa un parametro `accion` para decidir que operacion ejecutar (listar, agregar, guardar, editar, eliminar).
- Se inyecta `CassandraBean` via `@Inject` (CDI) para obtener la conexion.

**Flujo de operaciones:**
- `listar` - Muestra todas las personas en `personas.jsp`
- `agregar` - Abre el formulario vacio en `formulariopersona.jsp`
- `guardar` - Valida datos, inserta o edita en Cassandra, muestra resultado en la pagina
- `editar` - Busca la persona por ID y abre el formulario con datos
- `eliminar` - Elimina la persona por ID y redirige al listado

---

### `PersonaDB.java`
**Paquete:** `persistencia`

Capa de acceso a datos (DAO) que ejecuta las operaciones CQL directamente contra Cassandra.

**Por que se hace asi:**
- Separa la logica de base de datos del controlador, siguiendo el patron de arquitectura en capas.
- Recibe un `CqlSession` en el constructor (inyeccion de dependencias manual), lo que facilita las pruebas.
- Usa `SimpleStatement` con parametros posicionales (`?`) para evitar inyeccion CQL.
- Las fechas se convierten de `Date` a `Instant` porque el driver DataStax solo acepta `java.time.Instant` para columnas `TIMESTAMP` de Cassandra.
- El metodo `validar()` valida los datos antes de enviarlos a la base de datos.

**Metodos principales:**
- `getPersonas()` - Ejecuta `SELECT * FROM personas` y retorna la lista
- `insertar()` - Genera un UUID y ejecuta `INSERT INTO personas`
- `editar()` - Ejecuta `UPDATE personas SET ... WHERE id = ?`
- `eliminar()` - Ejecuta `DELETE FROM personas WHERE id = ?`
- `buscar()` - Ejecuta `SELECT * FROM personas WHERE id = ?`
- `validar()` - Valida que los campos no esten vacios y tengan formato correcto

---

### `Persona.java`
**Paquete:** `modelo`

POJO (Plain Old Java Object) que representa la entidad Persona con sus atributos.

**Campos:**
- `id` (UUID) - Identificador unico generado por Cassandra
- `nombres` (String) - Nombres de la persona
- `apellidos` (String) - Apellidos de la persona
- `fechaNac` (Date) - Fecha de nacimiento
- `experiencia` (int) - Anos de experiencia

---

### `PersonaRequest.java`
**Paquete:** `modelo`

DTO (Data Transfer Object) que se usa para transportar datos entre el controlador y las vistas JSP.

**Por que se hace asi:**
- Los JSP no pueden trabajar directamente con objetos `Date` o `UUID` de forma comoda.
- Todos los campos son `String` para facilitar el llenado y lectura de formularios HTML.
- Convierte de `Persona` (con tipos Java) a `PersonaRequest` (todo String) y viceversa.

---

## Como Funciona la Conexion Cassandra + NetBeans

### Arquitectura de la conexion

```
[WildFly 41]
    |
    ├── [CDI Container]
    │       |
    │       └── CassandraBean (@ApplicationScoped)
    │               |
    │               └── Conexion_Cassandra
    │                       |
    │                       └── CqlSession ──────── [Docker: Cassandra 9042]
    │
    └── [PersonasControllers] (@WebServlet)
            |
            ├── @Inject CassandraBean
            └── PersonaDB (recibe CqlSession)
```

### Flujo de una peticion

1. El navegador envia una peticion a `/PersonasController?accion=listar`
2. WildFly la enruta al servlet `PersonasControllers`
3. El servlet usa `CassandraBean` (inyectado via CDI) para obtener la `Conexion_Cassandra`
4. De la conexion obtiene el `CqlSession` y lo pasa a `PersonaDB`
5. `PersonaDB` ejecuta la consulta CQL: `SELECT * FROM personas`
6. El driver DataStax envia la peticion a Cassandra via el protocolo nativo (puerto 9042)
7. Cassandra responde con los datos
8. `PersonaDB` convierte cada `Row` en un objeto `Persona`
9. El servlet envia la lista al JSP para renderizar el HTML

### Por que Docker?

- Cassandra es un servicio pesado que requiere configuracion especifica del sistema operativo.
- Docker aislalo en un contenedor, evitando conflictos con el sistema.
- El puerto 9042 se expone para que la aplicacion Java se conecte desde fuera del contenedor.

### Puerto 9042

Cassandra usa el puerto 9042 para su protocolo nativo binario (no usa SQL por HTTP). El driver DataStax se conecta directamente a este puerto usando un protocolo optimizado para alto rendimiento.

---

## Comandos Utiles de Cassandra

```sql
-- Verificar conexion
docker exec personadb cqlsh

-- Listar keyspaces
DESCRIBE KEYSPACES;

-- Usar la base de datos
USE personas_db;

-- Ver todos los registros
SELECT * FROM personas;

-- Insertar registro de prueba
INSERT INTO personas (id, nombres, apellidos, fecha_nac, experiencia)
VALUES (uuid(), 'Juan', 'Perez', '1990-05-15', 5);

-- Contar registros
SELECT COUNT(*) FROM personas;
```

---

## Solucion de Problemas

| Problema | Solucion |
|----------|----------|
| Cassandra no inicia en Docker | Verificar que el puerto 9042 no este en uso. Agregar `-e CASSANDRA_BROADCAST_RPC_ADDRESS=127.0.0.1` al crear el contenedor |
| NetBeans se cierra | Aumentar memoria: agregar `-J-Xmx1024m` en `netbeans.conf` |
| Error `CodecNotFoundException: [null <-> java.util.Date]` | Convertir `Date` a `Instant` antes de pasarlo al driver Cassandra |
| Error WildFly con Netty | El archivo `jboss-deployment-structure.xml` excluye modulos de WildFly que confligen con el driver |
| Punto rojo en la pagina | Verificar que el contenedor Docker este corriendo: `docker ps` |

---

## Tecnologias Utilizadas

- **Jakarta EE 11** - Plataforma de aplicaciones web Java
- **Apache Cassandra** - Base de datos NoSQL distribuida
- **DataStax Java Driver 4.17.0** - Driver oficial de Cassandra para Java
- **WildFly 41** - Servidor de aplicaciones
- **Docker** - Contenedor para Cassandra
- **Bootstrap 5.3** - Framework CSS para la interfaz
- **Logback** - Sistema de logging
- **JSTL** - Tag library para JSP
