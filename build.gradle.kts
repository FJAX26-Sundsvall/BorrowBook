plugins {
    id("java")
    id("application")
}

group = "se.chasacademy.fjax26.sundsvall"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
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

tasks.test {
    useJUnitPlatform()

    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("-javaagent:${mockitoAgent.asPath}")
    })
}