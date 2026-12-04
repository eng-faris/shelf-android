package com.example.shelfandroid.data

/** The in-memory repository, held to the same promises as the real one. */
class InMemoryBookRepositoryContractTest : BookRepositoryContractTest() {
    override fun newRepository(): BookRepository = InMemoryBookRepository()
}
