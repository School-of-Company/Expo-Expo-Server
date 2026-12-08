package team.startup.expo.domain.expo.service

import team.startup.expo.domain.expo.presentation.dto.response.ProgramCategoryResponse

interface GetProgramCategoryListService {
    fun execute(expoId: String): List<ProgramCategoryResponse>
}
