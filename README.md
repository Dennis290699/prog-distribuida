# Programación Distribuida

Repositorio para las prácticas y proyectos de la asignatura **Programación Distribuida**.
Incluye microservicios desarrollados con **Quarkus**, gestión de persistencia con **Hibernate ORM Panache**, migraciones con **Flyway**, descubrimiento dinámico con **Consul**, balanceo de carga con **SmallRye Stork**, **MicroProfile REST Client**, base de datos **PostgreSQL** y contenedores orquestados con **Docker Compose**.

---

## 📁 Estructura del Proyecto

* **`app-authors`**: Microservicio de autores en Quarkus (Puerto `8070`, aplica todas las migraciones Flyway: `authors`, `books`, `books_authors`, `inventory`, `customers`, `purchase_orders` y `line_items`).
* **`app-books`**: Microservicio de libros en Quarkus (Puerto `8080`, consume `app-authors` vía Stork + Consul).
* **`app-customers`**: Microservicio de clientes y órdenes de compra en **Quarkus 4.0.2** (Puerto `8090`, consume `app-books` vía Stork + Consul).
* **`deployment/proxy-caddy`**: Configuración de reverse proxy con Caddy (Puerto `9091`).
* **`deployment/proxy-traefik`**: Configuración de reverse proxy con Traefik (Puerto `7070` / Dashboard `8888`).
* **`docker-compose.yml`**: Servicio de base de datos PostgreSQL (`localhost:5433`, BD: `books-db`, usuario/clave: `postgres`).
* **`web01`**, **`web02`**, **`web03`**: Módulos y prácticas complementarias.

> **Requisitos comunes:** Java 21, Gradle Wrapper (`9.6.0`, descargado automáticamente por `gradlew`) y Docker.

---

## 🪟 Guía Completa: PC de Casa (Windows / PowerShell)

### 1. Levantar la Base de Datos (Docker Desktop abierto)
```powershell
# Iniciar PostgreSQL en segundo plano
docker compose up -d

# Verificar estado / ver logs
docker compose ps
docker compose logs -f books-db

# Detener contenedores (agrega -v para reiniciar la BD limpia)
docker compose down
```

### 2. Levantar Consul (Terminal 1)
Desde la raíz del proyecto (usando `consul.exe` para Windows):
```powershell
.\consul.exe agent -dev
```
* **Consola web de Consul:** http://localhost:8500

### 3. Configurar Java 21 en cada terminal de PowerShell
Ejecuta estas dos líneas antes de usar `gradlew.bat` o `java` (si tu Java por defecto es otra versión):
```powershell
$env:JAVA_HOME = "C:\Users\Usuario\.jdks\ms-21.0.13.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### 4. Levantar Microservicios en Modo Desarrollo (`quarkusDev`)
Abre una terminal por cada microservicio (respetando el orden para que `app-authors` cree primero las tablas base):

```powershell
# Terminal 2: app-authors (Puerto 8070)
.\gradlew.bat :app-authors:quarkusDev

# Terminal 3: app-books (Puerto 8080)
.\gradlew.bat :app-books:quarkusDev

# Terminal 4: app-customers (Puerto 8090)
.\gradlew.bat :app-customers:quarkusDev
```

### 5. Compilar y Ejecutar Instancias Empaquetadas (Opcional / Múltiples Instancias)
```powershell
# Compilar todos los módulos
.\gradlew.bat build

# Ejecutar instancias independientes indicando puerto
java -Dquarkus.http.port=8070 -jar app-authors/build/quarkus-app/quarkus-run.jar
java -Dquarkus.http.port=8071 -jar app-authors/build/quarkus-app/quarkus-run.jar
java -Dquarkus.http.port=8080 -jar app-books/build/quarkus-app/quarkus-run.jar
java -Dquarkus.http.port=8090 -jar app-customers/build/quarkus-app/quarkus-run.jar
```

### 6. Reverse Proxy en Casa (Opcional)

#### Caddy (`deployment/proxy-caddy`)
```powershell
cd deployment\proxy-caddy
.\caddy.exe validate --config caddyfile
.\caddy.exe run --config caddyfile
```

#### Traefik (`deployment/proxy-traefik`)
```powershell
cd deployment\proxy-traefik
.\traefik.exe --configFile=traefik.yml
```
* **Dashboard Traefik:** http://localhost:8888 (o http://localhost:8080 si se inicia sin `traefik.yml`, en cuyo caso levanta `app-books` en otro puerto como `-Dquarkus.http.port=8081`).

---

## 🐧 Guía Completa: Universidad (Linux / Bash)

> **Nota:** Si tu usuario en la universidad no está en el grupo `docker`, antepone `sudo` a los comandos de Docker.

### 1. Clonar y dar permisos al Wrapper de Gradle
```bash
git clone https://github.com/Dennis290699/prog-distribuida.git
cd prog-distribuida
chmod +x gradlew
```

### 2. Levantar la Base de Datos
```bash
# Iniciar PostgreSQL en segundo plano
docker compose up -d
# (si el equipo usa versión antigua: sudo docker-compose up -d)

# Ver estado y logs
docker compose ps
docker compose logs -f

# Detener contenedores
docker compose down
```

### 3. Levantar Consul (Terminal 1)
```bash
./consul agent -dev
```
* **Consola web de Consul:** http://localhost:8500

### 4. Asegurar Java 21 (si hay varias versiones instaladas)
```bash
# export JAVA_HOME=/ruta/a/jdk-21
# export PATH=$JAVA_HOME/bin:$PATH
```

### 5. Levantar Microservicios en Modo Desarrollo (`quarkusDev`)
```bash
# Terminal 2: app-authors (Puerto 8070 - aplica migraciones base Flyway)
./gradlew :app-authors:quarkusDev

# Terminal 3: app-books (Puerto 8080)
./gradlew :app-books:quarkusDev

# Terminal 4: app-customers (Puerto 8090)
./gradlew :app-customers:quarkusDev
```

### 6. Compilar y Ejecutar Instancias Empaquetadas
```bash
./gradlew build

java -Dquarkus.http.port=8070 -jar app-authors/build/quarkus-app/quarkus-run.jar
java -Dquarkus.http.port=8080 -jar app-books/build/quarkus-app/quarkus-run.jar
java -Dquarkus.http.port=8090 -jar app-customers/build/quarkus-app/quarkus-run.jar
```

### 7. Reverse Proxy en Universidad (Opcional)

#### Caddy (`deployment/proxy-caddy`)
```bash
cd deployment/proxy-caddy
./caddy_linux_amd64 validate --config caddyfile
./caddy_linux_amd64 run --config caddyfile
```

#### Traefik (`deployment/proxy-traefik`)
```bash
cd deployment/proxy-traefik
sudo ./traefik -api.insecure=true
```
* Si Traefik ocupa el puerto `8080`, levanta `app-books` en otro puerto:
```bash
java -Dquarkus.http.port=8081 -jar app-books/build/quarkus-app/quarkus-run.jar
```

---

## 🧪 Pruebas de Endpoints y Consolas Dev UI

### Consolas Dev UI (en modo `quarkusDev`)
* **app-authors:** http://localhost:8070/q/dev/
* **app-books:** http://localhost:8080/q/dev/
* **app-customers:** http://localhost:8090/q/dev/

### A. `app-authors` (Puerto `8070`)
| Endpoint | URL | Comando `curl` |
| :--- | :--- | :--- |
| **Listar autores** | http://localhost:8070/authors | `curl http://localhost:8070/authors` |
| **Autor por ID** | http://localhost:8070/authors/1 | `curl http://localhost:8070/authors/1` |
| **Autores por ISBN** | http://localhost:8070/authors/buscar/978-0134686097 | `curl http://localhost:8070/authors/buscar/978-0134686097` |

### B. `app-books` (Puerto `8080`)
| Endpoint | URL | Comando `curl` |
| :--- | :--- | :--- |
| **Listar libros (con autores vía Stork)** | http://localhost:8080/books | `curl http://localhost:8080/books` |
| **Libro por ISBN** | http://localhost:8080/books/978-0134686097 | `curl http://localhost:8080/books/978-0134686097` |
| **Prueba Stork (`authors-api`)** | http://localhost:8080/books/test | `curl http://localhost:8080/books/test` |

### C. `app-customers` (Puerto `8090`)
| Endpoint | URL | Comando `curl` |
| :--- | :--- | :--- |
| **Listar clientes (con órdenes y libros vía Stork)** | http://localhost:8090/customers | `curl http://localhost:8090/customers` |
| **Cliente por ID** | http://localhost:8090/customers/1 | `curl http://localhost:8090/customers/1` |
| **Listar órdenes de compra** | http://localhost:8090/orders | `curl http://localhost:8090/orders` |
| **Órdenes por cliente** | http://localhost:8090/orders/customer/1 | `curl http://localhost:8090/orders/customer/1` |
| **Prueba Stork (`books-api`)** | http://localhost:8090/customers/test | `curl http://localhost:8090/customers/test` |
| **Health check / Ping** | http://localhost:8090/q/health/live | `curl http://localhost:8090/ping` |

### D. A través del Proxy Caddy (Puerto `9091`)
* http://localhost:9091/app-authors/authors
* http://localhost:9091/app-books/books
* http://localhost:9091/app-customers/customers
