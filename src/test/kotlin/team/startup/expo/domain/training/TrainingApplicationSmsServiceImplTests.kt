package team.startup.expo.domain.training

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.springframework.http.HttpStatus
import team.startup.expo.domain.expo.entity.Expo
import team.startup.expo.domain.expo.service.ExpoFeatureSupport
import team.startup.expo.domain.training.entity.Category
import team.startup.expo.domain.training.entity.TrainingProgram
import team.startup.expo.domain.training.service.TrainingDependenciesClient
import team.startup.expo.domain.training.service.TrainingOperation
import team.startup.expo.domain.training.service.TrainingOperationType
import team.startup.expo.domain.training.service.TrainingSmsOutboxSupport
import team.startup.expo.domain.training.service.impl.TrainingApplicationSmsServiceImpl
import team.startup.expo.global.exception.ExpectedException
import java.time.Instant

class TrainingApplicationSmsServiceImplTests {
    private val expo = Expo("expo-1", "제목", "설명", "2030-01-01", "2030-01-02", "광주", null, "127", "37", 3, 1, 10, 20)
    private val program = TrainingProgram(5, "연수", "2030-01-02T09:00", "2030-01-02T10:00", Category.CHOICE, expo)
    private val operation =
        TrainingOperation("event-1", "token", TrainingOperationType.REPLACE, "expo-1", 7, "PUT", "/path", "{}", 0, Instant.EPOCH)
    private val texts = mutableListOf<String?>()

    // prepare에 넘긴 문자 본문을 모은다. 나머지 outbox 기록 메서드는 아무것도 하지 않는다.
    private val outbox =
        mock(TrainingSmsOutboxSupport::class.java) { invocation ->
            if (invocation.method.name == "prepare") operation.also { texts += invocation.getArgument<String?>(2) } else null
        }
    private val dependencies = mock(TrainingDependenciesClient::class.java)
    private val features = mock(ExpoFeatureSupport::class.java)
    private val service = TrainingApplicationSmsServiceImpl(true, outbox, dependencies, features)

    private fun apply(autoNotification: Boolean) {
        `when`(features.enabled("expo-1", "AUTO_NOTIFICATION")).thenReturn(autoNotification)
        service.execute(expo, 7, listOf(program), TrainingOperationType.REPLACE, sendSms = true)
        verify(dependencies).executeOperation(operation)
    }

    @Test
    fun `자동 알림이 켜져 있으면 문자 본문을 outbox에 쓴다`() {
        apply(autoNotification = true)

        texts shouldBe listOf("[제목] 연수 신청이 완료되었습니다.\n* 2030-01-02T09:00 ~ 2030-01-02T10:00: 연수")
    }

    @Test
    fun `자동 알림이 꺼져 있으면 문자 본문 없이 신청만 진행한다`() {
        apply(autoNotification = false)

        texts shouldBe listOf(null)
    }

    @Test
    fun `env 문자 플래그가 꺼져 있으면 기능 값을 읽지 않는다`() {
        TrainingApplicationSmsServiceImpl(false, outbox, dependencies, features)
            .execute(expo, 7, listOf(program), TrainingOperationType.REPLACE, sendSms = true)

        verifyNoInteractions(features)
        texts shouldBe listOf(null)
    }

    @Test
    fun `문자를 보내지 않는 호출이면 기능 값을 읽지 않는다`() {
        service.execute(expo, 7, listOf(program), TrainingOperationType.REPLACE, sendSms = false)

        verifyNoInteractions(features)
        texts shouldBe listOf(null)
    }

    @Test
    fun `기능 값 읽기가 실패하면 503으로 응답한다`() {
        `when`(features.enabled("expo-1", "AUTO_NOTIFICATION")).thenThrow(IllegalStateException("db down"))

        val exception =
            assertThrows(ExpectedException::class.java) {
                service.execute(expo, 7, listOf(program), TrainingOperationType.REPLACE, sendSms = true)
            }

        exception.status shouldBe HttpStatus.SERVICE_UNAVAILABLE
        texts shouldBe emptyList<String?>()
    }
}
