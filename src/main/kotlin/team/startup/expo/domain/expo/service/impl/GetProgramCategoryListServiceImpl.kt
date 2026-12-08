package team.startup.expo.domain.expo.service.impl

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import team.startup.expo.domain.expo.presentation.dto.response.ProgramCategoryResponse
import team.startup.expo.domain.expo.repository.ExpoRepository
import team.startup.expo.domain.expo.repository.ProgramCategoryRepository
import team.startup.expo.domain.expo.service.GetProgramCategoryListService
import team.startup.expo.global.exception.ExpectedException

@Service
class GetProgramCategoryListServiceImpl(
    private val expos: ExpoRepository,
    private val categories: ProgramCategoryRepository,
) : GetProgramCategoryListService {
    @Transactional(readOnly = true)
    override fun execute(expoId: String): List<ProgramCategoryResponse> {
        if (!expos.existsById(expoId)) throw ExpectedException(HttpStatus.NOT_FOUND, "박람회를 찾지 못 했습니다.")
        return categories.findAllByExpoIdOrderBySortOrderAscIdAsc(expoId).map(ProgramCategoryResponse::from)
    }
}
