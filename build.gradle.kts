plugins {
    id("java")
    id("application")
}

group = "se.chasacademy.fjax26.sundsvall"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}


val mockitoAgent: Configuration = configurations.create("mockitoAgent")


dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.mockito.jupiter)

    "mockitoAgent"(libs.mockito) {
        isTransitive = false
    }

    // Jackson Databind (kärnan för JSON-mappning)
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.2")

    // Stöd för Java 8+ Date & Time (LocalDateTime, etc.)
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")

}

application {
    mainClass.set("se.chasacademy.fjax26.sundsvall.Main")
}

tasks.test {
    useJUnitPlatform()

    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("-javaagent:${mockitoAgent.asPath}")
    })

    doLast {
        println("Tests successfully completed")
    }
}

tasks.build {
    doLast {
        println("Build successfully completed")
    }
}

tasks.run {
    dependsOn(tasks.test)
}