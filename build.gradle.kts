import dev.detekt.gradle.extensions.DetektExtension

buildscript {
    dependencies {
        classpath(platform(libs.classpath.netty.bom))
        constraints {
            libs.bundles.classpath.floors.get().forEach { classpath(it) }
            classpath(libs.guava)
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.fb.crashlytics) apply false
    alias(libs.plugins.firebase.distribution) apply false
    alias(libs.plugins.paparazzi) apply false
}

/**
 * detekt skips type-resolution rules silently, so each per-compilation task has to run.
 * Read by name, so no other task is created: AGP's Compose Preview task refuses creation beside
 * Paparazzi, which leaves Android resources out of unit tests.
 */
fun Project.detektCompilationTaskNames(): Provider<List<String>> =
    provider {
        tasks.names.filter { name ->
            name.startsWith("detekt") &&
                name != "detekt" &&
                !name.startsWith("detektBaseline") &&
                !name.startsWith("detektGenerateConfig")
        }
    }

subprojects {
    // Per subproject: detekt derives type-resolution tasks from Kotlin compilations, and the root has none.
    apply(plugin = "dev.detekt")

    tasks.named("detekt") {
        dependsOn(detektCompilationTaskNames())
    }

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        allRules = false
        config.setFrom(rootProject.files("config/detekt/detekt.yml"))
        baseline = rootProject.file("config/detekt/baseline.xml")
        parallel = true
        autoCorrect = true
    }

    dependencies {
        add("detektPlugins", rootProject.libs.detekt.compose)
    }
}
