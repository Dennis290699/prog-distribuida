import org.gradle.kotlin.dsl.implementation

plugins {
    id("java")
    id("io.quarkus") version "3.40.1.1"
    id("io.freefair.lombok") version "9.8.3"
}

group = "com.programacion.distribuida"
version = "unspecified"

repositories {
    mavenCentral()
}
val quarkusVersion = "3.40.1.1"
dependencies {
    implementation(enforcedPlatform("io.quarkus.platform:quarkus-bom:$quarkusVersion"))
    //CDI
    implementation("io.quarkus:quarkus-arc")
    //DI
    implementation("io.quarkus:quarkus-rest")
    //JSON B
    implementation("io.quarkus:quarkus-rest-jsonb")

    implementation("io.quarkus:quarkus-vertx")

    // Hibernate ORM con Panache
    implementation("io.quarkus:quarkus-hibernate-orm-panache")
    implementation("io.quarkus:quarkus-hibernate-orm")

    // JDBC Driver PostgreSQL
    implementation("io.quarkus:quarkus-jdbc-postgresql")

    //Control de cambios DB
    implementation("io.quarkus:quarkus-flyway")
    runtimeOnly("org.flywaydb:flyway-database-postgresql:13.12.2")

    // Service Client
    implementation("io.smallrye.reactive:smallrye-mutiny-vertx-consul-client")
    implementation("io.quarkus:quarkus-smallrye-health")
}
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}