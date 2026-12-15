package com.lisss79.smt2sdk.data.model.response

interface Domainable<out T> {
    fun toDomain(): T
}