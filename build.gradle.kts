plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)
}

group = "com.dnyzhnyk"
version = "1.0.0-SNAPSHOT"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.logback.classic)
    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.auth)
    implementation(ktorLibs.server.netty)
    implementation(ktorLibs.server.auth.jwt)
    implementation(ktorLibs.server.resources)
    implementation(ktorLibs.server.callLogging)
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.serialization.kotlinx.json)
    implementation("software.amazon.awssdk:s3:2.20.162")
    implementation("org.jetbrains.exposed:exposed-java-time:0.47.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.47.0")
    implementation("org.jetbrains.exposed:exposed-core:0.47.0")
    implementation("org.jetbrains.exposed:exposed-dao:0.47.0")
    implementation("org.jetbrains.exposed:exposed-json:0.47.0")
    implementation("org.postgresql:postgresql:42.7.2")
    implementation("com.google.firebase:firebase-admin:9.2.0")
    implementation("com.auth0:jwks-rsa:0.22.1")
    implementation("com.zaxxer:HikariCP:5.1.0")
    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
}