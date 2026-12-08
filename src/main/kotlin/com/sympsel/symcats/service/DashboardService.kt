package com.sympsel.symcats.service

import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.PetStatus
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.response.DashboardSummary
import org.springframework.stereotype.Service

@Service
class DashboardService(
    private val mapper: MockDataMapper
) {
    fun getSummary(): DashboardSummary =
        DashboardSummary(
            availablePetCount = mapper.pets.values.count { it.status == PetStatus.AVAILABLE }.toLong(),
            adoptedPetCount = mapper.pets.values.count { it.status == PetStatus.ADOPTED }.toLong(),
            pendingApplicationCount = mapper.adoptionApplications.values
                .count { it.status == AdoptionApplicationStatus.PENDING }
                .toLong(),
            pendingConsultationCount = mapper.consultations.values
                .count { it.status == ConsultationStatus.PENDING }
                .toLong(),
            activeUserCount = mapper.users.values
                .count { it.profile.status == UserStatus.ACTIVE }
                .toLong()
        )
}
