package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.domain.repository.DocumentRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetDocumentByIdTest {

    private lateinit var repository: DocumentRepository
    private lateinit var getDocumentById: GetDocumentById

    @Before
    fun setup() {
        repository = mockk()
        getDocumentById = GetDocumentById(repository)
    }

    @Test
    fun invoke_returnsSuccess() = runTest {
        val entity = DocumentEntity("id1", "doc", DocumentType.IMAGE, 1000L)
        coEvery { repository.getDocumentById("id1") } returns Result.Success(entity)

        val result = getDocumentById("id1")

        assertTrue(result is Result.Success)
        assertEquals("id1", (result as Result.Success).data.id)
    }

    @Test
    fun invoke_whenNotFound_returnsError() = runTest {
        coEvery { repository.getDocumentById("missing") } returns Result.Error(com.yape.docvault.app.core.errors.Failure.DocumentNotFound())

        val result = getDocumentById("missing")

        assertTrue(result is Result.Error)
    }
}
