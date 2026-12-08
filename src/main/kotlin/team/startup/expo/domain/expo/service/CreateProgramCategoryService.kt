package team.startup.expo.domain.expo.service

import team.startup.expo.domain.expo.presentation.dto.request.CreateProgramCategoryRequest
import team.startup.expo.domain.expo.presentation.dto.response.ProgramCategoryResponse

interface CreateProgramCategoryService {
    fun execute(
        expoId: String,
        request: CreateProgramCategoryRequest,
    ): ProgramCategoryResponse
}
