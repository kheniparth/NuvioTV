package com.nuvio.tv.updater

import com.nuvio.tv.data.remote.dto.GitHubAssetDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AbiSelectorTest {
    @Test
    fun `single apk asset is chosen`() {
        val asset = apk("nuvio-tv-arm64-v8a.apk")
        assertEquals(asset, AbiSelector.chooseBestApkAsset(listOf(asset)))
    }

    @Test
    fun `non apk assets are ignored`() {
        assertNull(
            AbiSelector.chooseBestApkAsset(
                listOf(
                    GitHubAssetDto(
                        name = "notes.txt",
                        browserDownloadUrl = "https://example.test/notes.txt"
                    )
                )
            )
        )
    }

    @Test
    fun `universal apk preferred when device abi is unavailable`() {
        val arm = apk("nuvio-tv-arm64-v8a.apk")
        val universal = apk("nuvio-tv-universal.apk")
        // Unit tests leave Build.SUPPORTED_ABIS empty via returnDefaultValues, so universal wins.
        assertEquals(universal, AbiSelector.chooseBestApkAsset(listOf(arm, universal)))
    }

    private fun apk(name: String) = GitHubAssetDto(
        name = name,
        browserDownloadUrl = "https://example.test/$name",
        size = 1L
    )
}
