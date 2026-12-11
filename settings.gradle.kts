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
        maven("https://maven.aliyun.com/repository/google") {
            content {
                includeGroupByRegex("androidx\\..*")
                includeGroupByRegex("com\\.android\\..*")
                includeGroupByRegex("com\\.google\\.android\\..*")
                includeGroupByRegex("com\\.google\\.firebase.*")
                includeGroupByRegex("com\\.google\\.gms.*")
            }
        }
        mavenCentral()
        maven("https://jitpack.io") {
            content { includeGroupByRegex("com\\.github\\.myketstore.*") }
        }
        google()
    }
}

rootProject.name = "SalavatCounter"
include(":app")
