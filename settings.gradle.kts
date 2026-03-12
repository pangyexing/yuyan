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

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "yuyan"

include(":app")
include(":core:model")
include(":core:common")
include(":core:data")
include(":core:database")
include(":core:network")
include(":core:ai")
include(":core:ocr")
include(":core:ui")
include(":feature:library")
include(":feature:reading")
include(":feature:chat")
include(":feature:summary")
include(":feature:knowledge")
