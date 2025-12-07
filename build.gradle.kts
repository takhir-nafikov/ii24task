plugins {
    kotlin("jvm") version "2.2.20"
}

group = "org.ufku"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.logging)
    implementation(libs.mcp.kotlin.server)
    implementation(libs.mcp.kotlin.client)
    implementation(dependencies.platform(libs.ktor.bom))
    implementation(libs.ktor.server.cio)
    implementation(libs.dotenv)
    implementation(libs.zai)
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(23)
}