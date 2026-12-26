import ru.pavlig43.peshehod.buildlogic.androidMainDependencies
import ru.pavlig43.peshehod.buildlogic.commonMainDependencies
import ru.pavlig43.peshehod.buildlogic.iosMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
}

commonMainDependencies {
    implementation(libs.supabase.auth)
    implementation(libs.supabase.compose.auth)
    implementation(libs.supabase.functions)
    implementation(libs.supabase.storage)
    implementation(libs.supabase.postgrest)
}
androidMainDependencies {
    implementation(libs.ktor.client.okhttp)
    implementation(libs.vkIdSdk)
}
iosMainDependencies {
    implementation(libs.ktor.client.darwin)
}

kotlin {
    android {
        withHostTestBuilder {}.configure {}
    }
    sourceSets.named("androidHostTest") {
        dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
