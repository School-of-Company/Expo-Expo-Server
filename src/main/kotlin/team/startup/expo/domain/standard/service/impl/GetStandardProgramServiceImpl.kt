package team.startup.expo.domain.standard.service.impl

import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import team.startup.expo.domain.expo.repository.ExpoRepository
import team.startup.expo.domain.expo.service.ExpoFeatureSupport
import team.startup.expo.domain.expo.service.ProgramPolicySupport
import team.startup.expo.domain.standard.presentation.dto.response.StandardProgramTitleResponse
import team.startup.expo.domain.standard.repository.StandardProgramRepository
import team.startup.expo.domain.standard.service.GetStandardProgramService
import team.startup.expo.global.common.time.EXPO_TIME_ZONE
import team.startup.expo.global.common.time.toProgramLocalDateTime
import team.startup.expo.global.exception.ExpectedException
import java.time.Instant
import java.time.ZoneId

@Service
class GetStandardProgramServiceImpl(
    private val expoRepository: ExpoRepository,
    private val policies: ProgramPolicySupport,
    private val features: ExpoFeatureSupport,
    private val standardProgramRepository: StandardProgramRepository,
) : GetStandardProgramService {
    @Transactional(readOnly = true)
    override fun execute(
        expoId: String,
        programId: Long,
    ): StandardProgramTitleResponse {
        expoRepository.findByIdOrNull(expoId)
            ?: throw ExpectedException(HttpStatus.NOT_FOUND, "박람회를 찾을 수 없습니다.")
        val program =
            standardProgramRepository.findByIdAndExpoId(programId, expoId)
                ?: throw ExpectedException(HttpStatus.NOT_FOUND, "일반 프로그램을 찾지 못 했습니다.")

        policies.ensureAvailable(expoId)
        return StandardProgramTitleResponse(
            id = requireNotNull(program.id),
            title = program.title,
            place = program.place,
            startedAt = toInstant(program.startedAt),
            endedAt = toInstant(program.endedAt),
            expoId = expoId,
            groupId = program.groupId,
            policy = policies.policy(program.policyJson),
            revision = program.revision,
            featureEnabled = features.enabled(expoId, "STANDARD_PROGRAM"),
            categoryId = program.categoryId,
            entryTimeCheck = program.entryTimeCheck,
            recordsLeave = program.recordsLeave,
            personType = program.personType,
        )
    }

    // 일반 프로그램 일정은 관리자 화면 입력(KST 지역 일시)을 문자열로 저장한다. 비어 있거나 읽을 수 없으면 null.
    private fun toInstant(value: String?): Instant? =
        value
            ?.takeIf { it.isNotBlank() }
            ?.let {
                runCatching {
                    it
                        .trim()
                        .toProgramLocalDateTime()
                        .atZone(SEOUL)
                        .toInstant()
                }.getOrNull()
            }

    private companion object {
        val SEOUL: ZoneId = ZoneId.of(EXPO_TIME_ZONE)
    }
}
