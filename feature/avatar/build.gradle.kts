import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.metro)
}

commonMainDependencies {
    implementation(projects.theme)
    api(libs.filekit.core)
    implementation(libs.coil.compose)
    implementation(projects.data.database)
    implementation(projects.data.network)
    implementation(libs.workmanager)
}
