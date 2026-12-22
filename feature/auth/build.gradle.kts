import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.pavlig43.decompose)
    alias(libs.plugins.metro)
    alias(libs.plugins.pavlig43.serialization)
}

commonMainDependencies {
    implementation(projects.data.network)
    implementation(projects.theme)
    implementation(projects.utils)
    implementation(libs.supabase.auth)
    implementation(libs.supabase.functions)
    api(libs.supabase.compose.auth)
}
