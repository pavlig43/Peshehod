import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
    alias(libs.plugins.pavlig43.decompose)
    alias(libs.plugins.pavlig43.serialization)
    alias(libs.plugins.metro)
    alias(libs.plugins.buildkonfig)
}

kotlin.targets.withType<KotlinNativeTarget>().configureEach {
    binaries.framework {
        baseName = "Shared"
        isStatic = true
    }
}

commonMainDependencies {
    implementation(projects.theme)
    implementation(projects.feature.auth)
    implementation(projects.data.database)
    implementation(projects.data.network)
    implementation(libs.supabase.auth)
    api(libs.supabase.compose.auth)
    implementation(projects.utils)
}

buildkonfig {
    packageName = "ru.pavlig43.peshehod.composeapp"

    defaultConfigs {
        val key = providers.gradleProperty("API_KEY").get()
        require(key.matches(Regex("sb_publishable_[A-Za-z0-9_-]+"))) { "API_KEY must be a publishable key." }
        buildConfigField(STRING, "API_URL", providers.gradleProperty("API_URL").get())
        buildConfigField(STRING, "API_KEY", key)
    }

    // Android supplies NetworkConfig from the selected application variant.
    targetConfigs {
        create("android") {
            buildConfigField(STRING, "API_URL", "")
            buildConfigField(STRING, "API_KEY", "")
        }
    }
}
