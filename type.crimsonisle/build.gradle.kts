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
    implementation(libs.joml)
}

val testConfiguration by tasks.registering(Copy::class) {
    from(rootDir.resolve("configuration/skyblock")) {
        include("shards.yml", "bestiary.yml", "items/kuudra.yml", "items/crimson_faction_shop.yml", "levels/*.yml", "collections/*.yml")
    }
    into(layout.buildDirectory.dir("tmp/test/configuration/skyblock"))
}

tasks.test {
    // The shards are read from the working directory, into which the settings loader also writes.
    dependsOn(testConfiguration)
    workingDir = temporaryDir
}
