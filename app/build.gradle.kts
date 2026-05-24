plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.nejiwwkr.chatwithdeepseek.fork"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nejiwwkr.chatwithdeepseek.fork"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "1.3.0"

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

    buildFeatures {
        viewBinding = true
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    testImplementation(libs.mockito.core)
    testImplementation(libs.kotlin.mockito.kotlin)
    testImplementation(libs.jetbrains.kotlinx.coroutines.test)

    implementation("com.alphacephei:vosk-android:0.3.47")
    // 图片裁剪库
    implementation(libs.ucrop)

    implementation(libs.heytap)

    // 引入 BOM (Bill of Materials) 来统一管理 Compose 库的版本，避免版本冲突
    implementation(platform(libs.androidx.compose.bom))
    // 添加 Compose UI 核心库，BOM 会自动指定具体版本，因此这里不需要写版本号
    implementation(libs.androidx.ui)
    // 添加 Compose 工具类支持，方便在 IDE 中预览
    implementation(libs.androidx.ui.tooling.preview)
    // 添加 Material 3 设计语言的组件库（可根据需要选择 Material 2 或 3）
    implementation(libs.androidx.material3)
    // 添加 Activity 集成库，这样才能在 XML 中使用 ComposeView
    implementation(libs.activity.compose)


    implementation(libs.androidx.annotation)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.camera.camera2)
    implementation(libs.androidx.exifinterface)
    ksp(libs.androidx.room.compiler)


    implementation(libs.viewpager2)
    implementation(libs.coil.kt.coil)

    implementation(project(":string-ext-processor"))
    ksp(project(":string-ext-processor"))
    implementation(libs.jsoup)

    implementation(libs.jackson.databind)
    implementation(libs.jackson.module.kotlin)

    implementation(libs.okhttp)
    implementation (libs.androidx.appcompat)
    implementation(libs.jetbrains.kotlinx.coroutines.android)

    implementation(libs.retrofit2.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.markwon)
    implementation(libs.markwon.ext.tables)
    implementation(libs.gson)
    implementation(libs.google.material.v160)
    implementation(libs.jetbrains.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

ksp {
    arg("generateExtensions", "true")
    arg("verbose", "true")
    arg("resExt.rClass", "com.nejiwwkr.chatwithdeepseek.fork.R")
}
