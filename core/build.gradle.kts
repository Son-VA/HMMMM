import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
}

val generateWordleDictionary by tasks.registering {
    val dictDir = layout.projectDirectory.dir("dictionary/wordle")
    val answersFile = dictDir.file("answers.txt")
    val allowedFile = dictDir.file("allowed_guesses.txt")
    val outputDir = layout.buildDirectory.dir("generated/dictionary/kotlin")

    inputs.files(answersFile, allowedFile)
    outputs.dir(outputDir)

    doLast {
        fun cleanWords(file: java.io.File): List<String> =
            file.readLines()
                .map { it.trim().uppercase() }
                .filter { it.length == 5 && it.all { ch -> ch in 'A'..'Z' } }
                .distinct()

        val answers = cleanWords(answersFile.asFile)
        val extraGuesses = cleanWords(allowedFile.asFile)

        val pkgDir = outputDir.get().asFile.resolve("com/hmmmm/app/engine/wordle")
        pkgDir.mkdirs()

        val answersChunks = answers.chunked(3000).joinToString(",\n        ") { chunk ->
            "\"${chunk.joinToString(",")}\""
        }
        val extraChunks = extraGuesses.chunked(3000).joinToString(",\n        ") { chunk ->
            "\"${chunk.joinToString(",")}\""
        }

        pkgDir.resolve("GeneratedWordleData.kt").writeText(
            """
            package com.hmmmm.app.engine.wordle

            internal object GeneratedWordleData {
                val ANSWER_CHUNKS = listOf(
                    $answersChunks
                )
                val EXTRA_GUESS_CHUNKS = listOf(
                    $extraChunks
                )
            }
            """.trimIndent()
        )
    }
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js {
        browser()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    android {
        namespace = "com.hmmmm.app.core"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
    sourceSets {
        commonMain {
            kotlin.srcDir(generateWordleDictionary.map { it.outputs.files.singleFile })
            dependencies {
                // put your Multiplatform dependencies here
            }
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}