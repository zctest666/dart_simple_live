import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

// 只为让本脚本能引用 Kotlin DSL 类型（下面的 subprojects 配置要用），不实际应用到根项目；
// 版本与 settings.gradle.kts 里声明的 Kotlin 2.1.0 一致。
plugins {
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
subprojects {
    project.evaluationDependsOn(":app")
}

// Workaround：auto_orientation_v2 所有已发布版本（2.4.2~2.4.7）都不在自己的构建脚本里应用 Kotlin 插件，
// 但 Android 代码是 Kotlin 写的；不补上 Kotlin 插件，它的 Kotlin 代码不编译，
// 应用编译 GeneratedPluginRegistrant 时报 cannot find symbol AutoOrientationPlugin。
// 只针对这一个插件，版本取 settings.gradle.kts 里声明的 Kotlin 2.1.0。
subprojects {
    if (project.name == "auto_orientation_v2") {
        apply(plugin = "org.jetbrains.kotlin.android")
        // 插件默认 Java 目标 1.8，Kotlin 2.x 默认跟 JDK 走到 17，两边不一致报 Inconsistent JVM-target；把 Kotlin 也定到 1.8
        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_1_8)
            }
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
