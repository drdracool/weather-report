plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
}

dependencies {
    implementation("org.springframework.boot:org.springframework.boot.gradle.plugin:4.2.0")
    implementation("io.spring.dependency-management:io.spring.dependency-management.gradle.plugin:1.1.7")
    implementation("com.diffplug.spotless:com.diffplug.spotless.gradle.plugin:8.12.0")
}

//plugins {
//    `kotlin-dsl`
//
//    id("org.springframework.boot") version "4.1.1"
//    id("io.spring.dependency-management") version "1.1.7"
//    id("com.diffplug.spotless") version "6.8.0"
//}
//
//repositories {
//    gradlePluginPortal()
//}
//
//spotless {
//    java {
//        googleJavaFormat("1.15.0")
//        indentWithTabs(2)
//        indentWithSpaces(4)
//    }
//}


//tasks.getByName<BootJar>("bootJar") {
//    enabled = false
//}
//
//tasks.getByName("jar") {
//    enabled = true
//}