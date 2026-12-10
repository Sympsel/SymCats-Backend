package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.sympsel.symcats.mapper.AdoptionApplicationMapper
import com.sympsel.symcats.mapper.ConsultationMapper
import com.sympsel.symcats.mapper.PetMapper
import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.entity.AdoptionApplicationEntity
import com.sympsel.symcats.model.entity.ConsultationEntity
import com.sympsel.symcats.model.entity.PetEntity
import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.response.DashboardSummary
import org.springframework.stereotype.Service

/**
 * 管理端仪表盘统计服务。
 */
@Service
class DashboardService(
    private val petMapper: PetMapper,
    private val applicationMapper: AdoptionApplicationMapper,
    private val consultationMapper: ConsultationMapper,
    private val userMapper: UserMapper
) {
    /**
     * 汇总宠物、申请、咨询和用户的核心运营指标。
     */
    fun getSummary(): DashboardSummary =
        DashboardSummary(
            availablePetCount = petMapper.selectCount(
                Wrappers.lambdaQuery<PetEntity>()
                    .eq(PetEntity::status, PetStatus.AVAILABLE)
            ),
            adoptedPetCount = petMapper.selectCount(
                Wrappers.lambdaQuery<PetEntity>()
                    .eq(PetEntity::status, PetStatus.ADOPTED)
            ),
            pendingApplicationCount = applicationMapper.selectCount(
                Wrappers.lambdaQuery<AdoptionApplicationEntity>()
                    .eq(
                        AdoptionApplicationEntity::status,
                        AdoptionApplicationStatus.PENDING
                    )
            ),
            pendingConsultationCount = consultationMapper.selectCount(
                Wrappers.lambdaQuery<ConsultationEntity>()
                    .eq(ConsultationEntity::status, ConsultationStatus.PENDING)
            ),
            activeUserCount = userMapper.selectCount(
                Wrappers.lambdaQuery<UserEntity>()
                    .eq(UserEntity::status, UserStatus.ACTIVE)
            )
        )
}
