import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.pavlig43.decompose)
    alias(libs.plugins.pavlig43.serialization)
    alias(libs.plugins.metro)
}

commonMainDependencies {
    api(projects.feature.profile.main)
    implementation(projects.data.network)
    implementation(projects.theme)
    implementation(projects.utils)
}

kotlin {
    android {
        withHostTestBuilder {}.configure {}
    }
    sourceSets.named("androidHostTest") {
        dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
