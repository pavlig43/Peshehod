import com.android.build.api.variant.BuildConfigField

plugins {
    alias(libs.plugins.pavlig43.androidapp)
    alias(libs.plugins.metro)
}


android {
    testBuildType = "local"
    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val vkClientId = providers.gradleProperty("VK_CLIENT_ID").get()
        val vkClientSecret = providers.gradleProperty("VK_CLIENT_SECRET").get()

        manifestPlaceholders["VKIDClientID"] = vkClientId
        manifestPlaceholders["VKIDClientSecret"] = vkClientSecret
        manifestPlaceholders["VKIDRedirectHost"] = "vk.ru"
        manifestPlaceholders["VKIDRedirectScheme"] = "vk$vkClientId"
    }
    buildFeatures.buildConfig = true
    buildTypes {
        create("local") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".local"
            versionNameSuffix = "-local"
            matchingFallbacks += "debug"
        }
    }
}

val localKey = providers.fileContents(rootProject.layout.projectDirectory.file("supabase/.temp/publishable-key"))
    .asText.orElse("").map { it.trim() }

androidComponents.onVariants { variant ->
    val fields = checkNotNull(variant.buildConfigFields)
    val (url, key) = when (variant.buildType) {
        "local" -> providers.gradleProperty("LOCAL_API_URL") to localKey
        "debug" -> providers.gradleProperty("DEBUG_API_URL") to providers.gradleProperty("DEBUG_API_KEY")
        "release" -> providers.gradleProperty("RELEASE_API_URL") to providers.gradleProperty("RELEASE_API_KEY")
        else -> error("Unknown build type: ${variant.buildType}")
    }
    val local = variant.buildType == "local"
    fields.put(
        "API_URL",
        url.orElse("").map {
            if (local) {
                require(it.matches(Regex("http://127[.]0[.]0[.]1:[0-9]+"))) {
                    "Set LOCAL_API_URL to the local Supabase origin on 127.0.0.1."
                }
            } else {
                require(it.matches(Regex("https://[a-zA-Z0-9.-]+(:[0-9]+)?"))) {
                    "Set an HTTPS Supabase origin in DEBUG_API_URL or RELEASE_API_URL."
                }
            }
            BuildConfigField("String", "\"$it\"", null)
        },
    )
    fields.put(
        "API_KEY",
        key.orElse("").map {
            require(it.matches(Regex("sb_publishable_[A-Za-z0-9_-]+"))) {
                if (local) {
                    "Run start-local.ps1 first."
                } else {
                    "Set a Supabase publishable key (RELEASE_API_KEY for release)."
                }
            }
            BuildConfigField("String", "\"$it\"", null)
        },
    )
    val googleClientId = providers.gradleProperty("GOOGLE_WEB_CLIENT_ID").orNull.orEmpty()
    require(
        googleClientId.isEmpty() || googleClientId.matches(Regex("[a-zA-Z0-9-]+[.]apps[.]googleusercontent[.]com")),
    ) {
        "GOOGLE_WEB_CLIENT_ID must be a public OAuth web client ID."
    }
    fields.put("GOOGLE_WEB_CLIENT_ID", BuildConfigField("String", "\"$googleClientId\"", null))
}


dependencies {
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.uiautomator)
    implementation(libs.decompose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(projects.composeApp)
    implementation(projects.data.network)
    implementation(libs.supabase.auth)
    implementation(libs.vkIdSdk)
}

tasks.matching { it.name == "generateLocalBuildConfig" }.configureEach {
    mustRunAfter(":prepareAuthTests")
}
