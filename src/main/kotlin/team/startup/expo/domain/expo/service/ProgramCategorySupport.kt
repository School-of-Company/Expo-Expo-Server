package team.startup.expo.domain.expo.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import team.startup.expo.domain.expo.entity.ProgramCategory
import team.startup.expo.domain.expo.presentation.dto.response.ProgramDefinition
import team.startup.expo.domain.expo.repository.ProgramCategoryRepository
import team.startup.expo.global.exception.ExpectedException

// 프로그램 카테고리 프리셋. 호출자가 트랜잭션과 박람회 행 락을 잡는다.
@Component
class ProgramCategorySupport(
    private val categories: ProgramCategoryRepository,
) {
    fun seedDefaults(expoId: String) {
        categories.saveAll(ProgramCategory.defaults(expoId))
    }

    // 카테고리를 고르면 그 규칙을 프로그램에 복사한다. 고르지 않으면 그대로 둔다(생성은 유형 기본값, 수정은 현재 값).
    fun apply(
        definition: ProgramDefinition,
        categoryId: Long?,
    ): ProgramDefinition {
        if (categoryId == null) return definition
        val category =
            categories.findByIdAndExpoId(categoryId, definition.expoId)
                ?: throw ExpectedException(HttpStatus.BAD_REQUEST, "이 박람회의 프로그램 카테고리가 아닙니다.")
        // 통합 전까지 출석 식별자는 프로그램 유형이 정한다(일반=참가자, 연수=연수자).
        if (category.personType != definition.programType.personType) {
            throw ExpectedException(HttpStatus.BAD_REQUEST, "프로그램 유형과 출석 대상이 다른 카테고리입니다.")
        }
        return definition.copy(
            categoryId = category.id,
            entryTimeCheck = category.entryTimeCheck,
            recordsLeave = category.recordsLeave,
            personType = category.personType,
        )
    }
}
