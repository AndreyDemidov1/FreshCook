import java.util.Properties

plugins {
    alias(libs.plugins.kover)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
}


// Локальная конфигурация клиента. Секреты backend сюда не добавлять.
val freshCookLocalProperties = Properties().apply {
    val config = rootProject.file("local.properties")
    if (config.isFile) config.inputStream().use { load(it) }
}
fun clientConfig(property: String, environment: String): String =
    providers.environmentVariable(environment).orNull ?: freshCookLocalProperties.getProperty(property, "")

val releaseKeyStore = providers.environmentVariable("FRESHCOOK_RELEASE_KEYSTORE").orNull
val releasePassword = providers.environmentVariable("FRESHCOOK_RELEASE_PASSWORD").orNull

fun quoteForBuildConfig(value: String): String = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""


android {
    namespace = "com.example.freshcook"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }

    defaultConfig {
        applicationId = "com.example.freshcook"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "FRESHCOOK_SUPABASE_URL", quoteForBuildConfig(
            clientConfig("freshcook.supabase.url", "FRESHCOOK_SUPABASE_URL")))
        buildConfigField("String", "FRESHCOOK_SUPABASE_PUBLISHABLE_KEY", quoteForBuildConfig(
            clientConfig("freshcook.supabase.publishableKey", "FRESHCOOK_SUPABASE_PUBLISHABLE_KEY")))

        testInstrumentationRunner = "com.example.freshcook.FreshCookTestRunner"
    }

    signingConfigs {
        if (!releaseKeyStore.isNullOrBlank()) {
            create("release") {
                storeFile = rootProject.file(releaseKeyStore)
                storePassword = requireNotNull(releasePassword) { "Missing release password" }
                keyAlias = "freshcook"
                keyPassword = releasePassword
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("release")?.let { signingConfig = it }
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/LICENSE.md"
            excludes += "/META-INF/LICENSE-notice.md"
            excludes += "/META-INF/LICENSE"
            excludes += "/META-INF/NOTICE"
            excludes += "/META-INF/NOTICE.md"
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.window.size) // Библиотека для адаптива
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.mockk.jvm)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.hilt.android.testing)
    add("kspAndroidTest", libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.lifecycle.viewmodel.compose)

    // Tests
    testImplementation(libs.mockwebserver3)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.mockk.android) {
        exclude(group = "org.junit.jupiter")
    }

    // Библиотека для иконок
    implementation(libs.androidx.compose.material.icons.core)

    // Room 3 + SQLite driver, DataStore settings
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.sqlite.bundled)
    implementation(libs.androidx.datastore.preferences)
    ksp(libs.androidx.room.compiler)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Retorofit
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp.logging.interceptor)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Библиотеки для работы с CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.exifinterface)

    // Core Library Desugaring to support java.time on older Android versions
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // Проверка локальных репозиториев и БД на устройстве
    androidTestImplementation(libs.kotlinx.coroutines.test)

    // Подключение модуля domain
    implementation(project(":domain"))
}

// Schemas are versioned for future Room migrations.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
