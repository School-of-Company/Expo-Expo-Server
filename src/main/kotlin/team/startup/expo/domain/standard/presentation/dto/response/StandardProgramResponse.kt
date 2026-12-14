package team.startup.expo.domain.standard.presentation.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import team.startup.expo.domain.expo.entity.ProgramPersonType
import team.startup.expo.domain.expo.presentation.dto.request.ProgramPolicyRequest
import team.startup.expo.domain.expo.presentation.dto.response.ProgramType
import java.time.Instant
import java.util.UUID

data class StandardProgramResponse(
    @field:Schema(description = "식별자", example = "1")
    val id: Long,
    @field:Schema(description = "제목", example = "예시 박람회")
    val title: String,
    @field:Schema(description = "시작 일시 (ISO 8601 지역 일시)", example = "2030-01-01T10:00")
    val startedAt: String,
    @field:Schema(description = "종료 일시 (ISO 8601 지역 일시)", example = "2030-01-01T11:00")
    val endedAt: String,
    @field:Schema(description = "박람회 식별자", example = "sample-expo")
    val expoId: String? = null,
    @field:Schema(description = "프로그램 유형", example = "STANDARD")
    val programType: ProgramType = ProgramType.STANDARD,
    @field:Schema(description = "프로그램 묶음 식별자", example = "00000000-0000-0000-0000-000000000001")
    val groupId: UUID? = null,
    @field:Schema(description = "프로그램 모집 정책. 수정 요청에서 null이면 기존 정책 유지")
    val policy: ProgramPolicyRequest? = null,
    @field:Schema(description = "조회한 정의 버전", example = "1")
    val revision: Long = 1,
    @field:Schema(description = "진행 중 변경의 다음 버전", example = "2")
    val pendingRevision: Long? = null,
    @field:Schema(description = "Session place; null means location to be announced")
    val place: String? = null,
    @field:Schema(
        description =
            "이 프로그램 종류 기능(STANDARD_PROGRAM/TRAINING_PROGRAM)의 실효 값. false면 신규 신청을 받지 않으며(FEATURE_DISABLED) " +
                "빈 목록·없는 프로그램과 다릅니다. 목록·내부 조회에서만 채웁니다.",
        example = "true",
        nullable = true,
    )
    val featureEnabled: Boolean? = null,
)

data class StandardProgramParticipantResponse(
    @field:Schema(description = "식별자", example = "1")
    val id: Long,
    @field:Schema(description = "참가자 이름", example = "가상 참가자")
    val name: String,
    @field:Schema(description = "프로그램 제목", example = "예시 프로그램")
    val programName: String,
    @field:Schema(description = "출석 여부", example = "true")
    val status: Boolean,
    @field:Schema(description = "입장 시각 HH:mm", example = "10:00")
    val entryTime: String?,
    @field:Schema(description = "퇴장 시각 HH:mm", example = "11:00")
    val leaveTime: String?,
)

data class StandardProgramTitleResponse(
    @field:Schema(description = "식별자", example = "1")
    val id: Long,
    @field:Schema(description = "제목", example = "예시 박람회")
    val title: String,
    @field:Schema(description = "시작 일시 (UTC instant, 관리자 일정은 KST 기준으로 변환). 일정이 없으면 null", example = "2030-01-01T01:00:00Z")
    val startedAt: Instant? = null,
    @field:Schema(description = "종료 일시 (UTC instant, 관리자 일정은 KST 기준으로 변환). 일정이 없으면 null", example = "2030-01-01T02:00:00Z")
    val endedAt: Instant? = null,
    @field:Schema(description = "박람회 식별자", example = "sample-expo")
    val expoId: String? = null,
    @field:Schema(description = "프로그램 유형", example = "STANDARD")
    val programType: ProgramType = ProgramType.STANDARD,
    @field:Schema(description = "프로그램 묶음 식별자", example = "00000000-0000-0000-0000-000000000001")
    val groupId: UUID? = null,
    @field:Schema(description = "프로그램 모집 정책. 수정 요청에서 null이면 기존 정책 유지")
    val policy: ProgramPolicyRequest? = null,
    @field:Schema(description = "조회한 정의 버전", example = "1")
    val revision: Long = 1,
    @field:Schema(description = "진행 중 변경의 다음 버전", example = "2")
    val pendingRevision: Long? = null,
    @field:Schema(description = "Session place; null means location to be announced")
    val place: String? = null,
    @field:Schema(
        description =
            "이 프로그램 종류 기능(STANDARD_PROGRAM/TRAINING_PROGRAM)의 실효 값. false면 신규 신청을 받지 않으며(FEATURE_DISABLED) " +
                "빈 목록·없는 프로그램과 다릅니다. 목록·내부 조회에서만 채웁니다.",
        example = "true",
        nullable = true,
    )
    val featureEnabled: Boolean? = null,
    @field:Schema(description = "프로그램 카테고리 식별자. 고르지 않았거나 카테고리가 지워졌으면 null", example = "1", nullable = true)
    val categoryId: Long?,
    @field:Schema(description = "입실 시간대 검사 여부", example = "true")
    val entryTimeCheck: Boolean,
    @field:Schema(description = "퇴장 기록 여부", example = "true")
    val recordsLeave: Boolean,
    @field:Schema(description = "출석 식별자 종류 PARTICIPANT 또는 TRAINEE", example = "PARTICIPANT")
    val personType: ProgramPersonType,
)
