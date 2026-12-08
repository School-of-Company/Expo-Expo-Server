package team.startup.expo.domain.training.presentation.dto.request

import com.fasterxml.jackson.annotation.JsonFormat
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import org.hibernate.validator.constraints.CodePointLength
import team.startup.expo.domain.expo.presentation.dto.request.NOTICE_PLACE_MAX_LENGTH
import team.startup.expo.domain.expo.presentation.dto.request.PROGRAM_TITLE_MAX_LENGTH
import team.startup.expo.domain.expo.presentation.dto.request.ProgramPolicyRequest
import team.startup.expo.domain.training.entity.Category
import java.time.LocalDateTime

data class AddTrainingProgramRequest(
    @field:NotNull
    @field:CodePointLength(max = PROGRAM_TITLE_MAX_LENGTH)
    @field:Schema(description = "제목", example = "예시 박람회")
    val title: String,
    @field:NotNull
    @field:JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @field:Schema(description = "시작 일시 (yyyy-MM-dd HH:mm)", example = "2030-01-01 10:00")
    val startedAt: LocalDateTime,
    @field:NotNull
    @field:JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @field:Schema(description = "종료 일시 (yyyy-MM-dd HH:mm)", example = "2030-01-01 11:00")
    val endedAt: LocalDateTime,
    @field:NotNull
    @field:Schema(description = "연수 구분 ESSENTIAL 또는 CHOICE", example = "ESSENTIAL")
    val category: Category,
    @field:Valid
    @field:Schema(description = "프로그램 모집 정책. 수정 요청에서 null이면 기존 정책 유지")
    val policy: ProgramPolicyRequest? = null,
    @field:CodePointLength(max = NOTICE_PLACE_MAX_LENGTH)
    @field:Schema(description = "Optional place: omitted/null preserves on update; blank clears; max 255 UTF-16 units, no control chars")
    val place: String? = null,
    @field:Positive
    @field:Schema(
        description =
            "같은 박람회의 프로그램 카테고리 식별자. 주면 카테고리의 출석 규칙을 복사합니다. " +
                "생성에서 생략하면 프로그램 유형의 기본 규칙, 수정에서 생략하면 현재 카테고리와 규칙을 유지합니다.",
        example = "1",
    )
    val categoryId: Long? = null,
)

data class UpdateTrainingProgramRequest(
    @field:NotNull
    @field:Schema(description = "식별자", example = "1")
    val id: Long,
    @field:NotNull
    @field:CodePointLength(max = PROGRAM_TITLE_MAX_LENGTH)
    @field:Schema(description = "제목", example = "예시 박람회")
    val title: String,
    @field:NotNull
    @field:JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @field:Schema(description = "시작 일시 (yyyy-MM-dd HH:mm)", example = "2030-01-01 10:00")
    val startedAt: LocalDateTime,
    @field:NotNull
    @field:JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @field:Schema(description = "종료 일시 (yyyy-MM-dd HH:mm)", example = "2030-01-01 11:00")
    val endedAt: LocalDateTime,
    @field:NotNull
    @field:Schema(description = "연수 구분 ESSENTIAL 또는 CHOICE", example = "ESSENTIAL")
    val category: Category,
    @field:Valid
    @field:Schema(description = "프로그램 모집 정책. 수정 요청에서 null이면 기존 정책 유지")
    val policy: ProgramPolicyRequest? = null,
    @field:jakarta.validation.constraints.Positive
    @field:Schema(description = "조회한 정의 버전", example = "1")
    val revision: Long? = null,
    @field:CodePointLength(max = NOTICE_PLACE_MAX_LENGTH)
    @field:Schema(description = "Optional place: omitted/null preserves on update; blank clears; max 255 UTF-16 units, no control chars")
    val place: String? = null,
    @field:Positive
    @field:Schema(
        description =
            "같은 박람회의 프로그램 카테고리 식별자. 주면 카테고리의 출석 규칙을 복사합니다. " +
                "생성에서 생략하면 프로그램 유형의 기본 규칙, 수정에서 생략하면 현재 카테고리와 규칙을 유지합니다.",
        example = "1",
    )
    val categoryId: Long? = null,
)
