package pl.kacper.misterski.rangestats.strings

import org.junit.Test
import java.io.File
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val REPO_ROOT_PROPERTY = "repo.rootDir"
private const val BUILD_DIR_NAME = "build"
private const val ESCAPED_APOSTROPHE = "\\'"
private const val ESCAPED_PERCENT = "%%"
private val SCANNED_DIRS = listOf("core", "feature", "composeApp")
private val STRINGS_XML_PATH = Regex(".*/src/commonMain/composeResources/values[^/]*/strings\\.xml")

class StringsXmlEscapesTest {
    @Test
    fun `should find strings xml files under the repo root`() {
        // Given
        val repoRoot = repoRoot()

        // When
        val actual = stringsXmlFiles(repoRoot)

        // Then
        assertTrue(actual.isNotEmpty(), "No strings.xml files found under ${repoRoot.absolutePath}")
    }

    @Test
    fun `should not contain escaped apostrophe in any strings xml`() {
        // Given
        val repoRoot = repoRoot()

        // When
        val actual = findOccurrences(repoRoot, ESCAPED_APOSTROPHE)

        // Then
        assertTrue(actual.isEmpty(), failureMessage(ESCAPED_APOSTROPHE, actual))
    }

    @Test
    fun `should not contain escaped percent in any strings xml`() {
        // Given
        val repoRoot = repoRoot()

        // When
        val actual = findOccurrences(repoRoot, ESCAPED_PERCENT)

        // Then
        assertTrue(actual.isEmpty(), failureMessage(ESCAPED_PERCENT, actual))
    }

    private fun repoRoot(): File {
        val path = System.getProperty(REPO_ROOT_PROPERTY)
        return File(assertNotNull(path, "System property $REPO_ROOT_PROPERTY is not set"))
    }

    private fun stringsXmlFiles(repoRoot: File): List<File> =
        SCANNED_DIRS.flatMap { dir ->
            repoRoot
                .resolve(dir)
                .walkTopDown()
                .onEnter { it.name != BUILD_DIR_NAME }
                .filter { it.isFile && STRINGS_XML_PATH.matches(it.invariantSeparatorsPath) }
                .toList()
        }

    private fun findOccurrences(
        repoRoot: File,
        escape: String,
    ): List<String> =
        stringsXmlFiles(repoRoot).flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                if (escape in line) {
                    "${file.relativeTo(repoRoot).invariantSeparatorsPath}:${index + 1}: ${line.trim()}"
                } else {
                    null
                }
            }
        }

    private fun failureMessage(
        escape: String,
        occurrences: List<String>,
    ): String = "Compose Resources does not unescape $escape. Found in:\n${occurrences.joinToString("\n")}"
}
