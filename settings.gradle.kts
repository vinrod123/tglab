pluginManagement {
    includeBuild("build-logic")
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

rootProject.name = "TgLab"
include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:ui")
include(":core:network")
include(":core:testing")
include(":feature:home:domain")
include(":feature:home:data")
include(":feature:home:presentation")
include(":feature:teamdetail:domain")
include(":feature:teamdetail:data")
include(":feature:teamdetail:presentation")
include(":feature:players:domain")
include(":feature:players:data")
include(":feature:players:presentation")
