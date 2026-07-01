pluginManagement {
    repositories {
        google()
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

rootProject.name = "CleanMax"

include(":app")
include(":core")
include(":feature-analyzer")
include(":feature-cleaner")
include(":feature-duplicate")
include(":feature-squeezer")
include(":feature-scheduler")
include(":feature-devtools")
