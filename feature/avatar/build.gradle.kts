import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.pavlig43.decompose)
    alias(libs.plugins.metro)
}

commonMainDependencies {
    implementation(projects.theme)
    implementation(libs.filekit.core)
    implementation(libs.filekit.dialogs.compose)
    implementation(libs.coil.compose)
    implementation(projects.utils)
    implementation(projects.data.database)
}
