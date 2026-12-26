import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.changelog")
}

// 可选：用本机已安装的 Android Studio 作为编译/测试平台，避免从 Google 仓库下载约 1.5 GB 的安装包。
// 例：./gradlew test -PlocalAndroidStudio="C:/Program Files/Android/Android Studio"
// 未指定时按下面的 androidStudio(...) 坐标下载对应版本，CI 与常规开发使用这一路径。
val localAndroidStudio: File? = providers.gradleProperty("localAndroidStudio").orNull?.let { file(it) }

dependencies {
    testImplementation("junit:junit:4.13.2")

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        // 目标：Android Studio Stingray 1 | 2026.3.1 Canary 4（平台 263.7307.200，对应 IntelliJ 2026.3）
        if (localAndroidStudio != null) local(localAndroidStudio) else androidStudio("2026.3.1.4")
        testFramework(TestFrameworkType.Platform)
    }
}

intellijPlatform {
    if (localAndroidStudio != null) {
        // 指定本机 IDE 时，Plugin Verifier 也仅校验该 IDE，避免再下载其它版本。
        pluginVerification {
            ides {
                local(localAndroidStudio)
            }
        }
    }
    pluginConfiguration {
        ideaVersion {
            // 插件只依赖 com.intellij.modules.platform，最低支持 262 平台分支（Rabbit 2 及更新的 Stingray 1）
            sinceBuild = "262"
        }
    }
}
