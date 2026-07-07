pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "AgencyOS"

// App module
include(":app")

// Core modules
include(":core:common")
include(":core:security")
include(":core:ui")
include(":core:database")
include(":core:sync")
include(":core:preferences")
include(":core:files")

// Feature modules
include(":features:auth")
include(":features:company")
include(":features:crm")
include(":features:project")
include(":features:finance")
include(":features:vault")

// Desktop module
include(":desktop")
