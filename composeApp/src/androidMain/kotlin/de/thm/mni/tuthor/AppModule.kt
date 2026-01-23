package de.thm.mni.tuthor

import androidx.lifecycle.SavedStateHandle
import de.thm.mni.tuthor.api.AuthApi
import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.api.KtorLoginApi
import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.LoginRepo
import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.repositories.SkillRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.testData.FakeFieldOfStudyApi
import de.thm.mni.tuthor.testData.FakeModuleApi
import de.thm.mni.tuthor.testData.FakeSessionApi
import de.thm.mni.tuthor.testData.FakeSkillApi
import de.thm.mni.tuthor.testData.FakeUniApi
import de.thm.mni.tuthor.testData.FakeUserApi
import de.thm.mni.tuthor.util.UserMapper
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.BookingViewModel
import de.thm.mni.tuthor.viewModels.CalendarViewModel
import de.thm.mni.tuthor.viewModels.ChatViewModel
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
    single<SessionApi> { FakeSessionApi() }

    single<AuthApi> { KtorLoginApi() }

    // Repositories
    single { UserRepositoryImpl(get(), get()) }
    single { UniversityRepository(get()) }
    single { FieldOfStudyRepo(get()) }
    single { ModuleRepo(get()) }
    single { SkillRepo(get()) }
    single { SessionRepository(get()) }
    single { LoginRepo(get()) }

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
    single { AuthViewModel(get()) }
    single { FilterViewModel() }
    single { SearchViewModel(get()) }
    single { SelectionViewModel(get(), get(), get(), get()) }
    single { ProfileViewModel(get(), get(), get(), get()) }
    single { CalendarViewModel(
        get(),
        sessionRepository = get()
    ) }

    viewModel { (handle: SavedStateHandle) ->
        ChatViewModel(
            savedStateHandle = handle,
            userRepository = get()
        ) }
    viewModel { (handle: SavedStateHandle) ->
        BookingViewModel(
            userRepository = get(),
            sessionRepository = get(),
            savedStateHandle = handle
        ) }
    viewModel { (handle: SavedStateHandle) ->
        PublicProfileViewModel(
            userRepository = get(),
            savedStateHandle = handle
        ) }
    viewModel { LoginViewModel() }
    viewModel { RegisterViewModel(get(), get()) }
}
