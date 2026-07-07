plugins {
    kotlin("jvm")
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    sourceSets {
        val main by getting {
            kotlin.srcDirs(
                "src/jvmMain/kotlin",
                "../core/common/src/main/java",
                "../core/preferences/src/main/java",
                "../core/security/src/main/java",
                "../core/files/src/main/java",
                "../core/ui/src/main/java",
                "../core/database/src/main/java",
                "../features/auth/src/main/java",
                "../features/company/src/main/java",
                "../features/crm/src/main/java",
                "../features/project/src/main/java",
                "../features/finance/src/main/java",
                "../features/vault/src/main/java",
                "../app/src/main/java"
            )
            
            // Exclude Android framework elements, Hilt modules and Android implementations
            kotlin.exclude("**/MainActivity.kt")
            kotlin.exclude("**/AgencyOSApplication.kt")
            kotlin.exclude("**/di/**")
            kotlin.exclude("**/Android*.kt")
            kotlin.exclude("**/BiometricHelper.kt")
            kotlin.exclude("**/FileManager.kt")
            kotlin.exclude("**/PreferenceManager.kt")
            kotlin.exclude("**/AgencyOSDatabase.kt")
            kotlin.exclude("**/MainViewModel.kt")
            kotlin.exclude("**/VaultViewModel.kt")
            kotlin.exclude("**/PermissionManager.kt")
            kotlin.exclude("**/AndroidKeystoreCryptoEngine.kt")
        }
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.core)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    implementation("androidx.room:room-common:2.6.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.6")
    implementation("javax.inject:javax.inject:1")
}

compose.desktop {
    application {
        mainClass = "com.example.agencyos.desktop.MainKt"
        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe
            )
            packageName = "AgencyOS"
            packageVersion = "1.0.0"
        }
    }
}
