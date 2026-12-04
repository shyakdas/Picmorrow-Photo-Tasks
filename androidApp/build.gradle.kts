import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.paparazzi)
    jacoco
}

android {
    namespace = "com.picmorrow"
    // Compose Multiplatform 1.13 pulls AndroidX Compose 1.13, which needs Android API 37.1 to compile.
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.picmorrow"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("KEYSTORE_PATH")
            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Sign only when CI provides a keystore; otherwise build an unsigned bundle.
            if (System.getenv("KEYSTORE_PATH") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    lint {
        abortOnError = true
        warningsAsErrors = true
        disable +=
            setOf(
                "AndroidGradlePluginVersion",
                "GradleDependency",
                "NewerVersionAvailable",
                "OldTargetApi",
            )
    }
}

// Paparazzi renders without an Android context, so Compose resources are read from the test
// classpath. Put the shared module's generated resource assets there.
val sharedComposeAssets =
    project(":shared").layout.buildDirectory
        .dir("generated/assets/copyAndroidMainComposeResourcesToAndroidAssets")
        .get()
        .asFile
android.sourceSets.getByName("test").resources.srcDir(sharedComposeAssets)
tasks.matching { it.name == "processDebugUnitTestJavaRes" }.configureEach {
    dependsOn(":shared:copyAndroidMainComposeResourcesToAndroidAssets")
}

jacoco {
    toolVersion = "0.8.15"
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest", ":shared:testAndroidHostTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val fileFilter =
        listOf(
            "**/R.class",
            "**/R$*.class",
            "**/BuildConfig.*",
            "**/Manifest*.*",
            "**/*Test*.*",
            "**/MainActivity*.*",
            "**/ComposableSingletons*.*",
            "**/core/common/PermissionExtensions*.*",
            "**/navigation/PicmorrowNavHost*.*",
            "**/presentation/components/**",
            "**/presentation/common/components/**",
            "**/presentation/screen/**",
            "**/ui/theme/**",
            "**/PicmorrowAppKt*.*",
            // Generated code: Compose resource accessors and Room implementations.
            "**/com/picmorrow/resources/**",
            "**/*_Impl*.*",
        )

    val debugTree =
        fileTree(
            layout.buildDirectory.dir("intermediates/javac/debug"),
        ) {
            exclude(fileFilter)
        }

    val kotlinDebugTree =
        fileTree(
            layout.buildDirectory.dir(
                "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes",
            ),
        ) {
            exclude(fileFilter)
        }

    // Most of the app lives in :shared, so its Android classes are measured too. Both the
    // androidApp unit tests (ViewModels, Paparazzi) and the shared host tests exercise them.
    val sharedProjectDir = project(":shared").projectDir
    val sharedBuildDir = project(":shared").layout.buildDirectory
    val sharedClassesTree =
        fileTree(sharedBuildDir.dir("classes/kotlin/android/main")) {
            exclude(fileFilter)
        }

    classDirectories.setFrom(files(debugTree, kotlinDebugTree, sharedClassesTree))
    sourceDirectories.setFrom(
        files(
            "src/main/java",
            "src/main/kotlin",
            "$sharedProjectDir/src/commonMain/kotlin",
            "$sharedProjectDir/src/androidMain/kotlin",
        ),
    )
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include(
                "jacoco/testDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
            )
        },
        fileTree(sharedBuildDir) {
            include("jacoco/testAndroidHostTest.exec")
        },
    )
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
}

dependencies {
    implementation(project(":shared"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.koin.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.androidx.workmanager)
    testImplementation(libs.junit)
    testImplementation(kotlin("test"))
    testImplementation(libs.paparazzi)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockito.core)
    testImplementation(libs.koin.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
