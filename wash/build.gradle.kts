import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.srap.wash"
    compileSdk = 37
    defaultConfig {
        minSdk = 26
        // 第三方胖乖生活(wash)服务签名密钥：编译期注入，仓库不留明文
        val washSecret = run {
            val props = Properties()
            val f = rootProject.file("secrets.properties")
            if (f.exists()) f.inputStream().use { props.load(it) }
            System.getenv("WASH_APP_SECRET") ?: props.getProperty("WASH_APP_SECRET", "")
        }
        buildConfigField("String", "WASH_APP_SECRET", "\"$washSecret\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources.excludes.addAll(
            listOf("kotlin/**", "**.bin", "kotlin-tooling-metadata.json"),
        )
    }
}

kotlin {
    compilerOptions { jvmTarget = JvmTarget.JVM_21 }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.miuix.ui)
    implementation(libs.miuix.icons)
    implementation(libs.androidx.material3.adaptive.navigation.suite.android)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.kotlin.reflect)

    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.alipaysdk.android)
    implementation(libs.zxing.android.embedded)
    implementation(libs.zxing.core)
    implementation(libs.androidx.work.runtime.ktx)
}
