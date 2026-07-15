package com.example.trackit.data.model

data class Application (
    val id : String ="",
    val company : String = "",
    val role : String = "",
    val portal : String  = "",
    val dateApplied: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val outreachDone : Boolean = false,
    val remarks : String = "",
    val status : AppStatus = AppStatus.APPLIED,
    val statusUpdatedAt : Long = System.currentTimeMillis(),
    val outreachNudgeSent : Boolean = false,
    val interviewFollowupNudgeSent : Boolean = false,
    val selectionFollowupNudgeSent: Boolean = false
)