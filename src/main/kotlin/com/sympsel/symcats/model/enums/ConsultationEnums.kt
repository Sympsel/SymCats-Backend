package com.sympsel.symcats.model.enums

/**
 * 咨询内容所属主题。
 */
enum class ConsultationCategory {
    ADOPTION, // 收养
    PET_CARE, // 宠物护理
    ACCOUNT, // 账户相关
    OTHER // 其他
}

/**
 * 咨询可被公开检索还是仅本人和管理员查看。
 */
enum class ConsultationVisibility {
    PUBLIC,
    PRIVATE
}

/**
 * 咨询处理生命周期状态。
 */
enum class ConsultationStatus {
    PENDING,
    ANSWERED, // 已阅并回答
    CLOSED // 关闭
}
