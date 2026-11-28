plugins {
    alias(libs.plugins.conversa.android.application)
    alias(libs.plugins.conversa.android.compose)
    alias(libs.plugins.conversa.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.conversa.app"

    defaultConfig {
        // Mantido igual ao app legado para atualizar por cima do instalado (ADR 0001).
        applicationId = "com.conversa.conversa"
        versionCode = 3
        versionName = "2.0.1-teste"
        // A versão de teste do GitHub (publicar.ps1) troca o "-dev" ou o "-teste" pelo "-teste.N".
        providers.gradleProperty("conversa.versao").orNull?.let { versionName = it }
    }

    // Um APK por ABI só quando pedido (publicar.ps1: -Pconversa.abis=armeabi-v7a,arm64-v8a).
    // Sem a propriedade sai o APK de sempre, com todas, e o emulador x86_64 continua instalando.
    providers.gradleProperty("conversa.abis").orNull?.let { abis ->
        splits {
            abi {
                isEnable = true
                reset()
                include(*abis.split(",").map(String::trim).toTypedArray())
                isUniversalApk = false
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        abortOnError = true
        checkDependencies = true
        warningsAsErrors = false
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.network)
    implementation(projects.core.datastore)
    implementation(projects.core.database)
    implementation(projects.core.data)
    implementation(projects.core.ui)
    implementation(projects.core.registro)
    implementation(projects.feature.auth)
    implementation(projects.feature.conversas)
    implementation(projects.feature.chat)
    implementation(projects.feature.chamada)
    implementation(projects.feature.atividades)
    implementation(projects.feature.pesquisa)
    implementation(projects.feature.config)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.lottie.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)

    testImplementation(projects.core.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.truth)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(libs.compose.ui.test.junit4)
}
