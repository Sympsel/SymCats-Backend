package com.sympsel.symcats.model.request

/**
 * 创建宠物分类请求
 */
data class PetCategoryRequest(
    val name: String,
    val description: String? = null,
    val iconUrl: String? = null,
    val sortOrder: Int = 0,
    val enabled: Boolean = true
)
