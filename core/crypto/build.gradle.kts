plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.blakeharris.crypto"
    testFixtures { enable = true }
}

dependencies {
    implementation(project(":core:model"))

    implementation(libs.tink.android)
    implementation(libs.kotlinx.serialization.json)

    testFixturesApi(project(":core:model"))

    testImplementation(testFixtures(project(":core:model")))
    testImplementation(libs.test.parameter.injector)
}
