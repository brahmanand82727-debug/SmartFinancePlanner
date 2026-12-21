package com.smartfinance.planner.domain.prep.model

data class Person(
    val id: Long = 0,
    val name: String,
    val note: String = "",
    val updatedAt: Long = 0
)

data class TalkingPoint(
    val id: Long = 0,
    val personId: Long,
    val content: String,
    val isDiscussed: Boolean = false,
    val category: String = "General",
    val createdAt: Long = 0
)