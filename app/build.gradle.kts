import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.mylocalai"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.mylocalai"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "1.0.1"
        
        // Endpoint comes from the gitignored .env file (or an environment variable).
        // Never hardcode a Tailscale address in published source.
        val envFile = rootProject.file(".env")
        val envValues = if (envFile.exists()) envFile.readLines().associate { line ->
            val parts = line.split("=", limit = 2)
            parts[0].trim() to parts.getOrNull(1)?.trim().orEmpty()
        } else emptyMap()
        val remoteUrl = System.getenv("REMOTE_API_BASE_URL")
            ?: envValues["REMOTE_API_BASE_URL"]
            ?: "http://localhost:8081/"
        buildConfigField("String", "REMOTE_API_BASE_URL", "\"$remoteUrl\"")
        val commandCenterUrl = System.getenv("COMMAND_CENTER_BASE_URL")
            ?: envValues["COMMAND_CENTER_BASE_URL"]
            ?: remoteUrl.replace(Regex(":\\d+$"), ":8888")
        buildConfigField("String", "COMMAND_CENTER_BASE_URL", "\"$commandCenterUrl\"")
        val bridgeToken = System.getenv("BRIDGE_TOKEN") ?: envValues["BRIDGE_TOKEN"] ?: ""
        // Compiled into the APK; treat it as extractable and rotate shared builds.
        buildConfigField("String", "BRIDGE_TOKEN", "\"$bridgeToken\"")
    }

    // Optional local signing. keystore.properties is gitignored; public clones
    // without it still build an unsigned release APK.
    val keystoreProps = Properties().apply {
        val f = rootProject.file("keystore.properties")
        if (f.exists()) FileInputStream(f).use { load(it) }
    }
    signingConfigs {
        create("release") {
            if (keystoreProps.getProperty("storeFile") != null) {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (keystoreProps.getProperty("storeFile") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            isMinifyEnabled = false
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.all {
            // This machine has a small paging file; avoid spawning one JVM per CPU core.
            it.maxParallelForks = 1
            it.jvmArgs("-Xmx512m", "-Dfile.encoding=UTF-8")
        }
    }
}

dependencies {
    // Core Android & Material
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    
    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
    implementation("androidx.glance:glance:1.1.1")
    implementation("androidx.glance:glance-appwidget:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    
    // DataStore Preferences
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Local session and message history
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    ksp("androidx.room:room-compiler:2.7.2")
    
    // OkHttp
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    // QR pairing (CameraX + ZXing)
    implementation("com.google.zxing:core:3.5.3")
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
    implementation("androidx.camera:camera-view:1.3.4")

    // Testing
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
