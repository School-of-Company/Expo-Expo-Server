package team.startup.expo.domain.expo.service.impl

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import team.startup.expo.domain.expo.repository.ExpoRepository
import team.startup.expo.domain.expo.repository.ProgramCategoryRepository
import team.startup.expo.domain.expo.service.DeleteProgramCategoryService
import team.startup.expo.domain.expo.service.ExpoEventSupport
import team.startup.expo.domain.expo.service.ProgramPolicySupport
import team.startup.expo.global.exception.ExpectedException

// 프로그램은 규칙 값을 복사해 가지므로 카테고리를 지워도 출석 의미는 그대로다. DB가 프로그램의 category_id만 NULL로 바꾼다(V46).
@Service
class DeleteProgramCategoryServiceImpl(
    private val expos: ExpoRepository,
    private val policies: ProgramPolicySupport,
    private val categories: ProgramCategoryRepository,
    private val events: ExpoEventSupport,
) : DeleteProgramCategoryService {
    @Transactional
    override fun execute(
        expoId: String,
        categoryId: Long,
    ) {
        expos.findLockedById(expoId) ?: throw ExpectedException(HttpStatus.NOT_FOUND, "박람회를 찾지 못 했습니다.")
        // 진행 중인 프로그램 변경이 이 카테고리를 가리킬 수 있으므로 변경이 끝난 뒤에만 지운다.
        policies.ensureAvailable(expoId)
        val category =
            categories.findByIdAndExpoId(categoryId, expoId)
                ?: throw ExpectedException(HttpStatus.NOT_FOUND, "프로그램 카테고리를 찾지 못 했습니다.")
        categories.delete(category)
        events.changed(expoId)
    }
}
