plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {

    // Module
    implementation(project(":utils"))

    //Hilt
    implementation(libs.javax.inject)

    implementation(libs.kotlinx.coroutines.core)

    implementation(libs.gson)

    // TEST
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}