package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.AdoptionApplicationMapper
import com.sympsel.symcats.mapper.PetMapper
import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.entity.AdoptionApplicationEntity
import com.sympsel.symcats.model.entity.PetEntity
import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.request.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.request.ReviewAdoptionApplicationRequest
import com.sympsel.symcats.model.response.AdoptionApplication
import com.sympsel.symcats.model.response.PetBrief
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 领养申请领域服务，负责申请提交、用户查询、管理员审核和状态联动。
 */
@Service
class AdoptionApplicationService(
    private val applicationMapper: AdoptionApplicationMapper,
    private val petMapper: PetMapper,
    private val userMapper: UserMapper
) {
    /**
     * 为当前用户创建领养申请。
     *
     * 宠物必须处于待领养状态，且同一用户不能重复提交待审核申请。
     */
    @Transactional
    fun createApplication(
        userId: Long,
        request: CreateAdoptionApplicationRequest
    ): AdoptionApplication {
        validateCreateRequest(request)
        val petId = request.petId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val pet = petMapper.selectById(petId)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        if (pet.status != PetStatus.AVAILABLE) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "该宠物已不可申请领养")
        }
        val duplicate = applicationMapper.selectCount(
            Wrappers.lambdaQuery<AdoptionApplicationEntity>()
                .eq(AdoptionApplicationEntity::applicantId, userId)
                .eq(AdoptionApplicationEntity::petId, petId)
                .eq(AdoptionApplicationEntity::status, AdoptionApplicationStatus.PENDING)
        )
        if (duplicate > 0) {
            throw MockApiException(HttpStatus.CONFLICT, 40901, "您已提交过该宠物的待审核申请")
        }

        val now = LocalDateTime.now()
        val entity = AdoptionApplicationEntity(
            petId = petId,
            applicantId = userId,
            contactPhone = request.contactPhone,
            occupation = request.occupation,
            housingType = request.housingType,
            familyAgreed = request.familyAgreed,
            hasPetExperience = request.hasPetExperience,
            currentPetDescription = request.currentPetDescription,
            dailyCarePlan = request.dailyCarePlan,
            emergencyPlan = request.emergencyPlan,
            acceptHomeVisit = request.acceptHomeVisit,
            acceptFollowUp = request.acceptFollowUp,
            status = AdoptionApplicationStatus.PENDING,
            createdAt = now,
            updatedAt = now
        )
        applicationMapper.insert(entity)
        return toResponse(
            applicationMapper.selectById(entity.id)
                ?: throw IllegalStateException("申请创建后无法读取")
        )
    }

    /**
     * 分页查询当前用户提交的领养申请，可按申请状态过滤。
     */
    fun listMyApplications(
        userId: Long,
        status: AdoptionApplicationStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<AdoptionApplication> {
        val query = Wrappers.lambdaQuery<AdoptionApplicationEntity>()
            .eq(AdoptionApplicationEntity::applicantId, userId)
        status?.let { query.eq(AdoptionApplicationEntity::status, it) }
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 获取领养申请详情及其关联的用户、宠物摘要。
     */
    fun getApplication(applicationId: String, userId: Long): AdoptionApplication {
        val id = applicationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
        val application = applicationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
        if (application.applicantId != userId) {
            throw MockApiException(HttpStatus.FORBIDDEN, 40301, "不能查看他人的领养申请")
        }
        return toResponse(application)
    }

    /**
     * 取消当前用户自己的待审核申请；其他状态和他人申请不允许取消。
     */
    fun cancelApplication(applicationId: String, userId: Long) {
        val id = applicationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
        val application = applicationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
        if (application.applicantId != userId) {
            throw MockApiException(HttpStatus.FORBIDDEN, 40301, "不能取消他人的领养申请")
        }
        if (application.status != AdoptionApplicationStatus.PENDING) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "只有待审核申请可以取消")
        }
        application.status = AdoptionApplicationStatus.CANCELLED
        application.updatedAt = LocalDateTime.now()
        applicationMapper.updateById(application)
    }

    /**
     * 为管理员分页查询全部申请，支持状态、宠物、申请人和创建时间过滤。
     */
    fun listAllApplications(
        status: AdoptionApplicationStatus?,
        petId: String?,
        applicantKeyword: String?,
        createdFrom: String?,
        createdTo: String?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<AdoptionApplication> {
        val query = Wrappers.lambdaQuery<AdoptionApplicationEntity>()
        status?.let { query.eq(AdoptionApplicationEntity::status, it) }
        if (!petId.isNullOrBlank()) {
            query.eq(AdoptionApplicationEntity::petId, petId.toLongOrNull() ?: -1L)
        }
        if (!applicantKeyword.isNullOrBlank()) {
            val keyword = applicantKeyword.trim()
            val userIds = userMapper.selectList(
                Wrappers.lambdaQuery<UserEntity>().and {
                    it.like(UserEntity::nickname, keyword)
                        .or()
                        .like(UserEntity::username, keyword)
                }
            ).mapNotNull { it.id }
            if (userIds.isEmpty()) {
                return PageResponse(
                    records = emptyList(),
                    page = page,
                    size = size,
                    total = 0,
                    pages = 0
                )
            }
            query.`in`(AdoptionApplicationEntity::applicantId, userIds)
        }
        parseFrom(createdFrom)?.let {
            query.ge(AdoptionApplicationEntity::createdAt, it)
        }
        parseTo(createdTo)?.let {
            query.le(AdoptionApplicationEntity::createdAt, it)
        }
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 审核待处理申请。
     *
     * 通过时会把宠物标记为已领养，并自动让该宠物的其他待审核申请过期。
     * 拒绝申请时必须提供审核备注。
     */
    @Transactional
    fun reviewApplication(
        applicationId: String,
        request: ReviewAdoptionApplicationRequest,
        reviewerId: Long
    ): AdoptionApplication {
        val id = applicationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
        val targetStatus = request.status
        if (targetStatus !in setOf(
                AdoptionApplicationStatus.APPROVED,
                AdoptionApplicationStatus.REJECTED
            )
        ) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "审核状态只能为 APPROVED 或 REJECTED")
        }
        if (targetStatus == AdoptionApplicationStatus.REJECTED &&
            request.reviewRemark.isNullOrBlank()
        ) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "拒绝申请时 reviewRemark 必填")
        }

        val application = applicationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
        if (application.status != AdoptionApplicationStatus.PENDING) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "只有待审核申请可以审核")
        }
        val now = LocalDateTime.now()

        if (targetStatus == AdoptionApplicationStatus.APPROVED) {
            val pet = petMapper.selectById(application.petId)
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
            if (pet.status != PetStatus.AVAILABLE) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "该宠物已不可申请领养")
            }
            pet.status = PetStatus.ADOPTED
            pet.updatedAt = now
            petMapper.updateById(pet)

            applicationMapper.update(
                null,
                Wrappers.lambdaUpdate<AdoptionApplicationEntity>()
                    .eq(AdoptionApplicationEntity::petId, application.petId)
                    .eq(AdoptionApplicationEntity::status, AdoptionApplicationStatus.PENDING)
                    .ne(AdoptionApplicationEntity::id, id)
                    .set(
                        AdoptionApplicationEntity::status,
                        AdoptionApplicationStatus.EXPIRED
                    )
                    .set(
                        AdoptionApplicationEntity::reviewRemark,
                        "该宠物已被其他申请领养"
                    )
                    .set(AdoptionApplicationEntity::reviewedAt, now)
                    .set(AdoptionApplicationEntity::updatedAt, now)
            )
        }

        application.status = targetStatus
        application.reviewRemark = request.reviewRemark
        application.reviewerId = reviewerId
        application.reviewedAt = now
        application.updatedAt = now
        applicationMapper.updateById(application)
        return toResponse(
            applicationMapper.selectById(id)
                ?: throw IllegalStateException("申请审核后无法读取")
        )
    }

    private fun selectPage(
        query: LambdaQueryWrapper<AdoptionApplicationEntity>,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<AdoptionApplication> {
        val ascending = when (sortOrder.lowercase()) {
            "asc" -> true
            "desc" -> false
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortOrder 必须为 asc 或 desc"
            )
        }
        when (sortBy) {
            "createdAt" -> query.orderBy(
                true,
                ascending,
                AdoptionApplicationEntity::createdAt
            )
            "updatedAt" -> query.orderBy(
                true,
                ascending,
                AdoptionApplicationEntity::updatedAt
            )
            "status" -> query.orderBy(
                true,
                ascending,
                AdoptionApplicationEntity::status
            )
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortBy 参数不受支持"
            )
        }
        val result = applicationMapper.selectPage(
            Page(page.toLong(), size.toLong()),
            query
        )
        return PageResponse(
            records = result.records.map(::toResponse),
            page = page,
            size = size,
            total = result.total,
            pages = result.pages.toInt()
        )
    }

    private fun toResponse(application: AdoptionApplicationEntity): AdoptionApplication {
        val pet = petMapper.selectById(application.petId)
            ?: throw IllegalStateException("申请关联宠物不存在")
        val applicant = userMapper.selectById(application.applicantId)
            ?: throw IllegalStateException("申请关联用户不存在")
        val reviewer = application.reviewerId?.let(userMapper::selectById)
        return AdoptionApplication(
            id = application.id.toString(),
            pet = PetBrief(
                id = pet.id.toString(),
                name = pet.name.orEmpty(),
                coverUrl = pet.coverUrl
            ),
            applicant = applicant.toUserBrief(),
            contactPhone = application.contactPhone.orEmpty(),
            occupation = application.occupation,
            housingType = application.housingType
                ?: com.sympsel.symcats.model.enums.HousingType.OTHER,
            familyAgreed = application.familyAgreed ?: false,
            hasPetExperience = application.hasPetExperience ?: false,
            currentPetDescription = application.currentPetDescription,
            dailyCarePlan = application.dailyCarePlan.orEmpty(),
            emergencyPlan = application.emergencyPlan.orEmpty(),
            acceptHomeVisit = application.acceptHomeVisit ?: false,
            acceptFollowUp = application.acceptFollowUp ?: false,
            status = application.status ?: AdoptionApplicationStatus.PENDING,
            reviewRemark = application.reviewRemark,
            reviewer = reviewer?.toUserBrief(),
            reviewedAt = application.reviewedAt.toApiTime(),
            createdAt = application.createdAt.toApiTime().orEmpty(),
            updatedAt = application.updatedAt.toApiTime().orEmpty()
        )
    }

    private fun parseFrom(value: String?): LocalDateTime? =
        value?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { LocalDate.parse(raw).atStartOfDay() }
                .getOrElse { raw.toLocalDateTimeOrNull() }
        }

    private fun parseTo(value: String?): LocalDateTime? =
        value?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { LocalDate.parse(raw).atTime(LocalTime.MAX) }
                .getOrElse { raw.toLocalDateTimeOrNull() }
        }

    private fun validateCreateRequest(request: CreateAdoptionApplicationRequest) {
        if (!request.contactPhone.matches(Regex("^1[3-9]\\d{9}$"))) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "联系方式格式不正确")
        }
        if (request.dailyCarePlan.isBlank() || request.emergencyPlan.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "日常照护计划和紧急预案不能为空")
        }
    }
}
