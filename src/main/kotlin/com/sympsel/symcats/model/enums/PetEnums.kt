package com.sympsel.symcats.model.enums

/**
 * 宠物当前健康观察级别。
 */
enum class PetHealthStatus {
    HEALTHY,
    OBSERVATION, // 需要观察
    TREATMENT // 需要治疗
}

/**
 * 宠物从草稿到待领养、已领养或下线的发布状态。
 */
enum class PetStatus {
    DRAFT, // 草稿
    AVAILABLE, // 可用
    ADOPTED, //  已收养
    OFFLINE // 过期
}
