plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

javafx {
    version = "25";
    modules("javafx.controls","javafx.fxml","javafx.media")
}

dependencies {
    implementation("uk.co.caprica:vlcj:4.8.3")
    implementation("net.jthink:jaudiotagger:3.0.1")
}

application {
    mainClass.set("jmp.Main")
}