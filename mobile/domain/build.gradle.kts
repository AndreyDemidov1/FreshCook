plugins {
    alias(libs.plugins.kover)
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
    testImplementation(libs.mockk.jvm)
}

tasks.test {
    useJUnit()
}
