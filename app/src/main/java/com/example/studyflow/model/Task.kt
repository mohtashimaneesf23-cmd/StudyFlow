package com.example.studyflow.model

data class Task(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var priority: String = "Medium",
    var isCompleted: Boolean = false,
    var userId: String = "",
    var createdAt: Long = System.currentTimeMillis()
)
