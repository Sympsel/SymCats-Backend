package com.sympsel.symcats.model.response

/**
 * 仪表板概览
 */
data class DashboardSummary(
    val availablePetCount: Long,
    val adoptedPetCount: Long,
    val pendingApplicationCount: Long,
    val pendingConsultationCount: Long,
    val activeUserCount: Long
)
