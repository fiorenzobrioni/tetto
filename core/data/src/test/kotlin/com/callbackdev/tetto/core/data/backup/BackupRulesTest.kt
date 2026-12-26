package com.callbackdev.tetto.core.data.backup

import com.callbackdev.tetto.core.data.db.TettoDatabase
import com.callbackdev.tetto.core.data.prefs.UserPreferencesDataSource
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** What Settings says of Android's backup, held to the rules Android reads (PLANNING.md §5). */
class BackupRulesTest {
    private val rules =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(backupRules()).documentElement

    @Test
    fun `the backup carries the caps and the settings, and nothing else`() {
        val carried = listOf(
            TettoDatabase.NAME,
            "${TettoDatabase.NAME}-wal",
            "datastore/${UserPreferencesDataSource.FILE_NAME}.preferences_pb",
        )
        assertThat(paths("cloud-backup")).containsExactlyElementsIn(carried)
        assertThat(paths("device-transfer")).containsExactlyElementsIn(carried)
    }

    @Test
    fun `the cloud copy is made only when it can be encrypted`() {
        val cloud = rules.getElementsByTagName("cloud-backup").item(0) as Element
        assertThat(cloud.getAttribute("disableIfNoEncryptionCapabilities")).isEqualTo("true")
    }

    private fun paths(section: String): List<String> {
        val nodes = (rules.getElementsByTagName(section).item(0) as Element).getElementsByTagName("include")
        return (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("path") }
    }

    /** The app's backup rules, found from this module's folder, where the unit tests run. */
    private fun backupRules(): File {
        val relative = "app/src/main/res/xml/data_extraction_rules.xml"
        return generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, relative) }.first { it.isFile }
    }
}
