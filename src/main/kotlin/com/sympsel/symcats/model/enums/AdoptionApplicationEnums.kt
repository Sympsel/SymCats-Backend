package com.sympsel.symcats.model.enums

/**
 * 房屋类型
 */
enum class HousingType {
    OWNED, // 拥有
    RENTED, // 租赁
    OTHER // 其他
}

/**
 * 收养申请状态
 */
enum class AdoptionApplicationStatus {
    PENDING, // 待处理
    APPROVED, // 已同意
    REJECTED, // 已拒绝
    CANCELLED, // 已取消
    EXPIRED // 已过期
}
