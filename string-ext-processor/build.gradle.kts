// string-ext-processor/build.gradle.kts
plugins {
    kotlin("jvm")
    `java-library`
    `maven-publish`  // 添加maven发布插件
}

version = "1.0.0"

dependencies {
    implementation("com.google.devtools.ksp:symbol-processing-api:1.9.10-1.0.13")
    testImplementation(libs.junit)
}
kotlin {
    jvmToolchain(17)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
    withJavadocJar()
}

// 确保资源目录被包含
sourceSets.main {
    resources.srcDirs("src/main/resources")
}

tasks.withType<ProcessResources> {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}