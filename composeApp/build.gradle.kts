import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.pavlig43.decompose)
    alias(libs.plugins.pavlig43.serialization)
    alias(libs.plugins.metro)
    alias(libs.plugins.buildkonfig)
}

commonMainDependencies {
    implementation(projects.theme)
    implementation(projects.feature.auth)
    implementation(projects.data.database)
    implementation(projects.data.network)
    implementation(libs.supabase.auth)
    api(libs.supabase.compose.auth)
}
buildkonfig {
    packageName = "ru.pavlig43.peshehod.composeapp"

    defaultConfigs {
        buildConfigField(STRING, "API_URL", providers.gradleProperty("API_URL").get())
        buildConfigField(STRING, "API_KEY", providers.gradleProperty("API_KEY").get())
    }
}
