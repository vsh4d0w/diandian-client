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

rootProject.name = "DiandianBookkeeping"

include(":app")

// core modules
include(":core:core-common")
include(":core:core-model")
include(":core:core-ui")
include(":core:core-database")
include(":core:core-network")
include(":core:core-data")

// feature modules
include(":feature:feature-home")
include(":feature:feature-bill")
include(":feature:feature-statistics")
include(":feature:feature-account")
include(":feature:feature-category")
include(":feature:feature-settings")
include(":feature:feature-search")
include(":feature:feature-sync")
include(":feature:feature-auth")
include(":feature:feature-asset")
include(":feature:feature-entity")
include(":feature:feature-insight")
