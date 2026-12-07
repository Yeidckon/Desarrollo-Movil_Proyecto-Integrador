import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// ---------------------------------------------------------------------------
// Secretos de firma: se leen de variables de entorno (CI / sesión local) y,
// como respaldo, de keystore.properties (excluido de Git). Nunca se versionan.
// ---------------------------------------------------------------------------
val keystoreProps = Properties().apply {
    val archivo = rootProject.file("keystore.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}

fun secreto(variableEntorno: String, propiedad: String): String? =
    System.getenv(variableEntorno) ?: keystoreProps.getProperty(propiedad)

val rutaKeystore = secreto("UNIFOOD_KEYSTORE", "storeFile")

android {
    namespace = "com.example.unifood"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        // ID propio: Google Play rechaza el prefijo com.example
        applicationId = "mx.edu.uas.unifood"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (rutaKeystore != null) {
                storeFile = rootProject.file(rutaKeystore)
                storePassword = secreto("UNIFOOD_STORE_PASS", "storePassword")
                keyAlias = secreto("UNIFOOD_KEY_ALIAS", "keyAlias")
                keyPassword = secreto("UNIFOOD_KEY_PASS", "keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            enableUnitTestCoverage = true
        }
        release {
            // R8: reducción, optimización y ofuscación del código
            optimization {
                enable = true
            }
            if (rutaKeystore != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    // Persistencia
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    // Tareas en segundo plano
    implementation(libs.androidx.work.runtime.ktx)

    // Mapa (OpenStreetMap, sin API key)
    implementation(libs.osmdroid.android)

    // Pruebas unitarias (JVM)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    // Pruebas instrumentadas (emulador / dispositivo)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
