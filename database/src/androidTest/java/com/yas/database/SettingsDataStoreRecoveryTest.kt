package com.yas.database

import android.content.Context
import android.content.ContextWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yas.database.utils.settingsDataStore
import com.yasliks.database.data.SettingsData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.io.path.createTempDirectory

@RunWith(AndroidJUnit4::class)
class SettingsDataStoreRecoveryTest {
    @Test
    fun replacesCorruptedSettingsAndAllowsTheNextWrite() = runBlocking {
        val baseContext = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = createTempDirectory(directory = baseContext.cacheDir.toPath()).toFile()
        val context = object : ContextWrapper(baseContext) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = directory
        }
        try {
            val file = File(directory, "datastore/settings.db")
            check(file.parentFile?.mkdirs() == true)
            file.writeBytes(byteArrayOf(0x80.toByte()))

            val defaults = SettingsData.getDefaultInstance()
            assertEquals(defaults, context.settingsDataStore.data.first())
            assertEquals(defaults, file.inputStream().use { SettingsData.parseFrom(it) })

            context.settingsDataStore.updateData { it.toBuilder().setLastServerId(42).build() }
            assertEquals(42, file.inputStream().use { SettingsData.parseFrom(it).lastServerId })
        } finally {
            directory.deleteRecursively()
        }
    }
}
