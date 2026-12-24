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
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
        }
    }
}

rootProject.name = "Life"
include(":app")
include(":core")
include(":storage")
include(":socialgraph")
include(":lifeui")
include(":presentation")
include(":background")
include(":lifecore")
include(":calendar")
include(":vsc")
include(":dayoverview")
include(":alarm")
include(":transactions")
include(":quiz")
include(":todos")
include(":menu")
include(":streak")
include(":map")
include(":person")
include(":wrapped")
