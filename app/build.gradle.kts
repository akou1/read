plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sa.readid"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sa.readid"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    // 🛠️ التعديل الحاسم: إضافة استثناءات واسعة لملفات META-INF لتجنب تعارض JMRTD/BouncyCastle
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,ASL2.0}"
            excludes += "META-INF/DEPENDENCIES"
            excludes += "META-INF/LICENSE"
            excludes += "META-INF/LICENSE.txt"
            excludes += "META-INF/license.txt"
            excludes += "META-INF/NOTICE"
            excludes += "META-INF/NOTICE.txt"
            excludes += "META-INF/notice.txt"
            // استثناءات إضافية شائعة لمكتبات التشفير
            excludes += "META-INF/*.version"
            excludes += "META-INF/versions/9/module-info.class"
        }
    }
}

dependencies {
    // Android Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2023.10.01"))

    // Compose الأساسية
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.5")

    // CameraX
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")

    // Permissions
    implementation("com.google.accompanist:accompanist-permissions:0.32.0")

    // ML Kit
    implementation("com.google.mlkit:text-recognition:16.0.0")

    // 🔑 مكتبات NFC و JMRTD (أحدث إصدار) 🔑
    // JMRTD (الإصدار الأحدث: 0.8.3)
    implementation("org.jmrtd:jmrtd:0.8.3")

    // Scuba (مطلوبة من JMRTD)
    implementation("net.sf.scuba:scuba-sc-android:0.0.20")

    // BouncyCastle (مطلوبة للتشفير - مهم جداً)
    implementation("org.bouncycastle:bcprov-jdk15on:1.70")
    // implementation("org.bouncycastle:bcmail-jdk15on:1.70") // ليس ضرورياً إذا كان bcprov يعمل

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2023.10.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}