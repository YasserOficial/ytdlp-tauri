plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// A versão vem do package.json do desktop, para uma versão valer para todas
// as plataformas. O versionCode é derivado dela (0.1.8 → 108) e só cresce.
val appVersion: String = Regex("\"version\"\\s*:\\s*\"([^\"]+)\"")
    .find(rootProject.file("../package.json").readText())
    ?.groupValues?.get(1)
    ?: error("Versão não encontrada no package.json da raiz")
val appVersionCode: Int = appVersion.split(".").map { part -> part.takeWhile { it.isDigit() }.toInt() }
    .let { (major, minor, patch) -> major * 10000 + minor * 100 + patch }

// Os textos vêm dos mesmos locales/*.json da raiz, copiados para dentro do APK
// (assets/locales). Um idioma novo é só mais um arquivo na pasta.
val copyLocales = tasks.register<Copy>("copyLocales") {
    from(rootProject.file("../locales")) { include("*.json") }
    into(layout.buildDirectory.dir("generated/locales/locales"))
}

// Lista de idiomas para o Android 13+ (Configurações > Apps > Idioma), gerada a
// partir dos mesmos arquivos. O primeiro é o padrão.
val localeConfig = tasks.register("localeConfig") {
    val dir = rootProject.file("../locales")
    val out = layout.buildDirectory.file("generated/localeres/xml/locales_config.xml")
    inputs.dir(dir)
    outputs.file(out)
    doLast {
        val codes = dir.listFiles { f -> f.extension == "json" }!!.map { it.nameWithoutExtension }.sorted()
        val ordered = listOf("en") .filter { it in codes } + codes.filter { it != "en" }
        out.get().asFile.apply {
            parentFile.mkdirs()
            writeText(buildString {
                appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
                appendLine("""<locale-config xmlns:android="http://schemas.android.com/apk/res/android">""")
                ordered.forEach { appendLine("""    <locale android:name="$it" />""") }
                appendLine("</locale-config>")
            })
        }
    }
}

android {
    namespace = "com.ytdlp.gui"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.ytdlp.gui"
        minSdk = 24
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersion

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Assinatura de release. Por padrão usa a chave de teste do computador
    // (~/.android/debug.keystore), que o Android Studio cria sozinho: o app não
    // guarda nada importante, então trocar de chave só obriga a reinstalar.
    // Uma chave própria pode ser indicada por variáveis de ambiente.
    val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
    val releaseSigning = if (!keystorePath.isNullOrBlank()) {
        signingConfigs.create("release") {
            storeFile = file(keystorePath)
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS")
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        }
    } else signingConfigs.getByName("debug")

    buildTypes {
        release {
            signingConfig = releaseSigning
            isMinifyEnabled = true
            isShrinkResources = true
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
    
    sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("generated/locales"))
    sourceSets["main"].res.srcDir(layout.buildDirectory.dir("generated/localeres"))

    buildFeatures {
        compose = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.5"
    }
    
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        // Desabilitar verificação de alinhamento 16KB para bibliotecas pré-compiladas
        jniLibs {
            useLegacyPackaging = true
        }
    }
    
    // Suporte a múltiplas arquiteturas
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }
}

tasks.named("preBuild") { dependsOn(copyLocales, localeConfig) }

dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.1")
    
    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2023.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.5")
    
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
    
    // youtubedl-android (yt-dlp + ffmpeg embarcados)
    implementation("io.github.junkfood02.youtubedl-android:library:0.17.2")
    implementation("io.github.junkfood02.youtubedl-android:ffmpeg:0.17.2")
    implementation("io.github.junkfood02.youtubedl-android:aria2c:0.17.2")
    
    // WebView para login
    implementation("androidx.webkit:webkit:1.8.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Permissões
    implementation("com.google.accompanist:accompanist-permissions:0.32.0")
    
    // Image loading (Coil)
    implementation("io.coil-kt:coil-compose:2.5.0")
    
    // Testes
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2023.10.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
