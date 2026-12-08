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
 * 宠物分类控制器
 *
 * @author Sympsel
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/v1")
class PetCategoryController(
    private val petCategoryService: PetCategoryService
) {
    @GetMapping("/pet-categories")
    fun listEnabledCategories(): ApiResponse<List<PetCategory>> =
        ApiResponse.success(petCategoryService.listEnabledCategories())

    @GetMapping("/pet-categories/{categoryId}")
    fun getEnabledCategory(
        @PathVariable categoryId: String
    ): ApiResponse<PetCategory> =
        ApiResponse.success(petCategoryService.getEnabledCategory(categoryId))

    @GetMapping("/admin/pet-categories")
    fun listAllCategories(): ApiResponse<List<PetCategory>> =
        ApiResponse.success(petCategoryService.listAllCategories())

    @GetMapping("/admin/pet-categories/{categoryId}")
    fun getAnyCategory(
        @PathVariable categoryId: String
    ): ApiResponse<PetCategory> =
        ApiResponse.success(petCategoryService.getAnyCategory(categoryId))

    @PostMapping("/admin/pet-categories")
    fun createCategory(
        @RequestBody request: PetCategoryRequest
    ): ResponseEntity<ApiResponse<PetCategory>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(petCategoryService.createCategory(request), "分类创建成功"))

    @PutMapping("/admin/pet-categories/{categoryId}")
    fun updateCategory(
        @PathVariable categoryId: String,
        @RequestBody request: PetCategoryRequest
    ): ApiResponse<PetCategory> =
        ApiResponse.success(petCategoryService.updateCategory(categoryId, request))

    @DeleteMapping("/admin/pet-categories/{categoryId}")
    fun deleteCategory(
        @PathVariable categoryId: String
    ): ResponseEntity<Void> {
        petCategoryService.deleteCategory(categoryId)
        return ResponseEntity.noContent().build()
    }
}
