package com.sympsel.symcats.model.enums

enum class Gender {
    MALE,
    FEMALE,
    UNKNOWN
}

/**
 * 用户权限
 */
enum class UserRole {
    USER,
    ADMIN
}

/**
 * 用户状态
 */
enum class UserStatus {
    ACTIVE, // 正常
    DISABLED // 封禁
}
