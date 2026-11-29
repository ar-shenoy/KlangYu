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

rootProject.name = "Klangyu"

include(":app")
include(":core:model")
include(":core:common")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:testing")
include(":feature:onboarding")
include(":feature:home")
include(":feature:library")
include(":feature:player")
include(":feature:queue")
include(":feature:playlist")
include(":feature:search")
include(":feature:smart")
include(":feature:lyrics")
include(":feature:insights")
include(":feature:settings")
include(":feature:pro")
include(":feature:support")
include(":audio:engine")
include(":audio:analysis")
include(":audio:ml")
include(":billing")
