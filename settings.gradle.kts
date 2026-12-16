pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// Java Toolchain 자동 다운로드 활성화
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "GoStopCalculator"
val isIosOnly = providers.gradleProperty("iosOnly").map(String::toBoolean).getOrElse(false)
if (!isIosOnly) {
    include(":app")
}
include(":shared")
