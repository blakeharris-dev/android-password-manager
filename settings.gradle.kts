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
    includeBuild("build-logic")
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

rootProject.name = "Password Manager"
include(":app")
include(":core:database")
include(":core:common")
include(":core:model")
include(":core:data")
include(":core:designsystem")
include(":core:datastore")
include(":core:logging")
include(":core:analytics")
include(":core:testing")
include(":core:crypto")
include(":core:domain")
include(":feature:credential")
include(":feature:home")
include(":feature:permissions")
