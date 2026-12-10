package com.sympsel.symcats.model.response

/**
 * 管理端仪表盘核心运营指标。
 */
data class DashboardSummary(
    val availablePetCount: Long,
    val adoptedPetCount: Long,
    val pendingApplicationCount: Long,
    val pendingConsultationCount: Long,
    val activeUserCount: Long
)
