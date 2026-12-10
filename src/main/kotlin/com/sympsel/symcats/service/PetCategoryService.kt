package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.PetCategoryMapper
import com.sympsel.symcats.mapper.PetMapper
import com.sympsel.symcats.model.entity.PetCategoryEntity
import com.sympsel.symcats.model.entity.PetEntity
import com.sympsel.symcats.model.request.PetCategoryRequest
import com.sympsel.symcats.model.response.PetCategory
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.time.LocalDateTime

/**
 * 宠物分类服务，提供公开分类查询和管理员分类维护。
 */
@Service
class PetCategoryService(
    private val categoryMapper: PetCategoryMapper,
    private val petMapper: PetMapper
) {
    /**
     * 按排序值升序返回所有启用分类，并附带各分类下的宠物数量。
     */
    fun listEnabledCategories(): List<PetCategory> =
        categoryMapper.selectList(
            Wrappers.lambdaQuery<PetCategoryEntity>()
                .eq(PetCategoryEntity::enabled, true)
                .orderByAsc(PetCategoryEntity::sortOrder)
                .orderByDesc(PetCategoryEntity::createdAt)
        ).map(::toResponse)

    /**
     * 获取启用分类详情，停用分类按不存在处理。
     */
    fun getEnabledCategory(categoryId: String): PetCategory {
        val id = categoryId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        val category = categoryMapper.selectOne(
            Wrappers.lambdaQuery<PetCategoryEntity>()
                .eq(PetCategoryEntity::id, id)
                .eq(PetCategoryEntity::enabled, true)
        ) ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        return toResponse(category)
    }

    /**
     * 返回所有分类，包括已停用分类，供管理端维护使用。
     */
    fun listAllCategories(): List<PetCategory> =
        categoryMapper.selectList(
            Wrappers.lambdaQuery<PetCategoryEntity>()
                .orderByAsc(PetCategoryEntity::sortOrder)
                .orderByDesc(PetCategoryEntity::createdAt)
        ).map(::toResponse)

    /**
     * 获取任意状态的分类详情，供管理端编辑流程使用。
     */
    fun getAnyCategory(categoryId: String): PetCategory {
        val id = categoryId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        val category = categoryMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        return toResponse(category)
    }

    /**
     * 创建分类，并校验名称唯一、长度和排序值。
     */
    fun createCategory(request: PetCategoryRequest): PetCategory {
        validateCategory(request)
        ensureNameUnique(request.name)
        val now = LocalDateTime.now()
        val entity = PetCategoryEntity(
            name = request.name.trim(),
            description = request.description,
            iconUrl = request.iconUrl,
            sortOrder = request.sortOrder,
            enabled = request.enabled,
            createdAt = now,
            updatedAt = now
        )
        categoryMapper.insert(entity)
        return toResponse(
            categoryMapper.selectById(entity.id)
                ?: throw IllegalStateException("分类创建后无法读取")
        )
    }

    /**
     * 更新分类资料，同时排除当前分类自身进行名称唯一性校验。
     */
    fun updateCategory(categoryId: String, request: PetCategoryRequest): PetCategory {
        validateCategory(request)
        val id = categoryId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        val current = categoryMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        ensureNameUnique(request.name, id)

        current.name = request.name.trim()
        current.description = request.description
        current.iconUrl = request.iconUrl
        current.sortOrder = request.sortOrder
        current.enabled = request.enabled
        current.updatedAt = LocalDateTime.now()
        categoryMapper.updateById(current)
        return toResponse(
            categoryMapper.selectById(id)
                ?: throw IllegalStateException("分类更新后无法读取")
        )
    }

    /**
     * 删除没有关联宠物的分类。
     *
     * @throws MockApiException 分类仍被宠物引用时返回冲突。
     */
    fun deleteCategory(categoryId: String) {
        val id = categoryId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        categoryMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
        val petCount = petMapper.selectCount(
            Wrappers.lambdaQuery<PetEntity>()
                .eq(PetEntity::categoryId, id)
        )
        if (petCount > 0) {
            throw MockApiException(
                HttpStatus.CONFLICT,
                40901,
                "该分类仍有关联宠物，请先迁移或删除关联宠物"
            )
        }
        categoryMapper.deleteById(id)
    }

    private fun toResponse(category: PetCategoryEntity): PetCategory {
        val petCount = petMapper.selectCount(
            Wrappers.lambdaQuery<PetEntity>()
                .eq(PetEntity::categoryId, category.id)
        )
        return category.toPetCategory(petCount.toInt())
    }

    private fun validateCategory(request: PetCategoryRequest) {
        if (request.name.isBlank() || request.name.length > 50) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "分类名称长度必须为 1-50 位")
        }
        if (request.sortOrder < 0) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 不能小于 0")
        }
        if (!request.description.isNullOrBlank() && request.description.length > 255) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "description 最多 255 个字符")
        }
    }

    private fun ensureNameUnique(name: String, excludeId: Long? = null) {
        val query = Wrappers.lambdaQuery<PetCategoryEntity>()
            .eq(PetCategoryEntity::name, name.trim())
        excludeId?.let { query.ne(PetCategoryEntity::id, it) }
        if (categoryMapper.selectCount(query) > 0) {
            throw MockApiException(HttpStatus.CONFLICT, 40901, "分类名称已存在")
        }
    }
}
