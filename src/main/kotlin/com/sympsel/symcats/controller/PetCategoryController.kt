package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.model.request.PetCategoryRequest
import com.sympsel.symcats.model.response.PetCategory
import com.sympsel.symcats.service.PetCategoryService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 宠物分类公开查询与管理员维护接口。
 */
@RestController
@RequestMapping("/api/v1")
class PetCategoryController(
    private val petCategoryService: PetCategoryService
) {
    /**
     * 返回所有启用分类及其宠物数量。
     */
    @GetMapping("/pet-categories")
    fun listEnabledCategories(): ApiResponse<List<PetCategory>> =
        ApiResponse.success(petCategoryService.listEnabledCategories())

    /**
     * 获取启用分类详情。
     */
    @GetMapping("/pet-categories/{categoryId}")
    fun getEnabledCategory(
        @PathVariable categoryId: String
    ): ApiResponse<PetCategory> =
        ApiResponse.success(petCategoryService.getEnabledCategory(categoryId))

    /**
     * 管理员查询全部分类，包括停用分类。
     */
    @GetMapping("/admin/pet-categories")
    fun listAllCategories(): ApiResponse<List<PetCategory>> =
        ApiResponse.success(petCategoryService.listAllCategories())

    /**
     * 管理员获取任意状态分类详情。
     */
    @GetMapping("/admin/pet-categories/{categoryId}")
    fun getAnyCategory(
        @PathVariable categoryId: String
    ): ApiResponse<PetCategory> =
        ApiResponse.success(petCategoryService.getAnyCategory(categoryId))

    /**
     * 创建新的宠物分类。
     */
    @PostMapping("/admin/pet-categories")
    fun createCategory(
        @RequestBody request: PetCategoryRequest
    ): ResponseEntity<ApiResponse<PetCategory>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(petCategoryService.createCategory(request), "分类创建成功"))

    /**
     * 更新分类名称、描述、图标、排序和启用状态。
     */
    @PutMapping("/admin/pet-categories/{categoryId}")
    fun updateCategory(
        @PathVariable categoryId: String,
        @RequestBody request: PetCategoryRequest
    ): ApiResponse<PetCategory> =
        ApiResponse.success(petCategoryService.updateCategory(categoryId, request))

    /**
     * 删除没有关联宠物的分类。
     */
    @DeleteMapping("/admin/pet-categories/{categoryId}")
    fun deleteCategory(
        @PathVariable categoryId: String
    ): ResponseEntity<Void> {
        petCategoryService.deleteCategory(categoryId)
        return ResponseEntity.noContent().build()
    }
}
