import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ktor) apply false
}

// Android、Desktop 和 Web 使用上游制品，Native 目标及共享元数据保留 CPF 制品。
subprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            val platformType = attributes.getAttribute(KotlinPlatformType.attribute)
            if (platformType in setOf(KotlinPlatformType.androidJvm, KotlinPlatformType.jvm, KotlinPlatformType.js, KotlinPlatformType.wasm)) {
                val upstreamVersion = when {
                    requested.group.startsWith("org.jetbrains.compose.material3") &&
                        requested.version == "1.9.2-1.2.0" -> "1.9.0"
                    requested.group.startsWith("org.jetbrains.compose") &&
                        requested.version == "1.9.2-1.2.0" -> "1.9.2"
                    requested.group.startsWith("org.jetbrains.androidx.lifecycle") &&
                        requested.version == "2.9.4-1.2.0" -> "2.9.4"
                    requested.group == "org.jetbrains.kotlinx" &&
                        requested.version == "1.10.2-1.0.0" -> "1.10.2"
                    requested.group == "org.jetbrains.kotlin" &&
                        requested.version == "2.2.21-1.2.0" -> "2.2.21"
                    else -> null
                }
                if (upstreamVersion != null) {
                    useVersion(upstreamVersion)
                    because("当前目标使用上游发布的 Android、Desktop 和 Web 变体")
                }
            }
        }
    }
}