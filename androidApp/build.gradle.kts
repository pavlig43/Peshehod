plugins {
    alias(libs.plugins.pavlig43.androidapp)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.decompose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
}
