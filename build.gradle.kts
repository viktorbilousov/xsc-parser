plugins {
    kotlin("jvm") version "2.2.21"
    `java-library`
    `maven-publish`
}

group = "com.systema.kotlin"
version = "1.0.3-SNAPSHOT"

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
repositories {
    mavenCentral()
    mavenLocal()
    gradlePluginPortal()
}

dependencies {
    implementation("org.vib:logs-processing:1.3.0-SNAPSHOT")
    implementation("org.vib:sml-parser:1.2.0-SNAPSHOT")
    implementation("org.vib:sml:2.0.0-SNAPSHOT")
    implementation("com.systema.kotlin:xsc:1.3.0-SNAPSHOT")
    implementation("org.vib:toolbox:1.4-SNAPSHOT")


    implementation("org.slf4j:slf4j-api:2.0.13")
    implementation("com.google.code.gson:gson:2.10.1")



    testImplementation(kotlin("test"))
    testImplementation("io.kotest:kotest-assertions-core-jvm:5.8.0")
    testImplementation("io.kotest:kotest-property-jvm:5.8.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")
    testImplementation("org.apache.logging.log4j:log4j-core:2.25.4")
    testImplementation("org.apache.logging.log4j:log4j-slf4j2-impl:2.23.1")
    implementation(kotlin("stdlib-jdk8"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(11)
}

java {
    withJavadocJar()
    withSourcesJar()
}


