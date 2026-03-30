package com.example.week11.data.repository

import com.example.week11.domain.model.SoccerEntity

class DuplicateEntityException(id: String) :
    IllegalStateException("An entity with id '$id' already exists in the repository.")

open class Repository<T : SoccerEntity>(
    initialItems: Iterable<T> = emptyList(),
) {
    private val items = mutableListOf<T>()

    init {
        addAll(initialItems)
    }

    fun getAll(): List<T> = items.toList()

    open fun add(item: T) {
        if (items.any { existingItem -> existingItem.id == item.id }) {
            throw DuplicateEntityException(item.id)
        }
        items.add(item)
    }

    fun addAll(newItems: Iterable<T>) {
        newItems.forEach(::add)
    }

    fun filter(predicate: (T) -> Boolean): List<T> = items.filter(predicate)

    fun findById(id: String): T? {
        val normalizedId = id.trim()
        require(normalizedId.isNotEmpty()) { "Entity id must not be blank." }
        return items.firstOrNull { item -> item.id == normalizedId }
    }

    fun size(): Int = items.size
}
