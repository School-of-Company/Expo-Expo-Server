package team.startup.expo.domain.expo.service.impl

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import team.startup.expo.domain.expo.entity.ProgramCategory
import team.startup.expo.domain.expo.presentation.dto.request.CreateProgramCategoryRequest
import team.startup.expo.domain.expo.presentation.dto.request.PROGRAM_TITLE_MAX_LENGTH
import team.startup.expo.domain.expo.presentation.dto.request.validateNoticeLabel
import team.startup.expo.domain.expo.presentation.dto.response.ProgramCategoryResponse
import team.startup.expo.domain.expo.repository.ExpoRepository
import team.startup.expo.domain.expo.repository.ProgramCategoryRepository
import team.startup.expo.domain.expo.service.CreateProgramCategoryService
import team.startup.expo.global.exception.ExpectedException

@Service
class CreateProgramCategoryServiceImpl(
    private val expos: ExpoRepository,
    private val categories: ProgramCategoryRepository,
) : CreateProgramCategoryService {
    @Transactional
    override fun execute(
        expoId: String,
        request: CreateProgramCategoryRequest,
    ): ProgramCategoryResponse {
        val name = request.name.trim()
        validateNoticeLabel("프로그램 카테고리 이름", name, PROGRAM_TITLE_MAX_LENGTH)
        // 이름 중복과 정렬 순서를 박람회 행 락 아래에서 정한다.
        val expo = expos.findLockedById(expoId) ?: throw ExpectedException(HttpStatus.NOT_FOUND, "박람회를 찾지 못 했습니다.")
        if (expo.deletingAt != null) throw ExpectedException(HttpStatus.CONFLICT, "삭제 중인 박람회입니다.")
        val current = categories.findAllByExpoIdOrderBySortOrderAscIdAsc(expoId)
        if (current.any { it.name == name }) throw ExpectedException(HttpStatus.CONFLICT, "이미 있는 프로그램 카테고리 이름입니다.")
        val category =
            ProgramCategory(
                expoId = expoId,
                name = name,
                sortOrder = (current.maxOfOrNull { it.sortOrder } ?: 0) + 1,
                entryTimeCheck = request.entryTimeCheck,
                recordsLeave = request.recordsLeave,
                personType = request.personType,
            )
        return ProgramCategoryResponse.from(categories.save(category))
    }
}
