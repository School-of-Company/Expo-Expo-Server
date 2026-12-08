package team.startup.expo.domain.expo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.springframework.http.HttpStatus
import org.springframework.transaction.support.TransactionTemplate
import team.startup.expo.domain.expo.entity.Expo
import team.startup.expo.domain.expo.entity.ProgramCategory
import team.startup.expo.domain.expo.entity.ProgramPersonType
import team.startup.expo.domain.expo.presentation.dto.response.ProgramDefinition
import team.startup.expo.domain.expo.presentation.dto.response.ProgramType
import team.startup.expo.domain.expo.repository.ExpoRepository
import team.startup.expo.domain.expo.repository.ProgramCategoryRepository
import team.startup.expo.domain.expo.repository.ProgramChangeRepository
import team.startup.expo.domain.expo.repository.ProgramFormChangeRepository
import team.startup.expo.domain.expo.service.AdminAccessSupport
import team.startup.expo.domain.expo.service.ExpoEventSupport
import team.startup.expo.domain.expo.service.ProgramCategorySupport
import team.startup.expo.domain.expo.service.ProgramPolicyClient
import team.startup.expo.domain.expo.service.ProgramPolicySupport
import team.startup.expo.domain.expo.service.impl.DeleteProgramCategoryServiceImpl
import team.startup.expo.domain.standard.repository.StandardProgramRepository
import team.startup.expo.domain.training.entity.Category
import team.startup.expo.domain.training.repository.TrainingProgramRepository
import team.startup.expo.domain.training.repository.TrainingSmsOutboxRepository
import team.startup.expo.global.exception.ExpectedException
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.util.UUID

class ProgramCategoryTests {
    private val expos = mock(ExpoRepository::class.java)
    private val changes = mock(ProgramChangeRepository::class.java)
    private val repository = mock(ProgramCategoryRepository::class.java)
    private val events = mock(ExpoEventSupport::class.java)
    private val categories = ProgramCategorySupport(repository)
    private val mapper = jacksonObjectMapper()
    private val policies =
        ProgramPolicySupport(
            mock(AdminAccessSupport::class.java),
            expos,
            mock(TrainingSmsOutboxRepository::class.java),
            changes,
            mock(StandardProgramRepository::class.java),
            mock(TrainingProgramRepository::class.java),
            mock(ProgramPolicyClient::class.java),
            mock(TransactionTemplate::class.java),
            mapper,
            mock(ProgramFormChangeRepository::class.java),
            events,
            categories,
        )
    private val workshop = ProgramCategory(EXPO, "워크숍", 3, true, true, ProgramPersonType.PARTICIPANT, id = 10)
    private val training = ProgramCategory(EXPO, "연수", 4, false, true, ProgramPersonType.TRAINEE, id = 11)
    private val talk = ProgramCategory(EXPO, "강연·세미나", 1, true, false, ProgramPersonType.PARTICIPANT, id = 12)

    @Test
    fun `새 박람회 기본 카테고리는 정해진 순서와 출석 규칙을 가진다`() {
        val defaults = ProgramCategory.defaults(EXPO)

        defaults.map { listOf(it.name, it.sortOrder, it.entryTimeCheck, it.recordsLeave, it.personType) } shouldBe
            listOf(
                listOf("강연·세미나", 1, true, false, ProgramPersonType.PARTICIPANT),
                listOf("체험", 2, true, false, ProgramPersonType.PARTICIPANT),
                listOf("워크숍", 3, true, true, ProgramPersonType.PARTICIPANT),
                listOf("연수", 4, false, true, ProgramPersonType.TRAINEE),
                listOf("상담·멘토링", 5, false, false, ProgramPersonType.PARTICIPANT),
                listOf("공연·행사", 6, false, false, ProgramPersonType.PARTICIPANT),
            )
        defaults.all { it.expoId == EXPO } shouldBe true
    }

    @Test
    fun `카테고리 없이 만든 프로그램은 지금의 출석 동작을 기본값으로 가진다`() {
        allowWrites()

        val standard = policies.create(EXPO, ProgramType.STANDARD, "일반", START, END, null, null)
        val trainingProgram = policies.create(EXPO, ProgramType.TRAINING, "연수", START, END, Category.CHOICE, null)

        rules(standard) shouldBe listOf(null, true, true, ProgramPersonType.PARTICIPANT)
        rules(trainingProgram) shouldBe listOf(null, false, true, ProgramPersonType.TRAINEE)
        verifyNoInteractions(repository)
    }

    @Test
    fun `카테고리를 고르면 그 박람회 카테고리의 출석 규칙을 프로그램에 복사한다`() {
        allowWrites()
        `when`(repository.findByIdAndExpoId(10, EXPO)).thenReturn(workshop)
        `when`(repository.findByIdAndExpoId(11, EXPO)).thenReturn(training)

        val standard = policies.create(EXPO, ProgramType.STANDARD, "일반", START, END, null, null, categoryId = 10)
        val trainingProgram = policies.create(EXPO, ProgramType.TRAINING, "연수", START, END, Category.CHOICE, null, categoryId = 11)

        rules(standard) shouldBe listOf(10L, true, true, ProgramPersonType.PARTICIPANT)
        rules(trainingProgram) shouldBe listOf(11L, false, true, ProgramPersonType.TRAINEE)
    }

    @Test
    fun `다른 박람회 카테고리나 프로그램 유형과 출석 대상이 다른 카테고리는 400이다`() {
        allowWrites()
        `when`(repository.findByIdAndExpoId(99, EXPO)).thenReturn(null)
        `when`(repository.findByIdAndExpoId(11, EXPO)).thenReturn(training)
        `when`(repository.findByIdAndExpoId(10, EXPO)).thenReturn(workshop)

        listOf(
            { policies.create(EXPO, ProgramType.STANDARD, "일반", START, END, null, null, categoryId = 99) },
            { policies.create(EXPO, ProgramType.STANDARD, "일반", START, END, null, null, categoryId = 11) },
            { policies.create(EXPO, ProgramType.TRAINING, "연수", START, END, Category.CHOICE, null, categoryId = 10) },
        ).forEach { create ->
            assertThrows(ExpectedException::class.java) { create() }.status shouldBe HttpStatus.BAD_REQUEST
        }
    }

    @Test
    fun `수정에서 카테고리를 생략하면 현재 카테고리와 규칙을 유지하고 주면 새 규칙으로 바꾼다`() {
        `when`(repository.findByIdAndExpoId(12, EXPO)).thenReturn(talk)
        val current =
            ProgramDefinition(EXPO, ProgramType.STANDARD, 1, "일반", START, END, groupId = GROUP, policy = null, revision = 3)
                .copy(categoryId = 10, entryTimeCheck = true, recordsLeave = true)

        policies.update(current, "일반", START, END, null, null, null) shouldBe null
        val renamed = requireNotNull(policies.update(current, "새 제목", START, END, null, null, null)).definition!!
        val moved = requireNotNull(policies.update(current, "일반", START, END, null, null, null, categoryId = 12)).definition!!

        rules(renamed) shouldBe listOf(10L, true, true, ProgramPersonType.PARTICIPANT)
        rules(moved) shouldBe listOf(12L, true, false, ProgramPersonType.PARTICIPANT)
        moved.revision shouldBe 4
    }

    @Test
    fun `규칙 필드가 없는 예전 진행 중 변경도 유형별 기본 규칙으로 읽는다`() {
        val stored =
            """{"expoId":"$EXPO","programType":"%s","id":1,"title":"t","startedAt":"$START","endedAt":"$END",""" +
                """"groupId":"$GROUP","policy":null,"revision":1}"""

        val standard = mapper.readValue(stored.format("STANDARD"), ProgramDefinition::class.java)
        val trainingProgram = mapper.readValue(stored.format("TRAINING"), ProgramDefinition::class.java)

        rules(standard) shouldBe listOf(null, true, true, ProgramPersonType.PARTICIPANT)
        rules(trainingProgram) shouldBe listOf(null, false, true, ProgramPersonType.TRAINEE)
    }

    @Test
    fun `박람회를 만들 때 기본 카테고리를 그 박람회 것으로 저장한다`() {
        @Suppress("UNCHECKED_CAST")
        val saved = ArgumentCaptor.forClass(List::class.java) as ArgumentCaptor<List<ProgramCategory>>

        categories.seedDefaults(EXPO)

        verify(repository).saveAll(saved.capture())
        saved.value.map { it.expoId to it.name } shouldBe ProgramCategory.defaults(EXPO).map { it.expoId to it.name }
    }

    @Test
    fun `카테고리 삭제는 박람회 변경 이벤트를 남기고 진행 중인 프로그램 변경이 있으면 409다`() {
        val service = DeleteProgramCategoryServiceImpl(expos, policies, repository, events)
        `when`(expos.findLockedById(EXPO)).thenReturn(expo())
        `when`(repository.findByIdAndExpoId(10, EXPO)).thenReturn(workshop)

        service.execute(EXPO, 10)

        verify(repository).delete(workshop)
        verify(events).changed(EXPO)

        `when`(changes.existsById(EXPO)).thenReturn(true)
        val pending = mock(ProgramCategoryRepository::class.java)
        val blocked = DeleteProgramCategoryServiceImpl(expos, policies, pending, events)
        assertThrows(ExpectedException::class.java) { blocked.execute(EXPO, 10) }.status shouldBe HttpStatus.CONFLICT
        verifyNoInteractions(pending)
    }

    @Test
    fun `다른 박람회 카테고리는 지우지 않고 404다`() {
        val service = DeleteProgramCategoryServiceImpl(expos, policies, repository, events)
        `when`(expos.findLockedById(EXPO)).thenReturn(expo())
        `when`(repository.findByIdAndExpoId(20, EXPO)).thenReturn(null)

        assertThrows(ExpectedException::class.java) { service.execute(EXPO, 20) }.status shouldBe HttpStatus.NOT_FOUND
        verifyNoInteractions(events)
    }

    private fun allowWrites() {
        `when`(expos.existsByIdAndDeletingAtIsNotNull(EXPO)).thenReturn(false)
        `when`(changes.existsById(EXPO)).thenReturn(false)
    }

    private fun rules(definition: ProgramDefinition) =
        listOf(definition.categoryId, definition.entryTimeCheck, definition.recordsLeave, definition.personType)

    private fun expo() = Expo(EXPO, "제목", "설명", "2030-01-01", "2030-01-02", "광주", null, "1", "1", 0, 0)

    private companion object {
        const val EXPO = "expo-1"
        const val START = "2030-01-01T10:00"
        const val END = "2030-01-01T11:00"
        val GROUP: UUID = UUID.fromString("00000000-0000-0000-0000-000000000001")
    }
}
