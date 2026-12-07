plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

fun releaseCredential(name: String): String = providers.environmentVariable(name).orNull
    ?.takeIf { it.isNotBlank() } ?: error("Falta la variable $name para firmar FamilyTV")

android {
    namespace = "org.familytv.launcher"
    compileSdk = 35
    defaultConfig {
        applicationId = "org.familytv.launcher"
        minSdk = 28
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0-alpha"
    }
    buildFeatures { buildConfig = true }

    providers.environmentVariable("FAMILYTV_RELEASE_KEYSTORE").orNull?.let { path ->
        val keystore = rootProject.file(path)
        require(keystore.isFile) { "FAMILYTV_RELEASE_KEYSTORE debe apuntar a un almacén de claves existente" }
        val releaseSigning = signingConfigs.create("release") {
            storeFile = keystore
            storePassword = releaseCredential("FAMILYTV_RELEASE_STORE_PASSWORD")
            keyAlias = releaseCredential("FAMILYTV_RELEASE_KEY_ALIAS")
            keyPassword = releaseCredential("FAMILYTV_RELEASE_KEY_PASSWORD")
        }
        buildTypes.named("release") { signingConfig = releaseSigning }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { testImplementation("junit:junit:4.13.2") }
