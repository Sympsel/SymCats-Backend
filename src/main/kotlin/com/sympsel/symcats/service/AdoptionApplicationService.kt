package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.api.toPage
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.request.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.request.ReviewAdoptionApplicationRequest
import com.sympsel.symcats.model.response.AdoptionApplication
import com.sympsel.symcats.model.response.PetBrief
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class AdoptionApplicationService(
    private val mapper: MockDataMapper
) {
    fun createApplication(request: CreateAdoptionApplicationRequest): AdoptionApplication {
        validateCreateRequest(request)

        synchronized(mapper) {
            val pet = mapper.pets[request.petId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
            if (pet.status != PetStatus.AVAILABLE) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "该宠物已不可申请领养")
            }
            val duplicate = mapper.adoptionApplications.values.any {
                it.applicant.id == mapper.currentUserId &&
                    it.pet.id == request.petId &&
                    it.status == AdoptionApplicationStatus.PENDING
            }
            if (duplicate) {
                throw MockApiException(HttpStatus.CONFLICT, 40901, "您已提交过该宠物的待审核申请")
            }

            val now = ApiTime.now()
            val application = AdoptionApplication(
                id = mapper.nextId(),
                pet = PetBrief(pet.id, pet.name, pet.coverUrl),
                applicant = mapper.currentUserBrief(),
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
            mapper.adoptionApplications[application.id] = application
            return application
        }
    }

    fun listMyApplications(
        status: AdoptionApplicationStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<AdoptionApplication> {
        val records = sortApplications(
            mapper.adoptionApplications.values
                .filter { it.applicant.id == mapper.currentUserId }
                .filter { status == null || it.status == status },
            sortBy,
            sortOrder
        )
        return records.toPage(page, size)
    }

    fun getApplication(applicationId: String): AdoptionApplication =
        mapper.adoptionApplications[applicationId]
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")

    fun cancelApplication(applicationId: String) {
        synchronized(mapper) {
            val application = mapper.adoptionApplications[applicationId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
            if (application.applicant.id != mapper.currentUserId) {
                throw MockApiException(HttpStatus.FORBIDDEN, 40301, "不能取消他人的领养申请")
            }
            if (application.status != AdoptionApplicationStatus.PENDING) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "只有待审核申请可以取消")
            }
            mapper.adoptionApplications[applicationId] = application.copy(
                status = AdoptionApplicationStatus.CANCELLED,
                updatedAt = ApiTime.now()
            )
        }
    }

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
        val keyword = applicantKeyword?.trim()?.lowercase()
        val records = sortApplications(
            mapper.adoptionApplications.values
                .filter { status == null || it.status == status }
                .filter { petId.isNullOrBlank() || it.pet.id == petId }
                .filter {
                    keyword.isNullOrEmpty() ||
                        it.applicant.nickname.lowercase().contains(keyword) ||
                        mapper.users[it.applicant.id]?.profile?.username
                            ?.lowercase()
                            ?.contains(keyword) == true
                }
                .filter { createdFrom.isNullOrBlank() || it.createdAt >= createdFrom }
                .filter { createdTo.isNullOrBlank() || it.createdAt <= createdTo },
            sortBy,
            sortOrder
        )
        return records.toPage(page, size)
    }

    fun reviewApplication(
        applicationId: String,
        request: ReviewAdoptionApplicationRequest
    ): AdoptionApplication {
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

        synchronized(mapper) {
            val application = mapper.adoptionApplications[applicationId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "领养申请不存在")
            if (application.status != AdoptionApplicationStatus.PENDING) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "只有待审核申请可以审核")
            }

            val now = ApiTime.now()
            if (targetStatus == AdoptionApplicationStatus.APPROVED) {
                val pet = mapper.pets[application.pet.id]
                    ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
                if (pet.status != PetStatus.AVAILABLE) {
                    throw MockApiException(HttpStatus.CONFLICT, 40902, "该宠物已不可申请领养")
                }
                mapper.pets[pet.id] = pet.copy(status = PetStatus.ADOPTED, updatedAt = now)
                mapper.adoptionApplications.replaceAll { id, item ->
                    if (id != applicationId &&
                        item.pet.id == application.pet.id &&
                        item.status == AdoptionApplicationStatus.PENDING
                    ) {
                        item.copy(
                            status = AdoptionApplicationStatus.EXPIRED,
                            reviewRemark = "该宠物已被其他申请领养",
                            reviewedAt = now,
                            updatedAt = now
                        )
                    } else {
                        item
                    }
                }
            }

            val reviewed = mapper.adoptionApplications.getValue(applicationId).copy(
                status = targetStatus,
                reviewRemark = request.reviewRemark,
                reviewer = mapper.adminBrief(),
                reviewedAt = now,
                updatedAt = now
            )
            mapper.adoptionApplications[applicationId] = reviewed
            return reviewed
        }
    }

    private fun validateCreateRequest(request: CreateAdoptionApplicationRequest) {
        if (!request.contactPhone.matches(Regex("^1[3-9]\\d{9}$"))) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "联系方式格式不正确")
        }
        if (request.dailyCarePlan.isBlank() || request.emergencyPlan.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "日常照护计划和紧急预案不能为空")
        }
    }

    private fun sortApplications(
        applications: Collection<AdoptionApplication>,
        sortBy: String,
        sortOrder: String
    ): List<AdoptionApplication> {
        val comparator = when (sortBy) {
            "createdAt" -> compareBy<AdoptionApplication> { it.createdAt }
            "updatedAt" -> compareBy { it.updatedAt }
            "status" -> compareBy { it.status }
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortBy 参数不受支持")
        }
        return when (sortOrder.lowercase()) {
            "asc" -> applications.sortedWith(comparator)
            "desc" -> applications.sortedWith(comparator.reversed())
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 必须为 asc 或 desc")
        }
    }
}
