package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.model.response.DashboardSummary
import com.sympsel.symcats.service.DashboardService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 管理员仪表盘汇总接口。
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
class DashboardController(
    private val dashboardService: DashboardService
) {
    /**
     * 返回宠物、申请、咨询和用户运营统计。
     */
    @GetMapping("/summary")
    fun getSummary(): ApiResponse<DashboardSummary> =
        ApiResponse.success(dashboardService.getSummary())
}
