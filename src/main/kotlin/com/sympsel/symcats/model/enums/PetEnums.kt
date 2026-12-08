package com.sympsel.symcats.model.enums

/**
 * 宠物健康状态
 */
enum class PetHealthStatus {
    HEALTHY,
    OBSERVATION, // 需要观察
    TREATMENT // 需要治疗
}

/**
 * 宠物状态
 */
enum class PetStatus {
    DRAFT, // 草稿
    AVAILABLE, // 可用
    ADOPTED, //  已收养
    OFFLINE // 过期
}
