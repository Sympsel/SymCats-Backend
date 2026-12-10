package com.sympsel.symcats.model.enums

/**
 * 领养人当前住房所有权类型。
 */
enum class HousingType {
    OWNED, // 拥有
    RENTED, // 租赁
    OTHER // 其他
}

/**
 * 领养申请生命周期状态。
 */
enum class AdoptionApplicationStatus {
    PENDING, // 待处理
    APPROVED, // 已同意
    REJECTED, // 已拒绝
    CANCELLED, // 已取消
    EXPIRED // 已过期
}
