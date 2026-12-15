package team.startup.expo.domain.expo.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "tb_expo")
class Expo(
    @field:Id
    @field:Column(nullable = false, unique = true, length = 36)
    val id: String,

    @field:Column(nullable = false, columnDefinition = "TEXT")
    val title: String,

    @field:Column(nullable = false, columnDefinition = "TEXT")
    val description: String,

    @field:Column(name = "started_day", nullable = false, length = 20)
    val startedDay: String,

    @field:Column(name = "finished_day", nullable = false, length = 20)
    val finishedDay: String,

    @field:Column(nullable = false, columnDefinition = "TEXT")
    val location: String,

    @field:Column(name = "cover_image", columnDefinition = "TEXT")
    val coverImage: String?,

    @field:Column(nullable = false, length = 15)
    val x: String,

    @field:Column(nullable = false, length = 15)
    val y: String,

    applicationPerson: Long,
    yesterdayApplicationPerson: Long,

    @field:Column(name = "preregister_teacher_capacity")
    val preregisterTeacherCapacity: Int? = null,

    @field:Column(name = "preregister_non_teacher_capacity")
    val preregisterNonTeacherCapacity: Int? = null,
) {
    @field:Column(name = "participant_phone_verification_required", nullable = false)
    var participantPhoneVerificationRequired: Boolean = true
        protected set

    @field:Column(name = "participant_phone_verification_revision", nullable = false)
    var participantPhoneVerificationRevision: Long = 0
        protected set

    fun updateParticipantPhoneVerification(required: Boolean) {
        if (participantPhoneVerificationRequired != required) {
            participantPhoneVerificationRequired = required
            participantPhoneVerificationRevision++
        }
    }

    // 기능 설정(tb_expo.features) 저장마다 하나씩 늘린다. 전화 인증은 위 revision을 따로 쓴다.
    @field:Column(name = "feature_revision", nullable = false)
    var featureRevision: Long = 0
        protected set

    fun increaseFeatureRevision() {
        featureRevision++
    }

    @field:Column(name = "application_person", nullable = false)
    var applicationPerson: Long = applicationPerson
        protected set

    @field:Column(name = "yesterday_application_person", nullable = false)
    var yesterdayApplicationPerson: Long = yesterdayApplicationPerson
        protected set

    @field:Column(name = "deleting_at")
    var deletingAt: Instant? = null
        protected set

    fun markDeleting() {
        if (deletingAt == null) deletingAt = Instant.now()
    }

    fun plusApplicationPerson() {
        applicationPerson++
    }
}
