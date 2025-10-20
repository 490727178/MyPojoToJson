plugins {
    id("java")
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.clu.idea.utils"
version = "1.0.8"

repositories {
    mavenCentral()
}

dependencies {
    // Gson 依赖
    implementation("com.google.code.gson:gson:2.10.1")
    // Guava 依赖
    implementation("com.google.guava:guava:33.0.0-jre")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

intellij {
    version.set("2024.1")  // 更新到2024.1以兼容IDEA 2025.1.5
    type.set("IC") // IntelliJ IDEA Community Edition
    plugins.set(listOf("java"))
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }

    patchPluginXml {
        sinceBuild.set("241")  // 2024.1 对应 build 241,与 intellij.version 匹配
        untilBuild.set("253.*")  // 支持到 2025.3
    }

    buildSearchableOptions {
        enabled = false  // 小插件可以禁用以加快构建
    }

    instrumentCode {
        enabled = false  // 禁用字节码增强以避免Java路径问题
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}