/*
 * MIT License
 *
 * Copyright (c) 2026 stringdotjar
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.flixelgdx.intellij.toml

import org.toml.lang.psi.TomlArray
import org.toml.lang.psi.TomlFile
import org.toml.lang.psi.TomlInlineTable
import org.toml.lang.psi.TomlKeyValue

/**
 * One entry of the `[libraries]` table.
 *
 * @property alias the name of the entry, such as `flixelgdx-core`.
 * @property module `group:artifact`, or an empty string when the entry does not say.
 * @property version the version written in the entry, or an empty string when it uses a reference.
 * @property versionRef the key in `[versions]` that the entry points at, or an empty string.
 */
data class CatalogLibrary(val alias: String, val module: String, val version: String, val versionRef: String)

/**
 * Reads and plans changes to the version catalog of a game, `gradle/libs.versions.toml`.
 *
 * The catalog is where every library of the game is listed. Modules do not name libraries directly; they use a
 * bundle, such as `libs.bundles.core` in `core/build.gradle.kts`. Think of `[libraries]` as the pantry and each bundle
 * as the shopping list of one kitchen. The `[versions]` table holds the versions they share, such as the framework's.
 *
 * Every change is planned as [TextEdit]s with [TomlEdits], so the comments and layout of the file are kept. Read the
 * catalog inside a read action.
 *
 * Example:
 * ```
 * val catalog = VersionCatalog(tomlFile)
 * val edits = catalog.setVersion(VersionCatalog.FRAMEWORK_VERSION, "0.8.0")
 * TomlEdits.apply(document, edits)
 * ```
 */
class VersionCatalog(private val file: TomlFile) {

  /** Every entry of `[libraries]`, in file order. */
  fun libraries(): List<CatalogLibrary> = TomlEdits.entries(file, LIBRARIES).map(::library)

  /** The names of the bundles in `[bundles]`, in file order. */
  fun bundles(): List<String> = TomlEdits.entries(file, BUNDLES).map { TomlEdits.keyName(it.key) }

  /** The aliases listed in the bundle [name], or an empty list when there is no such bundle. */
  fun bundle(name: String): List<String> =
    (TomlEdits.entry(file, BUNDLES, name)?.value as? TomlArray)?.let(TomlEdits::strings).orEmpty()

  /** The version stored under [key] in `[versions]`, or `null` when there is none. */
  fun version(key: String): String? = TomlEdits.string(TomlEdits.entry(file, VERSIONS, key)?.value)

  /** Plans setting `[versions] key` to [value], or returns an empty list when the catalog has no such version. */
  fun setVersion(key: String, value: String): List<TextEdit> =
    TomlEdits.entry(file, VERSIONS, key)?.let { listOf(TomlEdits.setString(it, value)) }.orEmpty()

  private fun library(entry: TomlKeyValue): CatalogLibrary {
    val alias = TomlEdits.keyName(entry.key)
    val value = entry.value
    TomlEdits.string(value)?.let { text ->
      val parts = text.split(':')
      return CatalogLibrary(alias, parts.take(2).joinToString(":"), parts.getOrElse(2) { "" }, "")
    }
    val table = value as? TomlInlineTable ?: return CatalogLibrary(alias, "", "", "")
    val fields = table.entries.associate { TomlEdits.keyName(it.key) to it.value }
    val module = TomlEdits.string(fields["module"])
      ?: listOfNotNull(TomlEdits.string(fields["group"]), TomlEdits.string(fields["name"]))
        .takeIf { it.size == 2 }?.joinToString(":")
      ?: ""
    val versionValue = fields["version"]
    val ref = TomlEdits.string(fields["version.ref"])
      ?: (versionValue as? TomlInlineTable)?.entries
        ?.firstOrNull { TomlEdits.keyName(it.key) == "ref" }?.let { TomlEdits.string(it.value) }
      ?: ""
    return CatalogLibrary(alias, module, TomlEdits.string(versionValue).orEmpty(), ref)
  }

  companion object {
    /** Where the catalog lives, relative to the project folder. */
    const val PATH = "gradle/libs.versions.toml"

    /** The `[versions]` key of the framework. */
    const val FRAMEWORK_VERSION = "flixelgdx"

    /** The `[versions]` key of the Kotlin extension of the framework. */
    const val KTX_VERSION = "flixelgdx-ktx"

    private const val VERSIONS = "versions"
    private const val LIBRARIES = "libraries"
    private const val BUNDLES = "bundles"
  }
}
