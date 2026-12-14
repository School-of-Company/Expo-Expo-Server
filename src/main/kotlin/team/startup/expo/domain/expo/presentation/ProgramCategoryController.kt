package team.startup.expo.domain.expo.presentation

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import team.startup.expo.domain.expo.presentation.dto.request.CreateProgramCategoryRequest
import team.startup.expo.domain.expo.presentation.dto.response.ProgramCategoryResponse
import team.startup.expo.domain.expo.service.CreateProgramCategoryService
import team.startup.expo.domain.expo.service.DeleteProgramCategoryService
import team.startup.expo.domain.expo.service.GetProgramCategoryListService
import team.startup.expo.global.swagger.ApiConflictError
import team.startup.expo.global.swagger.ApiInputError
import team.startup.expo.global.swagger.ApiNotFoundError

@RestController
@RequestMapping("/expo/{expo_id}/program-categories")
class ProgramCategoryController(
    private val getProgramCategoryListService: GetProgramCategoryListService,
    private val createProgramCategoryService: CreateProgramCategoryService,
    private val deleteProgramCategoryService: DeleteProgramCategoryService,
) {
    @GetMapping
    @Operation(summary = "프로그램 카테고리 목록 조회", description = "정렬 순서대로 반환합니다. 박람회를 만들면 기본 카테고리 6개가 함께 생깁니다.")
    @ApiResponse(responseCode = "200", description = "처리 성공")
    @ApiNotFoundError
    fun getProgramCategories(
        @PathVariable("expo_id") expoId: String,
    ): ResponseEntity<List<ProgramCategoryResponse>> = ResponseEntity.ok(getProgramCategoryListService.execute(expoId))

    @PostMapping
    @Operation(summary = "프로그램 카테고리 추가", description = "출석 규칙 프리셋과 함께 맨 뒤에 추가합니다. 같은 박람회에 같은 이름이 있으면 409입니다.")
    @ApiResponse(responseCode = "201", description = "처리 성공")
    @ApiInputError
    @ApiNotFoundError
    @ApiConflictError
    fun createProgramCategory(
        @PathVariable("expo_id") expoId: String,
        @Valid @RequestBody request: CreateProgramCategoryRequest,
    ): ResponseEntity<ProgramCategoryResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(createProgramCategoryService.execute(expoId, request))

    @DeleteMapping("/{category_id}")
    @Operation(
        summary = "프로그램 카테고리 삭제",
        description = "이 카테고리를 쓰던 프로그램은 categoryId만 null이 되고 출석 규칙은 그대로입니다. 진행 중인 프로그램 변경이 있으면 409입니다.",
    )
    @ApiResponse(responseCode = "204", description = "처리 완료 (본문 없음)")
    @ApiNotFoundError
    @ApiConflictError
    fun deleteProgramCategory(
        @PathVariable("expo_id") expoId: String,
        @PathVariable("category_id") categoryId: Long,
    ): ResponseEntity<Void> {
        deleteProgramCategoryService.execute(expoId, categoryId)
        return ResponseEntity.noContent().build()
    }
}
