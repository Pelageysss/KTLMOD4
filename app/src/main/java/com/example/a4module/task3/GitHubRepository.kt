package com.example.a4module.task3

import kotlinx.serialization.Serializable

/**
 * Модель данных репозитория GitHub
 */
@Serializable
data class GitHubRepository(
    val id: Int,
    val full_name: String,
    val description: String?,
    val stargazers_count: Int,
    val language: String?
)

/**
 * Локальные данные репозиториев (имитация github_repos.json)
 */
val sampleRepositories = listOf(
    GitHubRepository(1, "JetBrains/kotlin", "The Kotlin Programming Language", 48000, "Kotlin"),
    GitHubRepository(2, "google/gson", "A Java serialization/deserialization library", 23000, "Java"),
    GitHubRepository(3, "square/retrofit", "A type-safe HTTP client for Android and Java", 42000, "Java"),
    GitHubRepository(4, "square/okhttp", "Square's meticulous HTTP client for the JVM", 45000, "Kotlin"),
    GitHubRepository(5, "ReactiveX/RxJava", "RxJava – Reactive Extensions for the JVM", 47000, "Java"),
    GitHubRepository(6, "JetBrains/compose-multiplatform", "Compose Multiplatform, a modern UI framework", 15000, "Kotlin"),
    GitHubRepository(7, "android/architecture-components-samples", "Samples for Android Architecture Components", 23000, "Kotlin"),
    GitHubRepository(8, "google/dagger", "A fast dependency injector for Android and Java", 17000, "Java"),
    GitHubRepository(9, "bumptech/glide", "An image loading and caching library for Android", 34000, "Java"),
    GitHubRepository(10, "coil-kt/coil", "Image loading for Android backed by Kotlin Coroutines", 10000, "Kotlin"),
    GitHubRepository(11, "airbnb/lottie-android", "Render After Effects animations natively on Android", 35000, "Java"),
    GitHubRepository(12, "facebook/fresco", "An Android library for managing images and the memory they use", 17000, "Java"),
    GitHubRepository(13, "greenrobot/EventBus", "Event bus for Android and Java that simplifies communication", 24000, "Java"),
    GitHubRepository(14, "JakeWharton/butterknife", "Bind Android views and callbacks to fields and methods", 26000, "Java"),
    GitHubRepository(15, "google/flexbox-layout", "Flexbox for Android", 18000, "Kotlin"),
    GitHubRepository(16, "material-components/material-components-android", "Modular and customizable Material Design UI components", 16000, "Java"),
    GitHubRepository(17, "Kotlin/kotlinx.coroutines", "Library support for Kotlin coroutines", 13000, "Kotlin"),
    GitHubRepository(18, "Kotlin/kotlinx.serialization", "Kotlin multiplatform / multi-format serialization", 5000, "Kotlin"),
    GitHubRepository(19, "android/sunflower", "A gardening app illustrating Android development best practices", 17000, "Kotlin"),
    GitHubRepository(20, "android/nowinandroid", "A fully functional Android app built entirely with Kotlin and Jetpack Compose", 16000, "Kotlin"),
    GitHubRepository(21, "InsertKoinIO/koin", "Koin - a pragmatic lightweight dependency injection framework", 9000, "Kotlin"),
    GitHubRepository(22, "mockito/mockito", "Most popular Mocking framework for unit tests", 15000, "Java"),
    GitHubRepository(23, "junit-team/junit5", "The 5th major version of the programmer-friendly testing framework", 6000, "Java"),
    GitHubRepository(24, "google/truth", "Fluent assertions for Java and Android", 3000, "Java"),
    GitHubRepository(25, "cashapp/turbine", "A small testing library for kotlinx.coroutines Flow", 2000, "Kotlin"),
    GitHubRepository(26, "arrow-kt/arrow", "Functional companion to Kotlin's Standard Library", 6000, "Kotlin"),
    GitHubRepository(27, "ktorio/ktor", "Framework for quickly creating connected applications", 12000, "Kotlin"),
    GitHubRepository(28, "square/moshi", "A modern JSON library for Kotlin and Java", 9000, "Kotlin"),
    GitHubRepository(29, "google/accompanist", "A collection of extension libraries for Jetpack Compose", 7000, "Kotlin"),
    GitHubRepository(30, "chrisbanes/snapper", "A snapping fling behavior for Jetpack Compose", 500, "Kotlin"),
    GitHubRepository(31, "skydoves/landscapist", "Jetpack Compose image loading library", 2000, "Kotlin"),
    GitHubRepository(32, "android/compose-samples", "Official Jetpack Compose samples", 18000, "Kotlin"),
    GitHubRepository(33, "google/accompanist-permissions", "A library for handling permissions in Compose", 7000, "Kotlin"),
    GitHubRepository(34, "realm/realm-kotlin", "Kotlin Multiplatform and Android SDK for the Realm Mobile Database", 1000, "Kotlin"),
    GitHubRepository(35, "sqldelight/sqldelight", "Generates typesafe Kotlin APIs from SQL", 6000, "Kotlin"),
    GitHubRepository(36, "cashapp/sqldelight", "Generates typesafe Kotlin APIs from SQL", 6000, "Kotlin"),
    GitHubRepository(37, "apollographql/apollo-kotlin", "A strongly-typed, caching GraphQL client for the JVM", 4000, "Kotlin"),
    GitHubRepository(38, "detekt/detekt", "Static code analysis for Kotlin", 6000, "Kotlin"),
    GitHubRepository(39, "pinterest/ktlint", "An anti-bikeshedding Kotlin linter with built-in formatter", 6000, "Kotlin"),
    GitHubRepository(40, "kotest/kotest", "Powerful, elegant and flexible test framework for Kotlin", 4000, "Kotlin"),
    GitHubRepository(41, "mockk/mockk", "mocking library for Kotlin", 5000, "Kotlin"),
    GitHubRepository(42, "Kodein-Framework/Kodein-DI", "Painless Kotlin Dependency Injection", 3000, "Kotlin"),
    GitHubRepository(43, "JetBrains/Exposed", "Kotlin SQL Framework", 8000, "Kotlin"),
    GitHubRepository(44, "javalin/javalin", "A simple and modern Java and Kotlin web framework", 7000, "Kotlin"),
    GitHubRepository(45, "http4k/http4k", "The Functional toolkit for Kotlin HTTP applications", 3000, "Kotlin"),
    GitHubRepository(46, "kittinunf/fuel", "The easiest HTTP networking library for Kotlin/Android", 4000, "Kotlin"),
    GitHubRepository(47, "Kotlin/dokka", "Documentation Engine for Kotlin", 3000, "Kotlin"),
    GitHubRepository(48, "touchlab/Kermit", "Kotlin Multiplatform centralized logging utility", 1000, "Kotlin"),
    GitHubRepository(49, "AAkira/Napier", "Logging library for Kotlin Multiplatform", 500, "Kotlin"),
    GitHubRepository(50, "russhwolf/multiplatform-settings", "Kotlin Multiplatform library for saving simple key-value data", 1000, "Kotlin")
)
