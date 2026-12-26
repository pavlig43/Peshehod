import java.net.URI

rootProject.name = "Peshehod"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("io.github.ben-manes.versions") version "0.67.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = URI("https://nexus-external.vkteam.ru/repository/maven/")
        }
    }
}

include(":androidApp")
include(":data:database")
include(":data:datastore")
include(":composeApp")
include(":theme")
include(":feature:auth")
include(":utils")
include(":localization-rules")
include(":architecture-rules")
include(":data:network")
include(":feature:main")
include(":feature:avatar")
include(":feature:profile:main")
include(":feature:profile")
