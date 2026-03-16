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
class AddDocumentTest {

    private lateinit var repository: DocumentRepository
    private lateinit var addDocument: AddDocument

    @Before
    fun setup() {
        repository = mockk()
        addDocument = AddDocument(repository)
    }

    @Test
    fun invoke_returnsSuccessWithEntity() = runTest {
        val entity = DocumentEntity("id1", "photo.jpg", DocumentType.IMAGE, 1000L, "Street 1")
        coEvery {
            repository.addDocument("photo.jpg", DocumentType.IMAGE, any(), null)
        } returns Result.Success(entity)

        val result = addDocument("photo.jpg", DocumentType.IMAGE, byteArrayOf(1, 2, 3), null)

        assertTrue(result is Result.Success)
        assertEquals("id1", (result as Result.Success).data.id)
        assertEquals("photo.jpg", result.data.name)
        assertEquals("Street 1", result.data.locationStreet)
    }

    @Test
    fun invoke_withLocation_returnsSuccess() = runTest {
        val entity = DocumentEntity("id2", "doc.pdf", DocumentType.PDF, 2000L, "Calle Principal")
        coEvery {
            repository.addDocument("doc.pdf", DocumentType.PDF, any(), "Calle Principal")
        } returns Result.Success(entity)

        val result = addDocument("doc.pdf", DocumentType.PDF, byteArrayOf(4, 5, 6), "Calle Principal")

        assertTrue(result is Result.Success)
        assertEquals("Calle Principal", (result as Result.Success).data.locationStreet)
    }

    @Test
    fun invoke_whenRepositoryFails_returnsError() = runTest {
        coEvery {
            repository.addDocument(any(), any(), any(), any())
        } returns Result.Error(com.yape.docvault.app.core.errors.Failure.Encryption("fail"))

        val result = addDocument("x", DocumentType.IMAGE, byteArrayOf(), null)

        assertTrue(result is Result.Error)
    }
}
