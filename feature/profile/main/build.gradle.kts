import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.pavlig43.decompose)
    alias(libs.plugins.pavlig43.serialization)
    alias(libs.plugins.metro)
}

commonMainDependencies {
    implementation(projects.data.database)
    api(projects.data.datastore)
    api(projects.feature.avatar)
    implementation(projects.theme)
    implementation(projects.utils)
    implementation(libs.filekit.dialogs.compose)
}

