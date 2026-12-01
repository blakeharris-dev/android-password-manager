plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.hilt)
}

android {
    namespace = "dev.blakeharris.data"
}

dependencies {
    api(project(":core:model"))

    implementation(project(":core:crypto"))
    implementation(project(":core:database"))

    testImplementation(testFixtures(project(":core:crypto")))
    testImplementation(testFixtures(project(":core:database")))
    testImplementation(testFixtures(project(":core:model")))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
