pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 阿里云云效仓库：https://maven.aliyun.com/mvn/guide
        maven(url = uri("https://maven.aliyun.com/repository/public"))
        maven(url = uri("https://maven.aliyun.com/repository/google"))
        // 华为开源镜像：https://mirrors.huaweicloud.com
        maven(url = uri("https://repo.huaweicloud.com/repository/maven"))
        // JitPack 远程仓库：https://jitpack.io
        maven(url = uri("https://jitpack.io"))
        // MavenCentral 远程仓库：https://mvnrepository.com
        mavenCentral()
        // Google 仓库：https://maven.google.com/web/index.html
        google()

        // google()
        // mavenCentral()

        // Mango Automation 远程仓库 (bacnet4j)
        maven(url = uri("https://maven.mangoautomation.net/repository/ias-release/"))
    }
}

rootProject.name = "bacnet4jDemo2"
include(":app")
 