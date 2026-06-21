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

rootProject.name = "EmotionDiary"
include(":app")
include(":core:model")
include(":core:style")
include(":core:ui")
include(":data:database")
include(":data:repository")
include(":feature:home")
include(":feature:edit")
include(":feature:diaryScroll")
include(":feature:summary")
include(":feature:setting")
include(":data:network")
