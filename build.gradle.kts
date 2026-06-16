plugins {
    id("com.android.application") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

// Keep build output outside OneDrive to avoid AccessDeniedException during Gradle tasks.
val localBuildRoot = file(
    "${System.getenv("LOCALAPPDATA") ?: System.getProperty("user.home")}/CarHire-build"
)
rootProject.layout.buildDirectory.set(localBuildRoot)
subprojects {
    layout.buildDirectory.set(localBuildRoot.resolve(project.name))
}
