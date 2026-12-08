package team.startup.expo.domain.expo.presentation.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import org.hibernate.validator.constraints.CodePointLength
import team.startup.expo.domain.expo.entity.ProgramPersonType

data class CreateProgramCategoryRequest(
    @field:NotBlank
    @field:CodePointLength(max = PROGRAM_TITLE_MAX_LENGTH)
    @field:Schema(description = "카테고리 이름. 같은 박람회 안에서 겹칠 수 없습니다.", example = "네트워킹")
    val name: String,
    @field:Schema(description = "입실 시간대 검사 여부 프리셋", example = "true")
    val entryTimeCheck: Boolean,
    @field:Schema(description = "퇴장 기록 여부 프리셋", example = "false")
    val recordsLeave: Boolean,
    @field:Schema(description = "출석 식별자 종류 PARTICIPANT(일반 프로그램) 또는 TRAINEE(연수)", example = "PARTICIPANT")
    val personType: ProgramPersonType,
)
