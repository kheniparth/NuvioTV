package com.nuvio.tv.updater

import com.nuvio.tv.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BuildConfigGithubRepoTest {
    @Test
    fun `full debug build points updater at the fork not upstream`() {
        assertEquals("kheniparth", BuildConfig.GITHUB_OWNER)
        assertEquals("NuvioTV", BuildConfig.GITHUB_REPO)
        assertNotEquals("NuvioMedia", BuildConfig.GITHUB_OWNER)
    }
}
