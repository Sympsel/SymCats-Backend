package com.sympsel.symcats.model.enums

/**
 * 咨询类别
 */
enum class ConsultationCategory {
    ADOPTION, // 收养
    PET_CARE, // 宠物护理
    ACCOUNT, // 账户相关
    OTHER // 其他
}

/**
 * 咨询可见性
 */
enum class ConsultationVisibility {
    PUBLIC,
    PRIVATE
}

/**
 * 咨询状态
 */
enum class ConsultationStatus {
    PENDING,
    ANSWERED, // 已阅并回答
    CLOSED // 关闭
}
