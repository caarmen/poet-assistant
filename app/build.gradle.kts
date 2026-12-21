/*
 * Copyright (c) 2016-present Carmen Alvarez
 *
 * This file is part of Poet Assistant.
 *
 * Poet Assistant is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Poet Assistant is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Poet Assistant.  If not, see <http://www.gnu.org/licenses/>.
 */

import com.android.build.api.variant.HasUnitTest
import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.benmanes)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    alias(libs.plugins.ktfmt)
    id("jacoco")
}

android {
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }

    testCoverage {
        jacocoVersion = "0.8.16"
    }
    lint {
        abortOnError = false
        ignoreWarnings = false
        disable.add(
            "RestrictedApi",
        ) // https://stackoverflow.com/questions/45648530/restricted-api-lint-error-when-deleting-table-room-persistence
        checkReleaseBuilds = false
    }

    defaultConfig {
        applicationId = "ca.rmen.android.poetassistant"
        namespace = "ca.rmen.android.poetassistant"
        minSdk = 24
        targetSdk = 37
        versionCode = 113201
        versionName = "1.32.1"
        // setting vectorDrawables.useSupportLibrary = true means pngs won"t be generated at
        // build time:
        // http://android-developers.blogspot.fr/2016/02/android-support-library-232.html
        vectorDrawables.useSupportLibrary = true
        testInstrumentationRunner = "ca.rmen.android.poetassistant.di.CustomTestRunner"

        // The following argument makes the Android Test Orchestrator run its
        // "pm clear" command after each test invocation. This command ensures
        // that the app"s state is completely cleared between tests.
        // https://developer.android.com/training/testing/instrumented-tests/androidx-test-libraries/runner#use-android
        // testInstrumentationRunnerArguments clearPackageData: "true", coverage: "true",
        // coverageFilePath: "/data/data/ca.rmen.android.poetassistant.test/"

        sourceSets {
            // Still need to declare the location of robolectric shadows the old way.
            getByName("test") {
                java.directories.add("$projectDir/src/test/kotlin")
            }
        }
    }

    buildTypes {
        val jacocoTaskEnabled =
            project.gradle.startParameter.taskNames.any {
                it.contains("jacocoTestReport")
            }
        debug {
            enableUnitTestCoverage = jacocoTaskEnabled
            enableAndroidTestCoverage = jacocoTaskEnabled
            applicationIdSuffix = ".test"
        }
        release {
            if (
                rootProject.hasProperty("AndroidSigningKeyAlias") &&
                    rootProject.hasProperty("AndroidSigningKeyPassword") &&
                    rootProject.hasProperty("AndroidSigningStoreFile") &&
                    rootProject.hasProperty("AndroidSigningStorePassword")
            ) {
                println("Using signing properties from gradle properties")
                signingConfigs {
                    create("release") {
                        keyAlias = rootProject.extra["AndroidSigningKeyAlias"] as String
                        keyPassword = rootProject.extra["AndroidSigningKeyPassword"] as String
                        storeFile = file(rootProject.extra["AndroidSigningStoreFile"] as String)
                        storePassword = rootProject.extra["AndroidSigningStorePassword"] as String
                    }
                }
            } else if (
                System.getenv("AndroidSigningKeyPassword") != null &&
                    System.getenv("AndroidSigningKeyPassword") != null &&
                    System.getenv("AndroidSigningStoreFile") != null &&
                    System.getenv("AndroidSigningStorePassword") != null
            ) {
                println("Using signing properties from environment variables")
                signingConfigs {
                    create("release") {
                        keyAlias = System.getenv("AndroidSigningKeyAlias")
                        keyPassword = System.getenv("AndroidSigningKeyPassword")
                        storeFile = file(System.getenv("AndroidSigningStoreFile"))
                        storePassword = System.getenv("AndroidSigningStorePassword")
                    }
                }
            } else {
                println("No signing properties found")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }

        create("profiling") {
            initWith(getByName("release"))
            applicationIdSuffix = ".profiling"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    sourceSets.named("main") {
        java.directories.add("src/main/kotlin")
        assets.directories.add(
            project.layout.buildDirectory.dir("generated/license_assets").get().asFile.path,
        )
    }
    sourceSets.named("androidTest") {
        assets.directories.add("$projectDir/src/androidTest/schemas")
        kotlin.directories.addAll(
            listOf(
                "$projectDir/src/androidTest/kotlin",
                "$projectDir/src/sharedTest/kotlin",
            ),
        )
    }
    sourceSets.named("test") {
        manifest.srcFile("src/test/AndroidManifest.xml")
        kotlin.directories.addAll(
            listOf(
                "$projectDir/src/test/kotlin",
                "$projectDir/src/sharedTest/kotlin",
            ),
        )
    }
    testOptions {
        // Uncomment below to use orchestrator for tests
        // execution "ANDROIDX_TEST_ORCHESTRATOR"
        unitTests {
            all {
                it.maxHeapSize = "2g"
                it.jvmArgs(
                    "-ea",
                    // Add the following to use the robolectric simulator:
                    /*
                    "--add-exports=java.desktop/sun.awt=ALL-UNNAMED",
                    "--add-exports=java.base/sun.reflect.misc=ALL-UNNAMED",
                    "--add-exports=java.base/sun.security.action=ALL-UNNAMED",
                    "--add-exports=java.desktop/sun.swing=ALL-UNNAMED",
                    "--add-exports=java.desktop/sun.lwawt.macosx=ALL-UNNAMED",
                     */
                    // https://robolectric.org/getting-started/
                    "--add-opens=java.base/java.lang=ALL-UNNAMED",
                    "--add-opens=java.base/java.util=ALL-UNNAMED",
                    "--add-opens=java.base/java.io=ALL-UNNAMED",
                    "--add-opens=java.base/java.net=ALL-UNNAMED",
                    "--add-opens=java.base/java.security=ALL-UNNAMED",
                    "--add-opens=java.base/java.text=ALL-UNNAMED",
                    "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                    "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
                    "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
                )
                it.systemProperty(
                    "screenshots.dir",
                    rootProject.file("screenshots/robolectric").absolutePath,
                )
            }
            isIncludeAndroidResources = true
        }
    }
}

jacoco {
    toolVersion = "0.8.16"
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget("17")
    }
}

androidComponents {
    onVariants { variant ->
        val capitalName = variant.name.replaceFirstChar { it.uppercase() }

        val copyLicenseFilesTask =
            tasks.register<CopyLicenseTask>("copyLicenseFilesFor$capitalName") {
                outputDir.set(layout.buildDirectory.dir("generated/license_assets/"))
            }

        // 'sources' is a property defined on the variant parameter here
        variant.sources.assets?.addGeneratedSourceDirectory(
            copyLicenseFilesTask,
            CopyLicenseTask::outputDir,
        )

        // Robolectric cannot load the native library of the bundled sqlite driver
        // (https://issuetracker.google.com/issues/341381075). Substitute the JVM
        // artifact in unit tests. It bundles the same sqlite engine with desktop
        // native libraries.
        val sqliteAndroid = libs.androidx.sqlite.bundled.asProvider().get()
        val sqliteJvm = libs.androidx.sqlite.bundled.jvm.get()

        (variant as HasUnitTest).unitTest?.let {
            with(it.runtimeConfiguration.resolutionStrategy.dependencySubstitution) {
                substitute(module(sqliteAndroid.module.toString()))
                    .using(
                        module(
                            "${sqliteJvm.module}:${sqliteJvm.versionConstraint.requiredVersion}",
                        ),
                    )
            }
        }

        dependencies {
            implementation(libs.androidx.sqlite.bundled)
        }
    }
}

// Define a custom task that uses DirectoryProperty natively compatible with AGP 9+
abstract class CopyLicenseTask : DefaultTask() {
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun execute() {
        val target = outputDir.get().asFile
        target.mkdirs()

        val licenses =
            listOf(
                "LICENSE.txt",
                "LICENSE-rhyming-dictionary.txt",
                "LICENSE-thesaurus-wordnet.txt",
                "LICENSE-dictionary-wordnet.txt",
                "LICENSE-google-ngram-dataset.txt",
            )

        for (license in licenses) {
            val sourceFile = project.rootDir.resolve(license)
            if (sourceFile.exists()) {
                sourceFile.copyTo(target.resolve(license), overwrite = true)
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.windowsizeclass)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.sqlite)
    implementation(libs.androidx.sqlite.bundled)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.hilt.android)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.hilt.work)
    implementation(libs.kotlin)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.porter.stemmer)
    implementation(libs.rhymer)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    api(libs.androidx.lifecycle.process)
    api(libs.androidx.lifecycle.viewmodel.ktx)

    ksp(libs.androidx.room.compiler)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)

    kspTest(libs.hilt.android.compiler)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.test.espresso.contrib)
    testImplementation(libs.androidx.test.espresso.core)
    testImplementation(libs.androidx.test.espresso.intents)
    testImplementation(libs.androidx.test.ext)
    testImplementation(libs.androidx.test.rules)
    testImplementation(libs.androidx.test.runner)
    testImplementation(libs.androidx.ui.test.junit4.android)
    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.robolectric.simulator)
    testImplementation(libs.androidx.work.testing)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.espresso.contrib)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.espresso.intents)
    androidTestImplementation(libs.androidx.test.ext)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.androidx.ui.test.junit4.android)
    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.androidx.work.testing)
    androidTestCompileOnly(libs.robolectric.annotations)
    androidTestCompileOnly(libs.robolectric.shadowapi)
    androidTestCompileOnly(libs.robolectric.shadows.framework)
    androidTestCompileOnly(libs.robolectric.utils)
    kspAndroidTest(libs.hilt.android.compiler)

    androidTestUtil(libs.androidx.test.orchesetrator)

    constraints {
        // Workaround for Hilt potentially lagging behind latest Kotlin:
        // https://github.com/google/dagger/issues/5415
        ksp(libs.kotlin.metadataJvm)
    }
}

// Only show real releases with the ben-manes plugin.
tasks.named<DependencyUpdatesTask>("dependencyUpdates").configure {
    checkConstraints = true
    rejectPreReleases = true
}

tasks.withType<Test>().configureEach {
    jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
    // Copied from the now in android app config:
    // https://github.com/android/nowinandroid/blob/main/build-logic/convention/src/main/kotlin/com/google/samples/apps/nowinandroid/Jacoco.kt
    configure<JacocoTaskExtension> {
        // Required for JaCoCo + Robolectric
        // https://github.com/robolectric/robolectric/issues/2230
        isIncludeNoLocationClasses = true

        // Required for JDK 11 with the above
        // https://github.com/gradle/gradle/issues/5184#issuecomment-391982009
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<JacocoReport>("jacocoTestReport") {
    mustRunAfter("testDebugUnitTest")
    mustRunAfter("connectedDebugAndroidTest")
    mustRunAfter("createDebugCoverageReport")
    classDirectories.setFrom(
        fileTree(
            mapOf(
                "dir" to layout.buildDirectory,
                "includes" to
                    listOf(
                        "intermediates/classes/debug/transformDebugClassesWithAsm/dirs/ca/rmen/android/poetassistant/**/*.class",
                    ),
                "excludes" to
                    listOf(
                        "**/R.class",
                        "**/Manifest.class",
                        "**/Manifest*.class",
                        "**/BuildConfig.class",
                        // Ignore compose previews.
                        "**/ca/rmen/android/poetassistant/**/previews/**/*.class",
                        "**/*_Impl*.class",
                        // ignore hilt generated code:
                        "**/ca/rmen/android/poetassistant/**/*HiltComponents*.class",
                        "**/ca/rmen/android/poetassistant/**/Hilt_*.class",
                        // ignore generated code not in our package
                        "**/com/android/**/*.class",
                    ),
            ),
        ),
    )
    sourceDirectories.setFrom(
        files(
            "${project.projectDir}/src/main/kotlin",
        ),
    )
    executionData.setFrom(
        fileTree(
            mapOf(
                "dir" to layout.buildDirectory,
                "includes" to
                    listOf(
                        "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
                        "outputs/code_coverage/debugAndroidTest/connected/**/*.ec",
                    ),
            ),
        ),
    )
    reports {
        xml.required = true
        html.required = true
    }
}

configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlinx:kotlinx-serialization-core:1.8.1")
    }
}

ktfmt {
    kotlinLangStyle()
}

room {
    // used by Room, to test migrations
    schemaDirectory("$projectDir/src/androidTest/schemas")
}
