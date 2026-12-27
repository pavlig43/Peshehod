import ru.pavlig43.peshehod.buildlogic.commonMainDependencies

plugins {
    alias(libs.plugins.pavlig43.kmp.library)
}

commonMainDependencies {
    api(libs.datastore.core)
    api(libs.datastore.preferences)
}
