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

repositories {
    maven("https://jitpack.io")
    maven("https://s01.oss.sonatype.org/content/repositories/snapshots/")
    maven("https://repo.viaversion.com")
}

dependencies {
    implementation(project(":commons"))
    implementation(project(":dungeons"))
    implementation(project(":packer"))
    implementation(project(":proxy.api"))
    implementation(project(":type.generic"))
    implementation(libs.mongodb.bson)
    implementation(libs.mongodb.driver.sync)
    implementation(libs.jedis)
    implementation(libs.tinylog.api)
    implementation(libs.tinylog.impl)
    implementation(libs.minestom) {
        exclude(group = "org.jboss.shrinkwrap.resolver", module = "shrinkwrap-resolver-depchain")
    }
    implementation(libs.polar)
    implementation(libs.fastutil)
    implementation(libs.snakeyaml)
    implementation(libs.kotlin.stdlib)
}

tasks.processResources {
    from(rootProject.file("configuration/skyblock/Minestom.fairysouls.yml"))
    from(rootProject.file("configuration/skyblock/Minestom.regions.yml"))
    from(rootProject.file("configuration/skyblock/Minestom.crystals.yml"))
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
    useJUnitPlatform { excludeTags("simulation") }
}

// Runs with the server's own configuration, which is loaded relative to the working directory.
tasks.register<Test>("simulationTest") {
    group = "verification"
    description = "Fights slayer bosses with whole player profiles and prints how long it takes."
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    workingDir = rootProject.projectDir
    useJUnitPlatform { includeTags("simulation") }
    testLogging.showStandardStreams = true
    outputs.upToDateWhen { false }
}
