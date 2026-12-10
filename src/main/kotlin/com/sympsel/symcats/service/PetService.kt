package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.AdoptionApplicationMapper
import com.sympsel.symcats.mapper.PetCategoryMapper
import com.sympsel.symcats.mapper.PetImageMapper
import com.sympsel.symcats.mapper.PetMapper
import com.sympsel.symcats.model.entity.AdoptionApplicationEntity
import com.sympsel.symcats.model.entity.PetCategoryEntity
import com.sympsel.symcats.model.entity.PetEntity
import com.sympsel.symcats.model.entity.PetImageEntity
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.request.CreatePetRequest
import com.sympsel.symcats.model.request.PetStatusUpdateRequest
import com.sympsel.symcats.model.request.UpdatePetRequest
import com.sympsel.symcats.model.response.Pet as PetResponse
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * 宠物信息领域服务，统一处理公开查询、管理员维护、图片同步和状态迁移。
 */
@Service
class PetService(
    private val petMapper: PetMapper,
    private val categoryMapper: PetCategoryMapper,
    private val imageMapper: PetImageMapper,
    private val applicationMapper: AdoptionApplicationMapper
) {
    /**
     * 分页查询公开可见的宠物，默认仅返回待领养宠物。
     *
     * 公开接口只允许查询 `AVAILABLE` 或 `ADOPTED` 状态。
     */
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
    ): PageResponse<PetResponse> {
        val publicStatus = status ?: PetStatus.AVAILABLE
        if (publicStatus !in setOf(PetStatus.AVAILABLE, PetStatus.ADOPTED)) {
            throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "公开接口只支持 AVAILABLE 或 ADOPTED 状态"
            )
        }

        val query = buildPetQuery(
            keyword = keyword,
            categoryId = categoryId,
            gender = gender,
            healthStatus = healthStatus,
            status = publicStatus
        )
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 获取公开可见的宠物详情。
     *
     * 草稿和已下线宠物按不存在处理，避免通过公开接口泄露后台数据。
     */
    fun getPublicPet(petId: String): PetResponse {
        val id = petId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val pet = petMapper.selectOne(
            Wrappers.lambdaQuery<PetEntity>()
                .eq(PetEntity::id, id)
                .`in`(PetEntity::status, PetStatus.AVAILABLE, PetStatus.ADOPTED)
        ) ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        return toResponse(pet)
    }

    /**
     * 为管理员分页查询全部状态的宠物。
     */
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
    ): PageResponse<PetResponse> {
        val query = buildPetQuery(
            keyword = keyword,
            categoryId = categoryId,
            gender = gender,
            healthStatus = healthStatus,
            status = status
        )
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 获取管理员视角的宠物详情，不受发布状态限制。
     */
    fun getAdminPet(petId: String): PetResponse {
        val id = petId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val pet = petMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        return toResponse(pet)
    }

    /**
     * 创建宠物及其有序图片记录。
     *
     * 新建状态只允许为草稿或待领养，并且分类必须处于启用状态。
     */
    @Transactional
    fun createPet(request: CreatePetRequest): PetResponse {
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
        val now = LocalDateTime.now()
        val pet = PetEntity(
            categoryId = category.id,
            name = request.name.trim(),
            breed = request.breed,
            gender = request.gender,
            ageMonths = request.ageMonths,
            weightKg = request.weightKg?.let(BigDecimal::valueOf),
            color = request.color,
            healthStatus = request.healthStatus,
            vaccinated = request.vaccinated,
            sterilized = request.sterilized,
            description = request.description,
            adoptionRequirements = request.adoptionRequirements,
            coverUrl = request.coverUrl,
            status = request.status,
            createdAt = now,
            updatedAt = now
        )
        petMapper.insert(pet)
        replaceImages(pet.id!!, request.imageUrls, now)
        return toResponse(
            petMapper.selectById(pet.id)
                ?: throw IllegalStateException("宠物创建后无法读取")
        )
    }

    /**
     * 更新宠物基础资料并整体替换图片列表。
     *
     * 已领养宠物不能直接修改基础资料，以保留领养结果的业务一致性。
     */
    @Transactional
    fun updatePet(petId: String, request: UpdatePetRequest): PetResponse {
        validatePetInput(
            name = request.name,
            ageMonths = request.ageMonths,
            weightKg = request.weightKg,
            imageUrls = request.imageUrls
        )
        val id = petId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val current = petMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        if (current.status == PetStatus.ADOPTED) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "已领养宠物不允许直接修改基础资料")
        }
        val category = enabledCategory(request.categoryId)
        val now = LocalDateTime.now()

        current.categoryId = category.id
        current.name = request.name.trim()
        current.breed = request.breed
        current.gender = request.gender
        current.ageMonths = request.ageMonths
        current.weightKg = request.weightKg?.let(BigDecimal::valueOf)
        current.color = request.color
        current.healthStatus = request.healthStatus
        current.vaccinated = request.vaccinated
        current.sterilized = request.sterilized
        current.description = request.description
        current.adoptionRequirements = request.adoptionRequirements
        current.coverUrl = request.coverUrl
        current.updatedAt = now
        petMapper.updateById(current)
        replaceImages(id, request.imageUrls, now)
        return toResponse(
            petMapper.selectById(id)
                ?: throw IllegalStateException("宠物更新后无法读取")
        )
    }

    /**
     * 按有限状态机迁移宠物发布状态。
     *
     * `ADOPTED` 只能由领养审核流程产生，调用方不能直接设置或逆向修改。
     */
    fun updatePetStatus(petId: String, request: PetStatusUpdateRequest): PetResponse {
        val id = petId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val current = petMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val targetStatus = request.status
        if (targetStatus == PetStatus.ADOPTED) {
            throw MockApiException(
                HttpStatus.CONFLICT,
                40902,
                "ADOPTED 状态必须由领养审核流程产生"
            )
        }
        if (current.status == PetStatus.ADOPTED) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "已领养状态不允许逆向修改")
        }
        val allowed = when (current.status) {
            PetStatus.DRAFT -> setOf(PetStatus.AVAILABLE, PetStatus.OFFLINE)
            PetStatus.AVAILABLE -> setOf(PetStatus.DRAFT, PetStatus.OFFLINE)
            PetStatus.OFFLINE -> setOf(PetStatus.AVAILABLE, PetStatus.DRAFT)
            PetStatus.ADOPTED -> emptySet()
            null -> emptySet()
        }
        if (targetStatus !in allowed) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "当前状态不允许迁移到目标状态")
        }
        current.status = targetStatus
        current.updatedAt = LocalDateTime.now()
        petMapper.updateById(current)
        return toResponse(current)
    }

    /**
     * 逻辑删除宠物及其图片记录。
     *
     * 存在待审核或已通过领养申请时禁止删除。
     */
    @Transactional
    fun deletePet(petId: String) {
        val id = petId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        petMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "宠物不存在")
        val activeApplications = applicationMapper.selectCount(
            Wrappers.lambdaQuery<AdoptionApplicationEntity>()
                .eq(AdoptionApplicationEntity::petId, id)
                .`in`(
                    AdoptionApplicationEntity::status,
                    AdoptionApplicationStatus.PENDING,
                    AdoptionApplicationStatus.APPROVED
                )
        )
        if (activeApplications > 0) {
            throw MockApiException(
                HttpStatus.CONFLICT,
                40902,
                "宠物存在待审核或已通过申请，不能删除"
            )
        }
        petMapper.deleteById(id)
        imageMapper.delete(
            Wrappers.lambdaQuery<PetImageEntity>()
                .eq(PetImageEntity::petId, id)
        )
    }

    private fun buildPetQuery(
        keyword: String?,
        categoryId: String?,
        gender: Gender?,
        healthStatus: PetHealthStatus?,
        status: PetStatus?
    ): LambdaQueryWrapper<PetEntity> {
        val query = Wrappers.lambdaQuery<PetEntity>()
        val normalizedKeyword = keyword?.trim()
        if (!normalizedKeyword.isNullOrEmpty()) {
            query.and {
                it.like(PetEntity::name, normalizedKeyword)
                    .or()
                    .like(PetEntity::breed, normalizedKeyword)
            }
        }
        if (!categoryId.isNullOrBlank()) {
            categoryId.toLongOrNull()?.let { query.eq(PetEntity::categoryId, it) }
                ?: query.eq(PetEntity::categoryId, -1L)
        }
        gender?.let { query.eq(PetEntity::gender, it) }
        healthStatus?.let { query.eq(PetEntity::healthStatus, it) }
        status?.let { query.eq(PetEntity::status, it) }
        return query
    }

    private fun selectPage(
        query: LambdaQueryWrapper<PetEntity>,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<PetResponse> {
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
            "createdAt" -> query.orderBy(true, ascending, PetEntity::createdAt)
            "name" -> query.orderBy(true, ascending, PetEntity::name)
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortBy 参数不受支持"
            )
        }
        val result = petMapper.selectPage(Page(page.toLong(), size.toLong()), query)
        return PageResponse(
            records = result.records.map(::toResponse),
            page = page,
            size = size,
            total = result.total,
            pages = result.pages.toInt()
        )
    }

    private fun toResponse(pet: PetEntity): PetResponse {
        val category = categoryMapper.selectById(pet.categoryId)
            ?: throw IllegalStateException("宠物分类不存在: ${pet.categoryId}")
        val images = imageMapper.selectList(
            Wrappers.lambdaQuery<PetImageEntity>()
                .eq(PetImageEntity::petId, pet.id)
                .orderByAsc(PetImageEntity::sortOrder)
        ).mapNotNull { it.imageUrl }
        return pet.toPetResponse(category, images)
    }

    private fun replaceImages(petId: Long, imageUrls: List<String>, now: LocalDateTime) {
        imageMapper.delete(
            Wrappers.lambdaQuery<PetImageEntity>()
                .eq(PetImageEntity::petId, petId)
        )
        imageUrls.forEachIndexed { index, url ->
            imageMapper.insert(
                PetImageEntity(
                    petId = petId,
                    imageUrl = url,
                    sortOrder = index,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    private fun enabledCategory(categoryId: String): PetCategoryEntity {
        val id = categoryId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "分类不存在或已停用")
        return categoryMapper.selectOne(
            Wrappers.lambdaQuery<PetCategoryEntity>()
                .eq(PetCategoryEntity::id, id)
                .eq(PetCategoryEntity::enabled, true)
        ) ?: throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "分类不存在或已停用")
    }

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
