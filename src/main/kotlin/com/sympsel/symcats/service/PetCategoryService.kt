package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.request.PetCategoryRequest
import com.sympsel.symcats.model.response.PetCategory
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class PetCategoryService(
    private val mapper: MockDataMapper
) {
    fun listEnabledCategories(): List<PetCategory> =
        mapper.categories.values
            .filter { it.enabled }
            .sortedWith(compareBy<PetCategory> { it.sortOrder }.thenByDescending { it.createdAt })
            .map(mapper::categoryView)

    fun getEnabledCategory(categoryId: String): PetCategory =
        mapper.categories[categoryId]
            ?.takeIf { it.enabled }
            ?.let(mapper::categoryView)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")

    fun listAllCategories(): List<PetCategory> =
        mapper.categories.values
            .sortedWith(compareBy<PetCategory> { it.sortOrder }.thenByDescending { it.createdAt })
            .map(mapper::categoryView)

    fun getAnyCategory(categoryId: String): PetCategory =
        mapper.categories[categoryId]
            ?.let(mapper::categoryView)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")

    fun createCategory(request: PetCategoryRequest): PetCategory {
        validateCategory(request)

        synchronized(mapper) {
            ensureNameUnique(request.name)
            val now = ApiTime.now()
            val category = PetCategory(
                id = mapper.nextId(),
                name = request.name.trim(),
                description = request.description,
                iconUrl = request.iconUrl,
                sortOrder = request.sortOrder,
                enabled = request.enabled,
                petCount = 0,
                createdAt = now,
                updatedAt = now
            )
            mapper.categories[category.id] = category
            return category
        }
    }

    fun updateCategory(categoryId: String, request: PetCategoryRequest): PetCategory {
        validateCategory(request)

        synchronized(mapper) {
            val current = mapper.categories[categoryId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
            ensureNameUnique(request.name, categoryId)
            val updated = current.copy(
                name = request.name.trim(),
                description = request.description,
                iconUrl = request.iconUrl,
                sortOrder = request.sortOrder,
                enabled = request.enabled,
                updatedAt = ApiTime.now()
            )
            mapper.categories[categoryId] = updated
            mapper.pets.replaceAll { _, pet ->
                if (pet.category.id == categoryId) {
                    pet.copy(category = pet.category.copy(name = updated.name))
                } else {
                    pet
                }
            }
            return mapper.categoryView(updated)
        }
    }

    fun deleteCategory(categoryId: String) {
        synchronized(mapper) {
            mapper.categories[categoryId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "分类不存在")
            if (mapper.pets.values.any { it.category.id == categoryId }) {
                throw MockApiException(
                    HttpStatus.CONFLICT,
                    40901,
                    "该分类仍有关联宠物，请先迁移或删除关联宠物"
                )
            }
            mapper.categories.remove(categoryId)
        }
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

    private fun ensureNameUnique(name: String, excludeId: String? = null) {
        if (mapper.categories.values.any {
                it.id != excludeId && it.name.equals(name.trim(), ignoreCase = true)
            }
        ) {
            throw MockApiException(HttpStatus.CONFLICT, 40901, "分类名称已存在")
        }
    }
}
