package de.thm.mni.tuthor

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.repositories.SkillRepo
import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.testData.FakeFieldOfStudyApi
import de.thm.mni.tuthor.testData.FakeModuleApi
import de.thm.mni.tuthor.testData.FakeSkillApi
import de.thm.mni.tuthor.testData.FakeUniApi
import de.thm.mni.tuthor.testData.FakeUserApi
import de.thm.mni.tuthor.util.UserMapper
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.LoginViewModel
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import de.thm.mni.tuthor.viewModels.PublicProfileViewModel
import de.thm.mni.tuthor.viewModels.RegisterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // APIs /*TODO: use real api*/
    single<UserApi> { FakeUserApi() }
    single<UniversityApi> { FakeUniApi() }
    single<FieldOfStudyApi> { FakeFieldOfStudyApi() }
    single<ModuleApi> { FakeModuleApi() }
    single<SkillApi> { FakeSkillApi() }

    // Repositories
    single { UserRepositoryImpl(get(), get()) }
    single { UniversityRepository(get()) }
    single { FieldOfStudyRepo(get()) }
    single { ModuleRepo(get()) }
    single { SkillRepo(get()) }

    // Mapper
    single {
        UserMapper(
            universityRepo = get(),
            fieldRepo = get(),
            moduleRepo = get(),
            skillRepo = get()
        )
    }

    // ViewModels
    single { AuthViewModel() }
    single { FilterViewModel() }
    single { SearchViewModel(get()) }
    single { SelectionViewModel(get(), get(), get(), get()) }

    viewModel { PublicProfileViewModel(get()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
    viewModel { LoginViewModel() }
    viewModel { RegisterViewModel(get(), get()) }
}
