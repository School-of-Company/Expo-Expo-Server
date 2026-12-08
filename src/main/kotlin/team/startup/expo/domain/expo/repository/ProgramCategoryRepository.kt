package team.startup.expo.domain.expo.repository

import org.springframework.data.jpa.repository.JpaRepository
import team.startup.expo.domain.expo.entity.ProgramCategory

interface ProgramCategoryRepository : JpaRepository<ProgramCategory, Long> {
    fun findAllByExpoIdOrderBySortOrderAscIdAsc(expoId: String): List<ProgramCategory>

    fun findByIdAndExpoId(
        id: Long,
        expoId: String,
    ): ProgramCategory?
}
