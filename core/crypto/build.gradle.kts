plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.hilt)
}

android {
    namespace = "dev.blakeharris.crypto"
}

dependencies {
    implementation(libs.tink.android)

    testImplementation(libs.test.parameter.injector)
}
