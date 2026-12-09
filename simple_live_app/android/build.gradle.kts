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
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
