pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SimpleScheduler"

// app module
include(":app")


// core modules
include(":core:common")
include(":core:database")
include(":core:network")
include(":core:build-config:api")
include(":core:build-config:impl")


// feature modules
include(":feature:search:api")
include(":feature:search:impl")

include(":feature:favorites:api")
include(":feature:favorites:impl")
include(":core:navigation")
include(":core:di")
