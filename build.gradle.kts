plugins {
    id("java")
    id("application")
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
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
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    runtimeOnly("org.postgresql:postgresql")
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.mockito.jupiter)

    "mockitoAgent"(libs.mockito) {
        isTransitive = false
    }

    implementation(libs.jackson.databind)
    implementation(libs.jackson.jsr310)

}

application {
    mainClass.set("se.chasacademy.fjax26.sundsvall.BorrowBookApplication")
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