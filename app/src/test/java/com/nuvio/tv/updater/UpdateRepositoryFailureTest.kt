package com.nuvio.tv.updater

import com.nuvio.tv.data.remote.api.GitHubReleaseApi
import com.nuvio.tv.data.remote.dto.GitHubReleaseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class UpdateRepositoryFailureTest {
    @Test
    fun `non 2xx github response becomes failure without throwing out`() = runBlocking {
        val api = mockk<GitHubReleaseApi>()
        coEvery { api.getReleases(any(), any(), any()) } returns Response.error(
            500,
            "boom".toResponseBody(null)
        )
        val result = UpdateRepository(api).getLatestUpdate(UpdateChannel.BETA)
        assertTrue(result.isFailure)
    }

    @Test
    fun `empty github body becomes failure without throwing out`() = runBlocking {
        val api = mockk<GitHubReleaseApi>()
        coEvery { api.getLatestRelease(any(), any()) } returns Response.success<GitHubReleaseDto>(null)
        val result = UpdateRepository(api).getLatestUpdate(UpdateChannel.STABLE)
        assertTrue(result.isFailure)
    }
}
