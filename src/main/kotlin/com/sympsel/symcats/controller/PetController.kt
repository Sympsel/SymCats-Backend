package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.request.CreatePetRequest
import com.sympsel.symcats.model.request.PetStatusUpdateRequest
import com.sympsel.symcats.model.request.UpdatePetRequest
import com.sympsel.symcats.model.response.Pet
import com.sympsel.symcats.service.PetService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 宠物公开查询与管理员维护接口。
 */
@RestController
@RequestMapping("/api/v1")
class PetController(
    private val petService: PetService
) {
    /**
     * 分页查询公开宠物，仅暴露待领养和已领养状态。
     */
    @GetMapping("/pets")
    fun listPublicPets(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) categoryId: String?,
        @RequestParam(required = false) gender: Gender?,
        @RequestParam(required = false) healthStatus: PetHealthStatus?,
        @RequestParam(required = false) status: PetStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Pet>> =
        ApiResponse.success(
            petService.listPublicPets(
                keyword,
                categoryId,
                gender,
                healthStatus,
                status,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    /**
     * 获取公开宠物详情。
     */
    @GetMapping("/pets/{petId}")
    fun getPublicPet(@PathVariable petId: String): ApiResponse<Pet> =
        ApiResponse.success(petService.getPublicPet(petId))

    /**
     * 管理员分页查询全部状态宠物。
     */
    @GetMapping("/admin/pets")
    fun listAdminPets(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) categoryId: String?,
        @RequestParam(required = false) gender: Gender?,
        @RequestParam(required = false) healthStatus: PetHealthStatus?,
        @RequestParam(required = false) status: PetStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Pet>> =
        ApiResponse.success(
            petService.listAdminPets(
                keyword,
                categoryId,
                gender,
                healthStatus,
                status,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    /**
     * 管理员获取任意状态宠物详情。
     */
    @GetMapping("/admin/pets/{petId}")
    fun getAdminPet(@PathVariable petId: String): ApiResponse<Pet> =
        ApiResponse.success(petService.getAdminPet(petId))

    /**
     * 创建宠物及其图片记录。
     */
    @PostMapping("/admin/pets")
    fun createPet(
        @RequestBody request: CreatePetRequest
    ): ResponseEntity<ApiResponse<Pet>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(petService.createPet(request), "宠物创建成功"))

    /**
     * 更新宠物基础资料和图片集合。
     */
    @PutMapping("/admin/pets/{petId}")
    fun updatePet(
        @PathVariable petId: String,
        @RequestBody request: UpdatePetRequest
    ): ApiResponse<Pet> =
        ApiResponse.success(petService.updatePet(petId, request))

    /**
     * 按业务状态机切换宠物发布状态。
     */
    @PatchMapping("/admin/pets/{petId}")
    fun updatePetStatus(
        @PathVariable petId: String,
        @RequestBody request: PetStatusUpdateRequest
    ): ApiResponse<Pet> =
        ApiResponse.success(petService.updatePetStatus(petId, request))

    /**
     * 删除没有生效领养申请的宠物。
     */
    @DeleteMapping("/admin/pets/{petId}")
    fun deletePet(@PathVariable petId: String): ResponseEntity<Void> {
        petService.deletePet(petId)
        return ResponseEntity.noContent().build()
    }
}
