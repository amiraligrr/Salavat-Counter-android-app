pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/google") {
            content { excludeGroupByRegex("com\\.google\\.devtools.*") }
        }
        maven("https://maven.aliyun.com/repository/gradle-plugin") {
            content { excludeGroupByRegex("com\\.google\\.devtools.*") }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        google()
        mavenCentral()
    }
}

rootProject.name = "SalavatCounter"
include(":app")
