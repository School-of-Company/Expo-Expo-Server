package team.startup.expo.domain.expo.service

interface DeleteProgramCategoryService {
    fun execute(
        expoId: String,
        categoryId: Long,
    )
}
