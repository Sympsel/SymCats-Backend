package com.sympsel.symcats

import com.jayway.jsonpath.JsonPath
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(properties = ["symcats.mock.upload-dir=build/test-uploads"])
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MockApiRoutesTest @Autowired constructor(
    private val mockMvc: MockMvc
) {
    @Test
    fun documentedMockApisAreUsable() {
        mockMvc.perform(get("/api/v1/pets"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.total").value(8))
            .andExpect(jsonPath("$.data.records[0].id").isString)

        mockMvc.perform(get("/api/v1/not-found"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value(40401))

        mockMvc.perform(get("/api/v1/pet-categories"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(11))

        mockMvc.perform(get("/api/v1/announcements"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(7))
            .andExpect(jsonPath("$.data.records[0].pinned").value(true))

        val userLogin = mockMvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"account":"petlover","password":"Pet@123456"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.data.user.username").value("petlover"))
            .andReturn()
            .response
            .contentAsString
        val userToken = JsonPath.read<String>(userLogin, "$.data.accessToken")

        val adminLogin = mockMvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"account":"admin","password":"Admin@123456"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.user.role").value("ADMIN"))
            .andReturn()
            .response
            .contentAsString
        val adminToken = JsonPath.read<String>(adminLogin, "$.data.accessToken")

        mockMvc.perform(get("/api/v1/admin/announcements"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.code").value(40101))

        mockMvc.perform(
            get("/api/v1/admin/announcements")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.code").value(40301))

        mockMvc.perform(
            get("/api/v1/users/me")
                .header("Authorization", "Bearer invalid-token")
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.code").value(40101))

        mockMvc.perform(
            post("/api/v1/auth/login")
                .header("Authorization", "Bearer invalid-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"account":"petlover","password":"Pet@123456"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.user.username").value("petlover"))

        mockMvc.perform(
            get("/api/v1/admin/announcements")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(12))

        mockMvc.perform(
            get("/api/v1/admin/announcements")
                .header("Authorization", "Bearer $adminToken")
                .param("status", "DRAFT")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(3))

        mockMvc.perform(
            get("/api/v1/admin/pet-categories")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(12))

        mockMvc.perform(get("/api/v1/consultations"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(5))
            .andExpect(jsonPath("$.data.records[0].visibility").value("PUBLIC"))

        mockMvc.perform(
            get("/api/v1/consultations")
                .param("category", "ADOPTION")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(2))

        mockMvc.perform(
            get("/api/v1/admin/consultations")
                .header("Authorization", "Bearer $adminToken")
                .param("status", "ANSWERED")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(6))

        mockMvc.perform(
            get("/api/v1/admin/dashboard/summary")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.availablePetCount").value(8))

        mockMvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"account":"petlover","password":"wrong-password"}""")
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.code").value(40101))

        mockMvc.perform(
            get("/api/v1/users/me")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.username").value("petlover"))

        val secondUserLogin = mockMvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"account":"lindaxiao","password":"Pet@123456"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.user.username").value("lindaxiao"))
            .andReturn()
            .response
            .contentAsString
        val secondUserToken = JsonPath.read<String>(
            secondUserLogin,
            "$.data.accessToken"
        )

        mockMvc.perform(
            get("/api/v1/users/me")
                .header("Authorization", "Bearer $secondUserToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.username").value("lindaxiao"))
            .andExpect(jsonPath("$.data.nickname").value("林晓"))

        mockMvc.perform(
            get("/api/v1/users/me/overview")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.pendingApplicationCount").value(1))

        mockMvc.perform(
            get("/api/v1/admin/users")
                .header("Authorization", "Bearer $adminToken")
                .param("page", "1")
                .param("size", "2")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.records.length()").value(2))
            .andExpect(jsonPath("$.data.total").value(12))

        mockMvc.perform(
            get("/api/v1/admin/users")
                .header("Authorization", "Bearer $adminToken")
                .param("role", "NOT_A_ROLE")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value(40001))

        val registrationBody = mockMvc.perform(
            post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username":"mock_user_01",
                      "password":"Pet@123456",
                      "nickname":"Mock 用户",
                      "phone":"13100131001",
                      "email":"mock01@example.com"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.role").value("USER"))
            .andReturn()
            .response
            .contentAsString
        val registeredUserId = JsonPath.read<String>(registrationBody, "$.data.id")

        mockMvc.perform(
            patch("/api/v1/admin/users/$registeredUserId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"DISABLED","remark":"自动化测试"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.status").value("DISABLED"))

        mockMvc.perform(
            patch("/api/v1/admin/users/$registeredUserId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"LOCKED"}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value(40001))

        val categoryBody = mockMvc.perform(
            post("/api/v1/admin/pet-categories")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "name":"测试小宠",
                      "description":"Controller mock 测试分类",
                      "sortOrder":9,
                      "enabled":true
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andReturn()
            .response
            .contentAsString
        val categoryId = JsonPath.read<String>(categoryBody, "$.data.id")

        mockMvc.perform(
            put("/api/v1/admin/pet-categories/$categoryId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "name":"测试小宠（已修改）",
                      "description":"修改后的分类",
                      "sortOrder":10,
                      "enabled":true
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.name").value("测试小宠（已修改）"))

        val petBody = mockMvc.perform(
            post("/api/v1/admin/pets")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "name":"测试宠物",
                      "categoryId":"$categoryId",
                      "breed":"测试品种",
                      "gender":"UNKNOWN",
                      "ageMonths":5,
                      "healthStatus":"HEALTHY",
                      "description":"自动化接口测试数据",
                      "imageUrls":[],
                      "status":"DRAFT"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.status").value("DRAFT"))
            .andReturn()
            .response
            .contentAsString
        val petId = JsonPath.read<String>(petBody, "$.data.id")

        mockMvc.perform(
            put("/api/v1/admin/pets/$petId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "name":"测试宠物（已修改）",
                      "categoryId":"$categoryId",
                      "breed":"测试品种",
                      "gender":"UNKNOWN",
                      "ageMonths":6,
                      "healthStatus":"HEALTHY",
                      "imageUrls":[]
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.ageMonths").value(6))

        mockMvc.perform(
            patch("/api/v1/admin/pets/$petId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"AVAILABLE"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.status").value("AVAILABLE"))

        mockMvc.perform(
            delete("/api/v1/admin/pets/$petId")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isNoContent)

        mockMvc.perform(
            delete("/api/v1/admin/pet-categories/$categoryId")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isNoContent)

        val applicationBody = mockMvc.perform(
            post("/api/v1/adoption-applications")
                .header("Authorization", "Bearer $userToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "petId":"1839200012345679103",
                      "contactPhone":"13800138000",
                      "occupation":"软件工程师",
                      "housingType":"RENTED",
                      "familyAgreed":true,
                      "hasPetExperience":true,
                      "currentPetDescription":"无",
                      "dailyCarePlan":"每日早晚喂食并观察状态",
                      "emergencyPlan":"联系同住家人并前往宠物医院",
                      "acceptHomeVisit":true,
                      "acceptFollowUp":true
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.status").value("PENDING"))
            .andExpect(jsonPath("$.data.applicant.id").value("1839200012345678901"))
            .andReturn()
            .response
            .contentAsString
        val applicationId = JsonPath.read<String>(applicationBody, "$.data.id")

        mockMvc.perform(
            get("/api/v1/users/me/adoption-applications")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(4))

        mockMvc.perform(
            get("/api/v1/adoption-applications/$applicationId")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(applicationId))

        mockMvc.perform(
            delete("/api/v1/adoption-applications/$applicationId")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isNoContent)

        mockMvc.perform(
            get("/api/v1/admin/adoption-applications")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(13))

        mockMvc.perform(
            patch("/api/v1/admin/adoption-applications/1839200012345679204")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"REJECTED","reviewRemark":"测试拒绝原因"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.status").value("REJECTED"))
            .andExpect(jsonPath("$.data.reviewer.id").value("1839200012345678999"))

        val announcementBody = mockMvc.perform(
            post("/api/v1/admin/announcements")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "title":"接口测试公告",
                      "summary":"用于验证公告管理流程",
                      "content":"公告正文",
                      "pinned":false,
                      "status":"DRAFT"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andReturn()
            .response
            .contentAsString
        val announcementId = JsonPath.read<String>(announcementBody, "$.data.id")

        mockMvc.perform(
            patch("/api/v1/admin/announcements/$announcementId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"PUBLISHED"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.publishedAt").isString)

        mockMvc.perform(get("/api/v1/announcements/$announcementId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.title").value("接口测试公告"))

        mockMvc.perform(
            delete("/api/v1/admin/announcements/$announcementId")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isNoContent)

        val consultationBody = mockMvc.perform(
            post("/api/v1/consultations")
                .header("Authorization", "Bearer $userToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "category":"PET_CARE",
                      "subject":"接口测试咨询",
                      "content":"这是一条自动化测试咨询",
                      "visibility":"PUBLIC"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)
            .andReturn()
            .response
            .contentAsString
        val consultationId = JsonPath.read<String>(consultationBody, "$.data.id")

        mockMvc.perform(
            get("/api/v1/users/me/consultations")
                .header("Authorization", "Bearer $userToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(4))

        mockMvc.perform(
            post("/api/v1/consultations/$consultationId/replies")
                .header("Authorization", "Bearer $userToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"content":"追加测试问题"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.sender.id").value("1839200012345678901"))

        mockMvc.perform(
            post("/api/v1/admin/consultations/$consultationId/replies")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"content":"管理员测试回复"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.sender.id").value("1839200012345678999"))
            .andExpect(jsonPath("$.data.sender.role").value("ADMIN"))

        mockMvc.perform(
            patch("/api/v1/admin/consultations/$consultationId")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"CLOSED"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.status").value("CLOSED"))

        mockMvc.perform(
            get("/api/v1/admin/consultations")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.total").value(13))

        val pngBytes = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
        )
        val image = MockMultipartFile(
            "file",
            "mock.png",
            "image/png",
            pngBytes
        )
        mockMvc.perform(
            multipart("/api/v1/files/images")
                .header("Authorization", "Bearer $userToken")
                .file(image)
                .param("purpose", "PET")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.url").value(org.hamcrest.Matchers.startsWith("/uploads/")))

        mockMvc.perform(
            put("/api/v1/users/me/password")
                .header("Authorization", "Bearer $userToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"oldPassword":"wrong","newPassword":"NewPet@654321"}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value(40001))
    }
}
