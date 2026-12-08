package com.sympsel.symcats.mapper

import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.HousingType
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.response.AdoptionApplication
import com.sympsel.symcats.model.response.Announcement
import com.sympsel.symcats.model.response.Consultation
import com.sympsel.symcats.model.response.ConsultationReply
import com.sympsel.symcats.model.response.Pet
import com.sympsel.symcats.model.response.PetBrief
import com.sympsel.symcats.model.response.PetCategory
import com.sympsel.symcats.model.response.PetCategoryBrief
import com.sympsel.symcats.model.response.UserBrief
import com.sympsel.symcats.model.response.UserResponse
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicLong

/**
 * 用于测试的假数据
 * TODO 改为从数据库读取
 */
@Component
class MockDataMapper {
    val currentUserId = "1839200012345678901"
    val adminUserId = "1839200012345678999"

    val users = linkedMapOf<String, MockUserAccount>()
    val categories = linkedMapOf<String, PetCategory>()
    val pets = linkedMapOf<String, Pet>()
    val adoptionApplications = linkedMapOf<String, AdoptionApplication>()
    val announcements = linkedMapOf<String, Announcement>()
    val consultations = linkedMapOf<String, Consultation>()

    private val idSequence = AtomicLong(1839200012345679600)

    init {
        seedUsers()
        seedCategories()
        seedPets()
        seedAdoptionApplications()
        seedAnnouncements()
        seedConsultations()
    }

    fun currentUser(): MockUserAccount = users.getValue(currentUserId)

    fun adminUser(): MockUserAccount = users.getValue(adminUserId)

    fun findUserByAccount(account: String): MockUserAccount? =
        users.values.firstOrNull {
            it.profile.username.equals(account, ignoreCase = true) ||
                it.profile.phone == account ||
                it.profile.email.equals(account, ignoreCase = true)
        }

    fun nextId(): String = idSequence.incrementAndGet().toString()

    fun categoryView(category: PetCategory): PetCategory =
        category.copy(petCount = pets.values.count { it.category.id == category.id })

    fun currentUserBrief(): UserBrief =
        currentUser().profile.let {
            UserBrief(it.id, it.nickname, it.avatarUrl, it.role)
        }

    fun adminBrief(): UserBrief =
        adminUser().profile.let {
            UserBrief(it.id, it.nickname, it.avatarUrl, it.role)
        }

    private fun seedUsers() {
        users[currentUserId] = MockUserAccount(
            profile = UserResponse(
                id = currentUserId,
                username = "petlover",
                nickname = "小爱",
                phone = "13800138000",
                email = "petlover@example.com",
                avatarUrl = null,
                gender = Gender.FEMALE,
                bio = "有稳定住所和养宠经验",
                role = UserRole.USER,
                status = UserStatus.ACTIVE,
                lastLoginAt = "2026-12-07 09:30:00",
                createdAt = "2026-10-01 10:00:00",
                updatedAt = "2026-12-07 09:30:00"
            ),
            password = "Pet@123456"
        )
        users["1839200012345678902"] = MockUserAccount(
            profile = UserResponse(
                id = "1839200012345678902",
                username = "lindaxiao",
                nickname = "林晓",
                phone = "13900139000",
                email = "linda@example.com",
                avatarUrl = null,
                gender = Gender.FEMALE,
                bio = "喜欢猫，希望给它稳定的家。",
                role = UserRole.USER,
                status = UserStatus.ACTIVE,
                lastLoginAt = "2026-12-06 19:20:00",
                createdAt = "2026-11-02 14:30:00",
                updatedAt = "2026-12-06 19:20:00"
            ),
            password = "Pet@123456"
        )
        users["1839200012345678903"] = MockUserAccount(
            profile = UserResponse(
                id = "1839200012345678903",
                username = "wangxm",
                nickname = "王小满",
                phone = "13700137000",
                email = "wangxm@example.com",
                avatarUrl = null,
                gender = Gender.MALE,
                bio = "周末喜欢带狗散步。",
                role = UserRole.USER,
                status = UserStatus.ACTIVE,
                lastLoginAt = "2026-12-05 08:50:00",
                createdAt = "2026-11-08 11:10:00",
                updatedAt = "2026-12-05 08:50:00"
            ),
            password = "Pet@123456"
        )
        users["1839200012345678904"] = MockUserAccount(
            profile = UserResponse(
                id = "1839200012345678904",
                username = "disabled_user",
                nickname = "已停用用户",
                phone = "13600136000",
                email = "disabled@example.com",
                avatarUrl = null,
                gender = Gender.UNKNOWN,
                bio = null,
                role = UserRole.USER,
                status = UserStatus.DISABLED,
                lastLoginAt = null,
                createdAt = "2026-11-10 16:40:00",
                updatedAt = "2026-12-01 10:00:00"
            ),
            password = "Pet@123456"
        )
        users[adminUserId] = MockUserAccount(
            profile = UserResponse(
                id = adminUserId,
                username = "admin",
                nickname = "平台管理员",
                phone = "13500135000",
                email = "admin@symcats.local",
                avatarUrl = null,
                gender = Gender.UNKNOWN,
                bio = "平台运营与审核账号",
                role = UserRole.ADMIN,
                status = UserStatus.ACTIVE,
                lastLoginAt = "2026-12-07 08:00:00",
                createdAt = "2026-09-01 09:00:00",
                updatedAt = "2026-12-07 08:00:00"
            ),
            password = "Admin@123456"
        )
    }

    private fun seedCategories() {
        val now = "2026-12-05 10:30:00"
        categories["1839200012345679001"] = PetCategory(
            id = "1839200012345679001",
            name = "猫咪",
            description = "适合家庭饲养的猫科宠物",
            iconUrl = "/uploads/2026/12/cat.png",
            sortOrder = 1,
            enabled = true,
            createdAt = now,
            updatedAt = now
        )
        categories["1839200012345679002"] = PetCategory(
            id = "1839200012345679002",
            name = "狗狗",
            description = "需要陪伴与规律户外活动的犬类宠物",
            iconUrl = "/uploads/2026/12/dog.png",
            sortOrder = 2,
            enabled = true,
            createdAt = now,
            updatedAt = now
        )
        categories["1839200012345679003"] = PetCategory(
            id = "1839200012345679003",
            name = "兔子",
            description = "安静、适合室内固定区域活动的小宠",
            iconUrl = "/uploads/2026/12/rabbit.png",
            sortOrder = 3,
            enabled = true,
            createdAt = now,
            updatedAt = now
        )
        categories["1839200012345679004"] = PetCategory(
            id = "1839200012345679004",
            name = "历史分类",
            description = "仅供管理端联调使用的停用分类",
            iconUrl = null,
            sortOrder = 4,
            enabled = false,
            createdAt = now,
            updatedAt = now
        )
    }

    private fun seedPets() {
        pets["1839200012345679101"] = Pet(
            id = "1839200012345679101",
            name = "团子",
            category = PetCategoryBrief("1839200012345679001", "猫咪"),
            breed = "中华田园猫",
            gender = Gender.FEMALE,
            ageMonths = 10,
            weightKg = 3.6,
            color = "橘白",
            healthStatus = PetHealthStatus.HEALTHY,
            vaccinated = true,
            sterilized = false,
            description = "亲人、活泼，已经适应室内生活。喜欢晒太阳，也愿意主动靠近人。",
            adoptionRequirements = "有稳定住所，全家同意领养；接受首次家访和后续线上回访，不散养、不弃养。",
            coverUrl = "/uploads/2026/12/tuanzi-cover.jpg",
            imageUrls = listOf("/uploads/2026/12/tuanzi-1.jpg", "/uploads/2026/12/tuanzi-2.jpg"),
            status = PetStatus.AVAILABLE,
            createdAt = "2026-12-05 10:30:00",
            updatedAt = "2026-12-06 09:20:00"
        )
        pets["1839200012345679102"] = Pet(
            id = "1839200012345679102",
            name = "豆包",
            category = PetCategoryBrief("1839200012345679002", "狗狗"),
            breed = "柯基",
            gender = Gender.MALE,
            ageMonths = 24,
            weightKg = 10.2,
            color = "黄白",
            healthStatus = PetHealthStatus.HEALTHY,
            vaccinated = true,
            sterilized = true,
            description = "性格热情，喜欢散步和玩球，对陌生人也很友好。",
            adoptionRequirements = "每天至少两次户外活动，有稳定时间陪伴，不接受长期笼养。",
            coverUrl = "/uploads/2026/12/doubao-cover.jpg",
            imageUrls = listOf("/uploads/2026/12/doubao-1.jpg"),
            status = PetStatus.AVAILABLE,
            createdAt = "2026-12-04 15:20:00",
            updatedAt = "2026-12-06 10:00:00"
        )
        pets["1839200012345679103"] = Pet(
            id = "1839200012345679103",
            name = "奶昔",
            category = PetCategoryBrief("1839200012345679001", "猫咪"),
            breed = "布偶猫",
            gender = Gender.FEMALE,
            ageMonths = 8,
            weightKg = 2.8,
            color = "海双",
            healthStatus = PetHealthStatus.OBSERVATION,
            vaccinated = true,
            sterilized = false,
            description = "安静慢热，熟悉环境后会主动撒娇，适合有耐心的领养人。",
            adoptionRequirements = "环境安静，有独立生活空间；需继续跟进皮肤观察情况。",
            coverUrl = "/uploads/2026/12/naixi-cover.jpg",
            imageUrls = listOf("/uploads/2026/12/naixi-1.jpg"),
            status = PetStatus.AVAILABLE,
            createdAt = "2026-12-03 11:10:00",
            updatedAt = "2026-12-05 14:00:00"
        )
        pets["1839200012345679104"] = Pet(
            id = "1839200012345679104",
            name = "雪球",
            category = PetCategoryBrief("1839200012345679003", "兔子"),
            breed = "垂耳兔",
            gender = Gender.MALE,
            ageMonths = 12,
            weightKg = 1.9,
            color = "奶油白",
            healthStatus = PetHealthStatus.HEALTHY,
            vaccinated = false,
            sterilized = true,
            description = "安静亲人，饮食规律，喜欢在固定区域活动。",
            adoptionRequirements = "需要安全围栏和每日新鲜牧草，不接受散放于无人看管区域。",
            coverUrl = "/uploads/2026/12/xueqiu-cover.jpg",
            imageUrls = listOf("/uploads/2026/12/xueqiu-1.jpg"),
            status = PetStatus.AVAILABLE,
            createdAt = "2026-12-02 16:30:00",
            updatedAt = "2026-12-05 09:00:00"
        )
        pets["1839200012345679105"] = Pet(
            id = "1839200012345679105",
            name = "米粒",
            category = PetCategoryBrief("1839200012345679001", "猫咪"),
            breed = "中华田园猫",
            gender = Gender.MALE,
            ageMonths = 18,
            weightKg = 4.2,
            color = "狸花",
            healthStatus = PetHealthStatus.HEALTHY,
            vaccinated = true,
            sterilized = true,
            description = "已完成领养，用于展示已领养状态。",
            adoptionRequirements = "室内饲养，封窗，科学喂养。",
            coverUrl = "/uploads/2026/11/mili-cover.jpg",
            imageUrls = listOf("/uploads/2026/11/mili-1.jpg"),
            status = PetStatus.ADOPTED,
            createdAt = "2026-11-20 10:00:00",
            updatedAt = "2026-11-28 14:20:00"
        )
        pets["1839200012345679106"] = Pet(
            id = "1839200012345679106",
            name = "灰灰",
            category = PetCategoryBrief("1839200012345679003", "兔子"),
            breed = "侏儒兔",
            gender = Gender.UNKNOWN,
            ageMonths = 6,
            weightKg = 1.1,
            color = "灰色",
            healthStatus = PetHealthStatus.TREATMENT,
            vaccinated = false,
            sterilized = false,
            description = "草稿数据，正在补充健康记录。",
            adoptionRequirements = null,
            coverUrl = null,
            imageUrls = emptyList(),
            status = PetStatus.DRAFT,
            createdAt = "2026-12-07 08:40:00",
            updatedAt = "2026-12-07 08:40:00"
        )
    }

    private fun seedAdoptionApplications() {
        adoptionApplications["1839200012345679201"] = AdoptionApplication(
            id = "1839200012345679201",
            pet = PetBrief("1839200012345679102", "豆包", "/uploads/2026/12/doubao-cover.jpg"),
            applicant = UserBrief(currentUserId, "小爱", null, UserRole.USER),
            contactPhone = "13800138000",
            occupation = "软件工程师",
            housingType = HousingType.RENTED,
            familyAgreed = true,
            hasPetExperience = true,
            currentPetDescription = "目前没有其他宠物",
            dailyCarePlan = "工作日早晚喂食和互动，周末定期清洁。",
            emergencyPlan = "出差时由同住家人照顾，紧急情况联系附近宠物医院。",
            acceptHomeVisit = true,
            acceptFollowUp = true,
            status = AdoptionApplicationStatus.PENDING,
            reviewRemark = null,
            reviewer = null,
            reviewedAt = null,
            createdAt = "2026-12-05 10:30:00",
            updatedAt = "2026-12-05 10:30:00"
        )
        adoptionApplications["1839200012345679202"] = AdoptionApplication(
            id = "1839200012345679202",
            pet = PetBrief("1839200012345679105", "米粒", "/uploads/2026/11/mili-cover.jpg"),
            applicant = UserBrief(currentUserId, "小爱", null, UserRole.USER),
            contactPhone = "13800138000",
            occupation = "软件工程师",
            housingType = HousingType.RENTED,
            familyAgreed = true,
            hasPetExperience = true,
            currentPetDescription = "无",
            dailyCarePlan = "室内科学喂养，每日互动并定期体检。",
            emergencyPlan = "同住家人可提供照护，附近医院已确认。",
            acceptHomeVisit = true,
            acceptFollowUp = true,
            status = AdoptionApplicationStatus.APPROVED,
            reviewRemark = "资料完整，符合领养条件",
            reviewer = UserBrief(adminUserId, "平台管理员", null, UserRole.ADMIN),
            reviewedAt = "2026-11-28 14:20:00",
            createdAt = "2026-11-25 09:00:00",
            updatedAt = "2026-11-28 14:20:00"
        )
        adoptionApplications["1839200012345679203"] = AdoptionApplication(
            id = "1839200012345679203",
            pet = PetBrief("1839200012345679104", "雪球", "/uploads/2026/12/xueqiu-cover.jpg"),
            applicant = UserBrief(currentUserId, "小爱", null, UserRole.USER),
            contactPhone = "13800138000",
            occupation = "软件工程师",
            housingType = HousingType.RENTED,
            familyAgreed = true,
            hasPetExperience = false,
            currentPetDescription = null,
            dailyCarePlan = "固定区域活动，每日补充牧草。",
            emergencyPlan = "联系同住家人并前往异宠医院。",
            acceptHomeVisit = true,
            acceptFollowUp = true,
            status = AdoptionApplicationStatus.CANCELLED,
            reviewRemark = null,
            reviewer = null,
            reviewedAt = null,
            createdAt = "2026-11-19 09:10:00",
            updatedAt = "2026-11-19 09:30:00"
        )
        adoptionApplications["1839200012345679204"] = AdoptionApplication(
            id = "1839200012345679204",
            pet = PetBrief("1839200012345679101", "团子", "/uploads/2026/12/tuanzi-cover.jpg"),
            applicant = UserBrief("1839200012345678902", "林晓", null, UserRole.USER),
            contactPhone = "13900139000",
            occupation = "设计师",
            housingType = HousingType.OWNED,
            familyAgreed = true,
            hasPetExperience = true,
            currentPetDescription = "无",
            dailyCarePlan = "居家办公，可全天观察饮食和精神状态。",
            emergencyPlan = "家人共同照护，已联系附近宠物医院。",
            acceptHomeVisit = true,
            acceptFollowUp = true,
            status = AdoptionApplicationStatus.PENDING,
            reviewRemark = null,
            reviewer = null,
            reviewedAt = null,
            createdAt = "2026-12-06 10:30:00",
            updatedAt = "2026-12-06 10:30:00"
        )
    }

    private fun seedAnnouncements() {
        announcements["1839200012345679301"] = Announcement(
            id = "1839200012345679301",
            title = "冬季宠物照护提示",
            summary = "降温期间请留意宠物保暖、饮水和室内通风。",
            content = "气温下降时，请为宠物准备温暖、干燥的休息区域，并保持清洁饮水。使用取暖设备时注意防烫与通风。",
            coverUrl = "/uploads/2026/12/notice-cover.jpg",
            pinned = true,
            status = AnnouncementStatus.PUBLISHED,
            publishedAt = "2026-12-05 10:30:00",
            createdAt = "2026-12-05 09:00:00",
            updatedAt = "2026-12-05 10:30:00"
        )
        announcements["1839200012345679302"] = Announcement(
            id = "1839200012345679302",
            title = "周末线下领养见面会报名",
            summary = "本周六 14:00 在市民中心举办，可提前预约。",
            content = "本次见面会将展示待领养宠物。请提前预约，并携带有效身份证件。现场请遵守工作人员引导。",
            coverUrl = "/uploads/2026/12/event-cover.jpg",
            pinned = false,
            status = AnnouncementStatus.PUBLISHED,
            publishedAt = "2026-12-04 16:00:00",
            createdAt = "2026-12-04 14:00:00",
            updatedAt = "2026-12-04 16:00:00"
        )
        announcements["1839200012345679303"] = Announcement(
            id = "1839200012345679303",
            title = "领养申请材料填写指南",
            summary = "居住情况、家庭成员意见和照护计划需要真实填写。",
            content = "申请前请确认家庭所有成员同意领养，并根据实际照护安排填写计划。平台会核对关键材料。",
            coverUrl = null,
            pinned = false,
            status = AnnouncementStatus.PUBLISHED,
            publishedAt = "2026-12-02 09:30:00",
            createdAt = "2026-12-01 17:00:00",
            updatedAt = "2026-12-02 09:30:00"
        )
        announcements["1839200012345679304"] = Announcement(
            id = "1839200012345679304",
            title = "待发布：平台志愿者招募",
            summary = "管理端草稿数据。",
            content = "志愿者招募公告草稿，用于联调后台编辑、发布和下线流程。",
            coverUrl = null,
            pinned = false,
            status = AnnouncementStatus.DRAFT,
            publishedAt = null,
            createdAt = "2026-12-07 08:00:00",
            updatedAt = "2026-12-07 08:00:00"
        )
    }

    private fun seedConsultations() {
        consultations["1839200012345679401"] = Consultation(
            id = "1839200012345679401",
            category = ConsultationCategory.ADOPTION,
            subject = "领养后需要准备什么？",
            content = "第一次领养猫咪，需要提前准备哪些用品？",
            visibility = ConsultationVisibility.PUBLIC,
            status = ConsultationStatus.ANSWERED,
            user = UserBrief(currentUserId, "小爱", null, UserRole.USER),
            replyCount = 1,
            replies = listOf(
                ConsultationReply(
                    id = "1839200012345679411",
                    content = "建议先准备猫砂盆、猫粮、饮水碗和航空箱。刚到家的前三天尽量保持环境安静。",
                    sender = UserBrief(adminUserId, "平台管理员", null, UserRole.ADMIN),
                    createdAt = "2026-12-05 11:00:00"
                )
            ),
            lastReplyAt = "2026-12-05 11:00:00",
            createdAt = "2026-12-05 10:30:00",
            updatedAt = "2026-12-05 11:00:00"
        )
        consultations["1839200012345679402"] = Consultation(
            id = "1839200012345679402",
            category = ConsultationCategory.PET_CARE,
            subject = "换粮期间软便怎么办？",
            content = "狗狗换粮第五天出现轻微软便，需要立刻停止换粮吗？",
            visibility = ConsultationVisibility.PUBLIC,
            status = ConsultationStatus.PENDING,
            user = UserBrief("1839200012345678903", "王小满", null, UserRole.USER),
            replyCount = 0,
            replies = emptyList(),
            lastReplyAt = null,
            createdAt = "2026-12-06 18:20:00",
            updatedAt = "2026-12-06 18:20:00"
        )
        consultations["1839200012345679403"] = Consultation(
            id = "1839200012345679403",
            category = ConsultationCategory.ACCOUNT,
            subject = "如何修改绑定手机号？",
            content = "我的手机号发生变化，想更新账号绑定信息。",
            visibility = ConsultationVisibility.PRIVATE,
            status = ConsultationStatus.ANSWERED,
            user = UserBrief(currentUserId, "小爱", null, UserRole.USER),
            replyCount = 1,
            replies = listOf(
                ConsultationReply(
                    id = "1839200012345679413",
                    content = "可在个人资料页修改手机号，系统会校验新号码是否已被占用。",
                    sender = UserBrief(adminUserId, "平台管理员", null, UserRole.ADMIN),
                    createdAt = "2026-12-04 15:20:00"
                )
            ),
            lastReplyAt = "2026-12-04 15:20:00",
            createdAt = "2026-12-04 14:40:00",
            updatedAt = "2026-12-04 15:20:00"
        )
        consultations["1839200012345679404"] = Consultation(
            id = "1839200012345679404",
            category = ConsultationCategory.OTHER,
            subject = "已经解决，申请关闭",
            content = "该咨询仅用于展示关闭状态。",
            visibility = ConsultationVisibility.PRIVATE,
            status = ConsultationStatus.CLOSED,
            user = UserBrief("1839200012345678902", "林晓", null, UserRole.USER),
            replyCount = 0,
            replies = emptyList(),
            lastReplyAt = null,
            createdAt = "2026-12-03 13:10:00",
            updatedAt = "2026-12-03 14:00:00"
        )
    }
}

data class MockUserAccount(
    var profile: UserResponse,
    var password: String
)
