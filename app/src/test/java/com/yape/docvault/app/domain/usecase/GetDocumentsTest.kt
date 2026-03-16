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
class GetDocumentsTest {

    private lateinit var repository: DocumentRepository
    private lateinit var getDocuments: GetDocuments

    @Before
    fun setup() {
        repository = mockk()
        getDocuments = GetDocuments(repository)
    }

    @Test
    fun invoke_returnsSuccessWithList() = runTest {
        val list = listOf(
            DocumentEntity("1", "Doc1", DocumentType.IMAGE, 1000L),
            DocumentEntity("2", "Doc2", DocumentType.PDF, 2000L),
        )
        coEvery { repository.getDocuments(null) } returns Result.Success(list)

        val result = getDocuments(null)

        assertTrue(result is Result.Success)
        assertEquals(2, (result as Result.Success).data.size)
        assertEquals("Doc1", result.data[0].name)
    }

    @Test
    fun invoke_withFilter_returnsFilteredList() = runTest {
        val list = listOf(DocumentEntity("1", "Doc1", DocumentType.IMAGE, 1000L))
        coEvery { repository.getDocuments(DocumentType.IMAGE) } returns Result.Success(list)

        val result = getDocuments(DocumentType.IMAGE)

        assertTrue(result is Result.Success)
        assertEquals(1, (result as Result.Success).data.size)
        assertEquals(DocumentType.IMAGE, result.data[0].type)
    }

    @Test
    fun invoke_whenRepositoryFails_returnsError() = runTest {
        coEvery { repository.getDocuments(null) } returns Result.Error(com.yape.docvault.app.core.errors.Failure.Storage("error"))

        val result = getDocuments(null)

        assertTrue(result is Result.Error)
    }
}
