plugins {
    java
}

group = "net.swofty"
version = "3.0"

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

dependencies {
    implementation(project(":type.skyblockgeneric"))
    implementation(project(":type.generic"))
    implementation(project(":commons"))
    implementation(project(":proxy.api"))
    compileOnly(libs.minestom) {
        exclude(group = "org.jboss.shrinkwrap.resolver", module = "shrinkwrap-resolver-depchain")
    }
    testImplementation(libs.minestom) {
        exclude(group = "org.jboss.shrinkwrap.resolver", module = "shrinkwrap-resolver-depchain")
    }
    implementation(libs.tinylog.api)
    implementation(libs.tinylog.impl)
}

// Skills, collections and shards are loaded relative to the working directory, as on a server.
val testServer = tasks.register<Sync>("testServer") {
    into(layout.buildDirectory.dir("test-server"))
    listOf("configuration/skyblock", "run/configuration/skyblock").forEach { folder ->
        into(folder) { from(rootProject.file("configuration/skyblock")) }
    }
}

tasks.test {
    dependsOn(testServer)
    workingDir = layout.buildDirectory.dir("test-server/run").get().asFile
}
