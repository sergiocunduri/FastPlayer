pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FastPlayer"

include(":app")
include(":benchmark")
include(":core:navigation")
include(":core:ui")
include(":domain")
include(":data")
include(":player")
include(":feature:playback")
include(":feature:provider")
include(":feature:settings")
include(":feature:live")
include(":feature:catalog")
include(":feature:system")
include(":feature:stremio")
