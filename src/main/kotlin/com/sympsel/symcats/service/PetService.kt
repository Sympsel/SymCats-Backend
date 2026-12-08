package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.api.toPage
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.request.CreatePetRequest
import com.sympsel.symcats.model.request.PetStatusUpdateRequest
import com.sympsel.symcats.model.request.UpdatePetRequest
import com.sympsel.symcats.model.response.Pet
import com.sympsel.symcats.model.response.PetCategory
import com.sympsel.symcats.model.response.PetCategoryBrief
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class PetService(
    private val mapper: MockDataMapper
) {
    fun listPublicPets(
        keyword: String?,
        categoryId: String?,
        gender: Gender?,
        healthStatus: PetHealthStatus?,
        status: PetStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Pet> {
        val publicStatus = status ?: PetStatus.AVAILABLE
        if (publicStatus !in setOf(PetStatus.AVAILABLE, PetStatus.ADOPTED)) {
            throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "公开接口只支持 AVAILABLE 或 ADOPTED 状态"
            )
        }
        val normalizedKeyword = keyword?.trim()?.lowercase()
        val records = mapper.pets.values
            .filter { it.status == publicStatus }
            .filter { categoryId.isNullOrBlank() || it.category.id == categoryId }
            .filter { gender == null || it.gender == gender }
            .filter { healthStatus == null || it.healthStatus == healthStatus }
            .filter {
                normalizedKeyword.isNullOrEmpty() ||
                    it.name.lowercase().contains(normalizedKeyword) ||
                    it.breed?.lowercase()?.contains(normalizedKeyword) == true
            }
            .let { sortPets(it, sortBy, sortOrder) }

        return records.toPage(page, size)
    }

    fun getPublicPet(petId: String): Pet =
        mapper.pets[petId]
            ?.takeIf { it.status == PetStatus.AVAILABLE || it.status == PetStatus.ADOPTED }
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")

    fun listAdminPets(
        keyword: String?,
        categoryId: String?,
        gender: Gender?,
        healthStatus: PetHealthStatus?,
        status: PetStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Pet> {
        val normalizedKeyword = keyword?.trim()?.lowercase()
        val records = mapper.pets.values
            .filter { categoryId.isNullOrBlank() || it.category.id == categoryId }
            .filter { gender == null || it.gender == gender }
            .filter { healthStatus == null || it.healthStatus == healthStatus }
            .filter { status == null || it.status == status }
            .filter {
                normalizedKeyword.isNullOrEmpty() ||
                    it.name.lowercase().contains(normalizedKeyword) ||
                    it.breed?.lowercase()?.contains(normalizedKeyword) == true
            }
            .let { sortPets(it, sortBy, sortOrder) }

        return records.toPage(page, size)
    }

    fun getAdminPet(petId: String): Pet =
        mapper.pets[petId]
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")

    fun createPet(request: CreatePetRequest): Pet {
        validatePetInput(
            name = request.name,
            ageMonths = request.ageMonths,
            weightKg = request.weightKg,
            imageUrls = request.imageUrls
        )
        if (request.status !in setOf(PetStatus.DRAFT, PetStatus.AVAILABLE)) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "新宠物状态只能为 DRAFT 或 AVAILABLE")
        }
        val category = enabledCategory(request.categoryId)

        synchronized(mapper) {
            val now = ApiTime.now()
            val pet = Pet(
                id = mapper.nextId(),
                name = request.name.trim(),
                category = PetCategoryBrief(category.id, category.name),
                breed = request.breed,
                gender = request.gender,
                ageMonths = request.ageMonths,
                weightKg = request.weightKg,
                color = request.color,
                healthStatus = request.healthStatus,
                vaccinated = request.vaccinated,
                sterilized = request.sterilized,
                description = request.description,
                adoptionRequirements = request.adoptionRequirements,
                coverUrl = request.coverUrl,
                imageUrls = request.imageUrls,
                status = request.status,
                createdAt = now,
                updatedAt = now
            )
            mapper.pets[pet.id] = pet
            return pet
        }
    }

    fun updatePet(petId: String, request: UpdatePetRequest): Pet {
        validatePetInput(
            name = request.name,
            ageMonths = request.ageMonths,
            weightKg = request.weightKg,
            imageUrls = request.imageUrls
        )
        val category = enabledCategory(request.categoryId)

        synchronized(mapper) {
            val current = mapper.pets[petId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
            if (current.status == PetStatus.ADOPTED) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "已领养宠物不允许直接修改基础资料")
            }
            val updated = current.copy(
                name = request.name.trim(),
                category = PetCategoryBrief(category.id, category.name),
                breed = request.breed,
                gender = request.gender,
                ageMonths = request.ageMonths,
                weightKg = request.weightKg,
                color = request.color,
                healthStatus = request.healthStatus,
                vaccinated = request.vaccinated,
                sterilized = request.sterilized,
                description = request.description,
                adoptionRequirements = request.adoptionRequirements,
                coverUrl = request.coverUrl,
                imageUrls = request.imageUrls,
                updatedAt = ApiTime.now()
            )
            mapper.pets[petId] = updated
            return updated
        }
    }

    fun updatePetStatus(petId: String, request: PetStatusUpdateRequest): Pet {
        val targetStatus = request.status
        if (targetStatus == PetStatus.ADOPTED) {
            throw MockApiException(
                HttpStatus.CONFLICT,
                40902,
                "ADOPTED 状态必须由领养审核流程产生"
            )
        }

        synchronized(mapper) {
            val current = mapper.pets[petId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
            if (current.status == PetStatus.ADOPTED) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "已领养状态不允许逆向修改")
            }
            val allowed = when (current.status) {
                PetStatus.DRAFT -> setOf(PetStatus.AVAILABLE, PetStatus.OFFLINE)
                PetStatus.AVAILABLE -> setOf(PetStatus.DRAFT, PetStatus.OFFLINE)
                PetStatus.OFFLINE -> setOf(PetStatus.AVAILABLE, PetStatus.DRAFT)
                PetStatus.ADOPTED -> emptySet()
            }
            if (targetStatus !in allowed) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "当前状态不允许迁移到目标状态")
            }
            val updated = current.copy(status = targetStatus, updatedAt = ApiTime.now())
            mapper.pets[petId] = updated
            return updated
        }
    }

    fun deletePet(petId: String) {
        synchronized(mapper) {
            mapper.pets[petId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
            if (mapper.adoptionApplications.values.any {
                    it.pet.id == petId &&
                        it.status in setOf(
                            AdoptionApplicationStatus.PENDING,
                            AdoptionApplicationStatus.APPROVED
                        )
                }
            ) {
                throw MockApiException(
                    HttpStatus.CONFLICT,
                    40902,
                    "宠物存在待审核或已通过申请，不能删除"
                )
            }
            mapper.pets.remove(petId)
        }
    }

    private fun sortPets(
        pets: Collection<Pet>,
        sortBy: String,
        sortOrder: String
    ): List<Pet> {
        val comparator = when (sortBy) {
            "createdAt" -> compareBy<Pet> { it.createdAt }
            "name" -> compareBy { it.name }
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortBy 参数不受支持")
        }
        return when (sortOrder.lowercase()) {
            "asc" -> pets.sortedWith(comparator)
            "desc" -> pets.sortedWith(comparator.reversed())
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 必须为 asc 或 desc")
        }
    }

    private fun enabledCategory(categoryId: String): PetCategory =
        mapper.categories[categoryId]
            ?.takeIf { it.enabled }
            ?: throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "分类不存在或已停用")

    private fun validatePetInput(
        name: String,
        ageMonths: Int,
        weightKg: Double?,
        imageUrls: List<String>
    ) {
        if (name.isBlank() || name.length > 50) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "名称长度必须为 1-50 位")
        }
        if (ageMonths < 0) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "ageMonths 不能小于 0")
        }
        if (weightKg != null &&
            (weightKg <= 0 || BigDecimal.valueOf(weightKg).stripTrailingZeros().scale() > 2)
        ) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "weightKg 必须大于 0 且最多两位小数")
        }
        if (imageUrls.size > 6) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "宠物图片最多 6 张")
        }
    }
}
