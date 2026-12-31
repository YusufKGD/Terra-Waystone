import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

group = "com.terramonic.waystones"
version = "1.0.0"

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.nova)
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.xenondevs.xyz/releases/")
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

dependencies {
    implementation(libs.nova)
    compileOnly("maven.modrinth:nova-simple-upgrades:1.13.0-alpha.1")
}

addon {
    name = "TerraWaystones"
    version = project.version.toString()
    main = "com.terramonic.waystones.TerraWaystonesAddon"
    authors = listOf("YusufKGD")
    description = "Waystones teleportation addon for Nova"
    prefix = "TerraWaystones"
    dependency("Simple_Upgrades", required = false)
    dependency("Machines", required = false)

    val outDir = project.findProperty("outDir")
    if (outDir is String)
        destination.set(File(outDir))
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        optIn.addAll(
            "xyz.xenondevs.invui.ExperimentalReactiveApi",
            "xyz.xenondevs.invui.dsl.ExperimentalDslApi"
        )
    }
}

tasks {
    withType<KotlinCompile> {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_25
        }
    }

    named<ProcessResources>("processResources") {
        into("META-INF") {
            from(rootProject.file("LICENSE"), rootProject.file("THIRD_PARTY_LICENSES.md"))
        }
    }
}

afterEvaluate {
    tasks.getByName<Jar>("jar") {
        archiveClassifier = ""
    }
}
