# Programación Distribuida

Repositorio para las prácticas y proyectos de la asignatura **Programación Distribuida**.
Incluye microservicios desarrollados con **Quarkus**, gestión de persistencia con **Hibernate ORM Panache**, base de datos **PostgreSQL** y contenedores orquestados con **Docker Compose**.

---

## 📁 Estructura del Proyecto

* **`app-authors`**: Microservicio para autores en Quarkus (Puerto `8070`).
* **`app-books`**: Microservicio para libros en Quarkus (Puerto `8080`).
* **`web01`**, **`web02`**, **`web03`**: Módulos y prácticas complementarias.
* **`docker-compose.yml`**: Servicios de infraestructura (Base de datos PostgreSQL y Adminer).

---

## 🐳 1. Infraestructura con Docker

La base de datos y herramientas de administración se gestionan mediante Docker Compose.

* **PostgreSQL**: `localhost:5433` (Base de datos: `books-db`, Usuario: `postgres`, Contraseña: `postgres`)
* **Adminer** (Gestor web de BD): [http://localhost:8088](http://localhost:8088)
  * **Motor de base de datos:** `PostgreSQL`
  * **Servidor:** `books-db`
  * **Usuario:** `postgres`
  * **Contraseña:** `postgres`
  * **Base de datos:** `books-db`

### Comandos en Windows (Casa / PowerShell o CMD)
```powershell
# Iniciar contenedores en segundo plano
docker compose up -d

# Ver el estado de los contenedores
docker compose ps

# Ver logs de la base de datos
docker compose logs -f books-db

# Detener los contenedores
docker compose down

# Detener y borrar volúmenes (reiniciar la base de datos limpia)
docker compose down -v
```

### Comandos en Linux (Universidad / Terminal Bash)
> **Nota:** Si tu usuario en la universidad no está en el grupo `docker`, agrega `sudo` antes de cada comando.

```bash
# Iniciar contenedores en segundo plano
docker compose up -d
# (o si usas versión anterior de docker-compose: sudo docker-compose up -d)

# Ver el estado de los contenedores
docker compose ps

# Ver logs en tiempo real
docker compose logs -f

# Detener los contenedores
docker compose down
```

---

## ⚡ 2. Ejecutar Microservicios Quarkus

Cada microservicio se ejecuta de forma independiente usando el wrapper de Gradle (`gradlew`).

### Requisito previo en Linux (Universidad)
En Linux debes asegurarte de que el script wrapper tenga permisos de ejecución:
```bash
chmod +x gradlew
```

---

### Modo Desarrollo (Quarkus Dev Mode con Live Reload)

#### En Windows:
```powershell
# Levantar microservicio app-authors (Puerto 8070)
.\gradlew :app-authors:quarkusDev

# Levantar microservicio app-books (Puerto 8080)
.\gradlew :app-books:quarkusDev
```

#### En Linux:
```bash
# Levantar microservicio app-authors (Puerto 8070)
./gradlew :app-authors:quarkusDev

# Levantar microservicio app-books (Puerto 8080)
./gradlew :app-books:quarkusDev
```

---

### Consola Dev UI de Quarkus
Una vez levantado cada servicio en modo desarrollo, puedes ingresar a su panel interactivo:
* **app-authors Dev UI:** [http://localhost:8070/q/dev/](http://localhost:8070/q/dev/)
* **app-books Dev UI:** [http://localhost:8080/q/dev/](http://localhost:8080/q/dev/)

---

### Compilar y Empaquetar

```bash
# Windows
.\gradlew build

# Linux
./gradlew build
```

---

## 🧪 3. Pruebas de Endpoints (Navegador o Terminal)

Una vez que ambos microservicios y la base de datos están corriendo:

### A. Pruebas de `app-authors` (Puerto 8070)
| Endpoint | URL en Navegador | Comando en Terminal (Linux o Windows) |
| :--- | :--- | :--- |
| **Listar autores** | [http://localhost:8070/authors](http://localhost:8070/authors) | `curl http://localhost:8070/authors` |
| **Autor por ID** | [http://localhost:8070/authors/1](http://localhost:8070/authors/1) | `curl http://localhost:8070/authors/1` |
| **Autores por ISBN** | [http://localhost:8070/authors/buscar/978-0134686097](http://localhost:8070/authors/buscar/978-0134686097) | `curl http://localhost:8070/authors/buscar/978-0134686097` |

### B. Pruebas de `app-books` (Puerto 8080)
| Endpoint | URL en Navegador | Comando en Terminal (Linux o Windows) |
| :--- | :--- | :--- |
| **Listar todos los libros** | [http://localhost:8080/books](http://localhost:8080/books) | `curl http://localhost:8080/books` |
| **Libro por ISBN** | [http://localhost:8080/books/978-0134686097](http://localhost:8080/books/978-0134686097) | `curl http://localhost:8080/books/978-0134686097` |
| **Otro libro de prueba** | [http://localhost:8080/books/978-0596009205](http://localhost:8080/books/978-0596009205) | `curl http://localhost:8080/books/978-0596009205` |

> 💡 **Nota sobre la prueba principal:** Al consultar `http://localhost:8080/books`, `app-books` consulta su base de datos local y realiza una petición REST interna a `app-authors` (`http://localhost:8070/authors/buscar/{isbn}`) para inyectar los autores correspondientes en cada libro.

---

## 🔄 4. Flujo Completo para Clonar y Ejecutar

### 🐧 En Linux (Máquinas de la Universidad)

```bash
# 1. Clonar el repositorio y entrar
git clone https://github.com/Dennis290699/prog-distribuida.git
cd prog-distribuida

# 2. Permisos de ejecución para el wrapper de Gradle
chmod +x gradlew

# 3. Levantar la base de datos (agrega sudo si tu usuario no está en el grupo docker)
docker compose up -d

# 4. Asegurar Java 21 (si hay varias versiones instaladas)
# export JAVA_HOME=/ruta/a/jdk-21
# export PATH=$JAVA_HOME/bin:$PATH

# 5. En una primera terminal: Levantar app-authors (aplica migraciones Flyway)
./gradlew :app-authors:quarkusDev

# 6. En una segunda terminal: Levantar app-books
./gradlew :app-books:quarkusDev
```

### 🪟 En Windows (Tu PC en Casa)

```powershell
# 1. Clonar el repositorio y entrar
git clone https://github.com/Dennis290699/prog-distribuida.git
cd prog-distribuida

# 2. Levantar la base de datos (con Docker Desktop iniciado)
docker compose up -d

# 3. Asegurar Java 21 en la sesión de PowerShell (si java por defecto es otra versión)
$env:JAVA_HOME = "C:\Users\Usuario\.jdks\ms-21.0.13.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# 4. En la Terminal 1: Levantar app-authors (aplica migraciones Flyway)
.\gradlew :app-authors:quarkusDev

# 5. En una segunda terminal: Levantar app-books
.\gradlew :app-books:quarkusDev
```

---

## 🧭 5. Consul, Instancias y Balanceador

### 1. Levantar Consul
```bash
./consul agent -dev
```
* **Consola / Panel web de Consul:** [http://localhost:8500](http://localhost:8500)

### 2. Levantar instancias desde la consola
Asegúrate de haber compilado/empaquetado previamente (`./gradlew build`), luego ejecuta cada instancia indicando el puerto con `-Dquarkus.http.port`:
```bash
java -Dquarkus.http.port=8070 -jar app-authors/build/quarkus-app/quarkus-run.jar
```

### 3. Probar el balanceador
* **URL en navegador:** [http://localhost:9091/app-books/books](http://localhost:9091/app-books/books)
* **Comando en terminal:**
```bash
curl http://localhost:9091/app-books/books
```

---

## 🚦 6. Traefik

### 1. Iniciar Traefik
```bash
sudo ./traefik -api.insecure=true
```
* **Consola / Dashboard de Traefik:** [http://localhost:8080](http://localhost:8080)

### 2. Levantar `app-books` sin conflicto de puerto
Como Traefik usa el puerto `8080` para su consola, inicia la instancia de `app-books` en otro puerto (por ejemplo `8081`):
```bash
java -Dquarkus.http.port=8081 -jar app-books/build/quarkus-app/quarkus-run.jar
```
