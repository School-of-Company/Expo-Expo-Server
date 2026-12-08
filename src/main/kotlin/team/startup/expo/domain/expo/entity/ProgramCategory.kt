package team.startup.expo.domain.expo.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

// 출석 식별자 종류. 일반 프로그램은 참가자(participant), 연수는 연수자(trainee)로 출석한다.
enum class ProgramPersonType { PARTICIPANT, TRAINEE }

// 박람회별 프로그램 카테고리. 출석 규칙은 프로그램을 만들거나 고칠 때 복사해 쓰는 프리셋일 뿐이다.
@Entity
@Table(name = "tb_program_category")
class ProgramCategory(
    @field:Column(nullable = false, length = 36)
    val expoId: String,
    @field:Column(nullable = false, length = 50)
    val name: String,
    @field:Column(nullable = false)
    val sortOrder: Int,
    @field:Column(nullable = false)
    val entryTimeCheck: Boolean,
    @field:Column(nullable = false)
    val recordsLeave: Boolean,
    @field:Enumerated(EnumType.STRING)
    @field:Column(nullable = false, length = 16)
    val personType: ProgramPersonType,
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
) {
    companion object {
        // 새 박람회에 만드는 기본 카테고리. V46__program_categories.sql의 백필 목록과 같아야 한다.
        fun defaults(expoId: String): List<ProgramCategory> =
            listOf(
                ProgramCategory(expoId, "강연·세미나", 1, true, false, ProgramPersonType.PARTICIPANT),
                ProgramCategory(expoId, "체험", 2, true, false, ProgramPersonType.PARTICIPANT),
                ProgramCategory(expoId, "워크숍", 3, true, true, ProgramPersonType.PARTICIPANT),
                ProgramCategory(expoId, "연수", 4, false, true, ProgramPersonType.TRAINEE),
                ProgramCategory(expoId, "상담·멘토링", 5, false, false, ProgramPersonType.PARTICIPANT),
                ProgramCategory(expoId, "공연·행사", 6, false, false, ProgramPersonType.PARTICIPANT),
            )
    }
}
