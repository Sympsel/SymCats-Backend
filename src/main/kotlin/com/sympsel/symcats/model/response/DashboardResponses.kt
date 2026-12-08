package com.sympsel.symcats.model.response

data class DashboardSummary(
    val availablePetCount: Long,
    val adoptedPetCount: Long,
    val pendingApplicationCount: Long,
    val pendingConsultationCount: Long,
    val activeUserCount: Long
)
