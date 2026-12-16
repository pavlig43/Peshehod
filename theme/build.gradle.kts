import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
    alias(libs.plugins.pavlig43.kmp.compose)
}

commonMainDependencies {
    api(libs.compose.components.resources)
}

compose.resources {
    publicResClass = true
}
