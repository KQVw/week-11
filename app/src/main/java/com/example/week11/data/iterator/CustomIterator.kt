package com.example.week11.data.iterator

interface CustomIterator<T> {
    fun hasNext(): Boolean
    fun next(): T
}
