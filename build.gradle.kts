// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

buildscript {
    dependencies {
        classpath("com.squareup:javapoet:${libs.versions.javapoet.get()}")
    }
}

allprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "com.squareup" && requested.name == "javapoet") {
                useVersion(libs.versions.javapoet.get())
                because("Hilt requires Javapoet 1.13.0 or higher for ClassName.canonicalName()")
            }
        }
    }
}