package dev.panuszewski.gradle

import dev.panuszewski.gradle.conventioncatalogs.ConventionCatalogScanner
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import org.junit.jupiter.api.Test
import java.io.File

class ConventionCatalogScannerSpec {

    @Test
    fun `should only scan src directories`() {
        // given
        val rootDir = File("src/test/resources/scanner-tests/test-1")
        val projectDirs = listOf(
            rootDir,
            rootDir.resolve("subproject"),
            rootDir.resolve("src-tools"),
            rootDir.resolve("a/b/c"),
        )

        // when
        val scannedPaths = ConventionCatalogScanner.scanForConventionPlugins(rootDir, projectDirs)
            .map { it.relativeTo(rootDir).invariantSeparatorsPath }

        // then
        scannedPaths shouldContainExactlyInAnyOrder listOf(
            "src/foo.gradle.kts",
            "src/main/kotlin/foo.gradle.kts",
            "src/customSourceSet/foo.gradle.kts",
            "subproject/src/foo.gradle.kts",
            "subproject/src/main/kotlin/foo.gradle.kts",
            "subproject/src/customSourceSet/foo.gradle.kts",
            "src-tools/src/main/kotlin/foo.gradle.kts",
            "a/b/c/src/foo.gradle.kts",
        )
    }

    @Test
    fun `should ignore project buildscripts when the checkout is under src`() {
        // given
        val rootDir = File("src/test/resources/scanner-tests/test-2/src/build-logic")
        val projectDirs = listOf(rootDir)

        // when
        val scannedPaths = ConventionCatalogScanner.scanForConventionPlugins(rootDir, projectDirs)
            .map { it.relativeTo(rootDir).invariantSeparatorsPath }

        // then
        scannedPaths shouldContainExactlyInAnyOrder listOf(
            "src/main/kotlin/convention.gradle.kts",
        )
    }
}
