package dev.panuszewski.gradle

import dev.panuszewski.gradle.conventioncatalogs.ConventionCatalogScanner
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ConventionCatalogScannerSpec {

    @Test
    fun `should ignore project scripts when the checkout is under src`(@TempDir checkout: File) {
        val rootDir = checkout.resolve("src/build-logic").apply { mkdirs() }
        val subproject = rootDir.resolve("src-tools").apply { mkdirs() }
        rootDir.resolve("build.gradle.kts").createNewFile()
        rootDir.resolve("settings.gradle.kts").createNewFile()
        subproject.resolve("build.gradle.kts").createNewFile()
        val plugin = subproject.resolve("src/main/kotlin/convention.gradle.kts")
        plugin.parentFile.mkdirs()
        plugin.createNewFile()
        plugin.resolveSibling("Helper.kt").createNewFile()
        rootDir.resolve("unrelated/src").apply { mkdirs() }.resolve("other.gradle.kts").createNewFile()

        val scanned = ConventionCatalogScanner.scanForConventionPlugins(rootDir, listOf(rootDir, subproject))

        scanned shouldContainExactlyInAnyOrder listOf(plugin)
    }

    @Test
    fun `should only scan src directories`() {
        // given
        val rootDir = File("src/test/resources/scanner-tests")
        val projectDirs = listOf(rootDir, rootDir.resolve("subproject"), rootDir.resolve("a/b/c"))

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
            "a/b/c/src/foo.gradle.kts",
        )
    }
}
