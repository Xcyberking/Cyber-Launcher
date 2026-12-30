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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CyberOSLauncher"

include(":app")
include(":launcher-core")
include(":launcher-themes")
include(":launcher-icons")
include(":launcher-fonts")
include(":launcher-wallpapers")
include(":launcher-widgets")
include(":launcher-gestures")
include(":launcher-backup")
include(":launcher-home")
include(":launcher-settings")
