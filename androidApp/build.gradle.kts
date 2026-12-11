import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import org.gradle.testing.jacoco.tasks.JacocoReport
import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.paparazzi)
    jacoco
}

// Firebase config: debug builds use the picmorrow-dev project, release builds picmorrow-prod. The
// google-services.json files are kept out of the public repo. CI passes each one base64-encoded in
// FIREBASE_CONFIG_DEBUG / FIREBASE_CONFIG_RELEASE; without it (forks, fresh clones) a placeholder
// is written so the build, lint and tests still run. A placeholder build sends nothing anywhere:
// its key only has the right shape (so Firebase doesn't throw on start), and the manifest switches
// Analytics, Performance and Crashlytics off for it (see firebasePlaceholderManifestValues).
val firebasePlaceholderProjectId = "picmorrow-placeholder"
val firebaseVariants = mapOf("debug" to "com.picmorrow.debug", "release" to "com.picmorrow")

fun firebaseConfigFile(variant: String): File = file("src/$variant/google-services.json")

fun placeholderFirebaseConfig(packageName: String): String =
    """
    {
      "project_info": {
        "project_number": "000000000000",
        "project_id": "$firebasePlaceholderProjectId",
        "storage_bucket": "$firebasePlaceholderProjectId.firebasestorage.app"
      },
      "client": [
        {
          "client_info": {
            "mobilesdk_app_id": "1:000000000000:android:0000000000000000",
            "android_client_info": { "package_name": "$packageName" }
          },
          "oauth_client": [],
          "api_key": [{ "current_key": "APlaceholderKeyForLocalBuildsOnly000000" }],
          "services": { "appinvite_service": { "other_platform_oauth_client": [] } }
        }
      ],
      "configuration_version": "1"
    }
    """.trimIndent()

firebaseVariants.forEach { (variant, packageName) ->
    val target = firebaseConfigFile(variant)
    if (!target.exists()) {
        target.parentFile.mkdirs()
        val fromCi = System.getenv("FIREBASE_CONFIG_${variant.uppercase()}")?.trim().orEmpty()
        if (fromCi.isNotEmpty()) {
            target.writeBytes(Base64.getMimeDecoder().decode(fromCi))
        } else {
            target.writeText(placeholderFirebaseConfig(packageName))
        }
    }
}

fun isRealFirebaseConfig(variant: String): Boolean =
    !firebaseConfigFile(variant).readText().contains(firebasePlaceholderProjectId)

// Manifest values that turn Firebase data collection off for a placeholder build, so a fresh clone,
// a fork or a CI emulator run never tries to reach a Firebase project that doesn't exist.
fun firebasePlaceholderManifestValues(variant: String): Map<String, Any> {
    val placeholder = !isRealFirebaseConfig(variant)
    return mapOf(
        "firebaseAnalyticsDeactivated" to placeholder,
        "firebasePerformanceDeactivated" to placeholder,
        "firebaseCrashlyticsEnabled" to !placeholder,
        "firebaseMessagingAutoInitEnabled" to !placeholder,
    )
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
        // CI passes -PversionCode / -PversionName for Play uploads; local builds stay 1 / 1.0.
        versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("versionName").orNull ?: "1.0"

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
        debug {
            // Separate app id so debug and release install side by side and report to different
            // Firebase projects. src/debug/res renames it "Picmorrow Dev".
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            manifestPlaceholders += firebasePlaceholderManifestValues("debug")
        }
        release {
            // Upload the R8 mapping so release crashes are readable; skipped for placeholder config.
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = isRealFirebaseConfig("release")
            }
            manifestPlaceholders += firebasePlaceholderManifestValues("release")
            isMinifyEnabled = true
            isShrinkResources = true
            // Bundle the native libraries' symbol tables (ML Kit, SQLite) so Play can read
            // native crashes and ANRs, and the "no debug symbols" upload warning goes away.
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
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
            // App start-up wiring (Koin and background setup), like MainActivity.
            "**/PicmorrowApplication*.*",
            "**/ComposableSingletons*.*",
            "**/core/common/PermissionExtensions*.*",
            // Share sheet glue (bitmap, FileProvider, chooser); the card content is tested in taskdetails.
            "**/feature/taskdetails/platform/*TaskCardSharer*.*",
            "**/navigation/PicmorrowNavHost*.*",
            "**/presentation/components/**",
            "**/presentation/common/components/**",
            "**/presentation/screen/**",
            // Camera hardware glue (CameraX / AVFoundation); its size math lives in camera/domain.
            "**/feature/camera/platform/**",
            // Notification permission prompt glue (Activity result launcher / UNUserNotificationCenter).
            "**/feature/home/platform/NotificationPermission*.*",
            // Firebase Cloud Messaging glue (service, topic, notification); routing is tested in pushmessages/domain.
            "**/feature/pushmessages/data/**",
            // On-device text recognition glue (ML Kit / Apple Vision); its text rules live in domain/reading.
            "**/feature/phototasks/data/reading/**",
            "**/ui/theme/**",
            // Firebase SDK glue (Analytics, Crashlytics, Remote Config, Performance); its rules live in core/analytics, core/config.
            "**/core/firebase/**",
            // Google Play in-app updates glue; the offer logic is tested in shared appupdate.
            "**/feature/appupdate/data/PlayInAppUpdateController*.*",
            "**/feature/review/data/PlayReviewPrompter*.*",
            // Glance home screen widget glue; the next reminder is picked and tested in shared widget/domain.
            "**/feature/widget/NextReminderWidget*.*",
            // Debug-only Crashlytics test crash, sent with adb.
            "**/com/picmorrow/debug/**",
            // Compose animation modifiers and nav transitions: visual only, checked by snapshots and by hand.
            "**/ui/motion/**",
            "**/ui/mascot/**",
            "**/navigation/NavTransitions*.*",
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
    // UI, camera, navigation and Compose come from :shared (Compose Multiplatform). The Android shell
    // only needs what MainActivity, the Application, alarm reminders, the home screen widget and MediaStore use.
    implementation(project(":shared"))
    implementation(platform(libs.koin.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.koin.android)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.perf)
    implementation(libs.firebase.messaging)
    implementation(libs.play.app.update)
    implementation(libs.play.review)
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
    debugImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
