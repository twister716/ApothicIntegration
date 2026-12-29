import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev") version "2.0.148"
}

val modId = sc.properties["mod.id"]

version = "${sc.properties["mod.version"]}+${sc.current.version}"
group = sc.properties["mod.group"]
base.archivesName = "$modId-neoforge"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

repositories {
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://maven.shadowsoffire.dev/releases", "Shadows", "dev.shadowsoffire")
    strictMaven("https://maven.blamejared.com", "BlameJared", "vazkii.patchouli", "mezz.jei", "net.mezzdev.config")
    strictMaven("https://maven.theillusivec4.top", "TheIllusiveC4", "top.theillusivec4.curios")
}

val localRuntime: Configuration by configurations.creating

configurations.runtimeClasspath {
    extendsFrom(localRuntime)
}

dependencies {
    implementation(sc.properties["deps.apotheosis"])
    implementation(sc.properties["deps.placebo"])
    implementation(sc.properties["deps.apothic_attributes"])
    sc.properties["dev.mods"].split(',').forEach { localRuntime(it.trim()) }
}

val accessTransformer = rootProject.file("src/main/accesstransformers/${sc.current.version.substringBeforeLast('.')}.cfg")
val runDirectory = if (sc.current.version == "1.21.1") "run" else "run/${sc.current.version}"

neoForge {
    version = sc.properties["deps.neo_loader"]
    if (accessTransformer.exists()) accessTransformers.from(accessTransformer)

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        configureEach {
            loggingConfigFile = rootProject.file("gradle/log4j2-dev.xml")
        }

        register("client") {
            ideName = "Client ${sc.current.project}"
            gameDirectory = rootProject.file(runDirectory)
            client()
        }

        register("server") {
            ideName = "Server ${sc.current.project}"
            gameDirectory = rootProject.file("$runDirectory/server")
            server()
            programArgument("--nogui")
        }
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", modId)
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("authors", sc.properties["mod.authors"])
            register("description", sc.properties["mod.description"])
            register("license", sc.properties["mod.license"])
            register("minecraft", sc.properties["mod.mc_compat"])
            register("loader", sc.properties["mod.loader_compat"])
            register("homepage", sc.properties["mod.homepage"])
            register("issues", sc.properties["mod.issues"])
            register("apotheosis", sc.properties["mod.apotheosis_compat"])
        }

        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }

        if (accessTransformer.exists()) {
            from(accessTransformer) {
                into("META-INF")
                rename { "accesstransformer.cfg" }
            }
        }

        exclude("fabric.mod.json", "META-INF/mods.toml")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    withType<Jar> {
        inputs.property("mod_id", modId)
        from("../../LICENSE") { rename("LICENSE", "LICENSE_$modId") }
        from("../../COPYING") { rename("COPYING", "COPYING_$modId") }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", sc.properties["mod.version"])
        from(jar.flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}
