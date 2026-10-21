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

}

application {
    mainClass.set("se.chasacademy.fjax26.sundsvall.BorrowBook")
}

tasks.test {
    useJUnitPlatform()

    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("-javaagent:${mockitoAgent.asPath}")
    })
}