package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.repository.DocumentRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RemoveDocumentTest {

    private lateinit var repository: DocumentRepository
    private lateinit var removeDocument: RemoveDocument

    @Before
    fun setup() {
        repository = mockk()
        removeDocument = RemoveDocument(repository)
    }

    @Test
    fun invoke_returnsSuccess() = runTest {
        coEvery { repository.removeDocument("id1") } returns Result.Success(true)

        val result = removeDocument("id1")

        assertTrue(result is Result.Success)
        assertTrue((result as Result.Success).data)
    }

    @Test
    fun invoke_whenNotFound_returnsError() = runTest {
        coEvery { repository.removeDocument("missing") } returns Result.Error(com.yape.docvault.app.core.errors.Failure.DocumentNotFound())

        val result = removeDocument("missing")

        assertTrue(result is Result.Error)
    }
}
