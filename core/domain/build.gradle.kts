plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.hilt)
}

android {
    namespace = "dev.blakeharris.domain"
    testFixtures { enable = true }
}

dependencies {
    api(project(":core:model"))

    implementation(project(":core:common"))
    implementation(project(":core:data"))

    testImplementation(testFixtures(project(":core:common")))
    testImplementation(testFixtures(project(":core:data")))
    testImplementation(testFixtures(project(":core:model")))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.test.parameter.injector)
    testImplementation(libs.turbine)

    testFixturesImplementation(libs.kotlinx.coroutines.test)
}
