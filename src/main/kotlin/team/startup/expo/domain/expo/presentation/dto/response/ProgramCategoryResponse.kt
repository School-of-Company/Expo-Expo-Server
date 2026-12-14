package team.startup.expo.domain.expo.presentation.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import team.startup.expo.domain.expo.entity.ProgramCategory
import team.startup.expo.domain.expo.entity.ProgramPersonType

data class ProgramCategoryResponse(
    @field:Schema(description = "카테고리 식별자", example = "1")
    val id: Long,
    @field:Schema(description = "카테고리 이름", example = "강연·세미나")
    val name: String,
    @field:Schema(description = "정렬 순서(작을수록 앞)", example = "1")
    val sortOrder: Int,
    @field:Schema(description = "입실 시간대 검사 여부 프리셋", example = "true")
    val entryTimeCheck: Boolean,
    @field:Schema(description = "퇴장 기록 여부 프리셋", example = "false")
    val recordsLeave: Boolean,
    @field:Schema(description = "출석 식별자 종류 PARTICIPANT 또는 TRAINEE", example = "PARTICIPANT")
    val personType: ProgramPersonType,
) {
    companion object {
        fun from(category: ProgramCategory): ProgramCategoryResponse =
            ProgramCategoryResponse(
                id = category.id,
                name = category.name,
                sortOrder = category.sortOrder,
                entryTimeCheck = category.entryTimeCheck,
                recordsLeave = category.recordsLeave,
                personType = category.personType,
            )
    }
}
