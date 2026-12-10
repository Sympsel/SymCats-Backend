package com.sympsel.symcats.model.enums

/**
 * 用户性别展示分类。
 */
enum class Gender {
    MALE,
    FEMALE,
    UNKNOWN
}

/**
 * 系统访问角色。
 */
enum class UserRole {
    USER,
    ADMIN
}

/**
 * 账号是否允许登录和使用。
 */
enum class UserStatus {
    ACTIVE, // 正常
    DISABLED // 封禁
}
