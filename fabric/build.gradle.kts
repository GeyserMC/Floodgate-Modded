architectury {
    platformSetupLoomIde()
    fabric()
}

// Used to extend runtime/compile classpaths
val common = configurations.create("common")
// Needed to read mixin config in the runServer task, and for the architectury transformer
// (e.g. the @ExpectPlatform annotation)
val developmentFabric: Configuration = configurations.getByName("developmentFabric")
// Our custom transitive include configuration
val includeTransitive: Configuration = configurations.getByName("includeTransitive")

configurations {
    compileClasspath.get().extendsFrom(configurations["common"])
    runtimeClasspath.get().extendsFrom(configurations["common"])
    developmentFabric.extendsFrom(configurations["common"])
}

dependencies {
    implementation(libs.fabric.loader)
    api(libs.fabric.api)
    // "namedElements" configuration should be used to depend on different loom projects
    common(project(":mod")) { isTransitive = false }
    // Bundle transformed classes of the common module for production mod jar
    shadow(project(path = ":mod", configuration = "transformProductionFabric")) {
        isTransitive = false
    }

    includeTransitive(libs.floodgate.core)
    implementation(libs.floodgate.core)
    implementation(libs.guice)

    implementation(libs.cloud.fabric)
    include(libs.cloud.fabric)

    implementation(libs.mini.cloud.minecraft.modded)
    include(libs.mini.cloud.minecraft.modded)
}

tasks {
    named<Jar>("mergeShadowAndJarJar") {
        from (
            zipTree( shadowJar.map { it.outputs.files.singleFile } ).matching {
                exclude("fabric.mod.json")
                exclude("LICENSE")
            },
            zipTree( jar.map { it.outputs.files.singleFile } ).matching {
                include("META-INF/jars/**")
                include("fabric.mod.json")
                include("LICENSE")
            }
        )
        archiveBaseName.set("floodgate-fabric")
    }

    modrinth {
        loaders.add("fabric")
    }
}
