import io.ktor.plugin.OpenApiPreview
import org.gradle.kotlin.dsl.implementation

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    application
    kotlin("plugin.serialization") version "2.2.20"

}
ktor {
    @OptIn(OpenApiPreview::class)
    openApi {
        title = "OpenAPI example"
        version = "2.1"
        summary = "This is a sample API"
        description = "This is a longer description"
        termsOfService = "https://example.com/terms/"
        contact = "contact@example.com"
        license = "Apache/1.0"

        // Location of the generated specification (defaults to openapi/generated.json)
        target = project.layout.buildDirectory.file("/openapi/open-api.json")
    }
}

group = "de.thm.mni.tuthor"
version = "1.0.0"
application {
    mainClass.set("de.thm.mni.tuthor.ApplicationKt")
    
    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

dependencies {
    implementation(projects.shared)
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    implementation("io.ktor:ktor-server-content-negotiation:3.3.1")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$3.3.1")
    implementation("io.ktor:ktor-server-swagger:3.3.1")
    implementation("io.ktor:ktor-server-openapi:3.3.1")
    implementation("io.ktor:ktor-server-cors:3.3.1")
    implementation("io.swagger.codegen.v3:swagger-codegen-generators:1.0.36")
    implementation("io.ktor:ktor-server-host-common:3.3.1")
    implementation("io.ktor:ktor-server-status-pages:3.3.1")
    implementation("org.jetbrains.exposed:exposed-kotlin-datetime:1.0.0-rc-3")


    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.dao)
    implementation(libs.postgresql)
    implementation(libs.exposed.kotlin.datetime)




}
repositories {
    mavenCentral()
}
