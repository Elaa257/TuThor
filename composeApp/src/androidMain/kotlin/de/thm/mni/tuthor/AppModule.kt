package de.thm.mni.tuthor

import androidx.lifecycle.SavedStateHandle
import de.thm.mni.tuthor.api.AuthApi
import de.thm.mni.tuthor.api.ChatApi
import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.api.ImageUploadApi
import de.thm.mni.tuthor.api.KtorChatApi
import de.thm.mni.tuthor.api.KtorFieldOfStudyApi
import de.thm.mni.tuthor.api.KtorAuthApi
import de.thm.mni.tuthor.api.KtorImageUploadApi
import de.thm.mni.tuthor.api.KtorModuleApi
import de.thm.mni.tuthor.api.KtorSessionApi
import de.thm.mni.tuthor.api.KtorSkillApi
import de.thm.mni.tuthor.api.KtorUniversityApi
import de.thm.mni.tuthor.api.KtorUserApi
import de.thm.mni.tuthor.api.ModuleApi
import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.auth.AuthStorage
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.AuthRepo
import de.thm.mni.tuthor.repositories.ImageUploadRepo
import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.repositories.SkillRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.BookingViewModel
import de.thm.mni.tuthor.viewModels.CalendarViewModel
import de.thm.mni.tuthor.viewModels.ChatViewModel
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.HomeViewModel
import de.thm.mni.tuthor.viewModels.LoginViewModel
import de.thm.mni.tuthor.viewModels.MessagesOverviewViewModel
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import de.thm.mni.tuthor.viewModels.PublicProfileViewModel
import de.thm.mni.tuthor.viewModels.RegisterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single {
        AuthStorage(androidContext())
    }

    // APIs /*TODO: use real api*/
    //single<UserApi> { FakeUserApi() }
    //single<UniversityApi> { FakeUniApi() }
    //single<FieldOfStudyApi> { FakeFieldOfStudyApi() }
    //single<ModuleApi> { FakeModuleApi() }
    //single<SkillApi> { FakeSkillApi() }
    //single<SessionApi> { FakeSessionApi() }

    single<AuthApi> { KtorAuthApi() }
    single<UserApi> { KtorUserApi() }
    single<UniversityApi> { KtorUniversityApi() }
    single<FieldOfStudyApi> { KtorFieldOfStudyApi() }
    single<ModuleApi> { KtorModuleApi() }
    single<SkillApi> { KtorSkillApi() }
    single<ChatApi> { KtorChatApi() }
    single<ImageUploadApi> { KtorImageUploadApi(androidContext()) }
    single<SessionApi> { KtorSessionApi() }

    // Repositories
    single { UserRepositoryImpl(get()) }
    single { UniversityRepository(get()) }
    single { FieldOfStudyRepo(get()) }
    single { ModuleRepo(get()) }
    single { SkillRepo(get()) }
    single { SessionRepository(get()) }
    single { AuthRepo(get(), get()) }
    single { ChatRepo(get()) }
    single { ImageUploadRepo(get()) }

    // ViewModels
    single { AuthViewModel(get(), get(), get()) }
    single { FilterViewModel() }
    single { SearchViewModel(get(), get()) }
    single { SelectionViewModel(get(), get(), get(), get()) }
    single { ProfileViewModel(get(), get(), get(), get(), get()) }
    single { CalendarViewModel(
        get(),
        sessionRepository = get()
    ) }

    viewModel { (handle: SavedStateHandle) ->
        ChatViewModel(
            savedStateHandle = handle,
            chatRepository = get(),
            userRepository = get()
        ) }
    viewModel { (handle: SavedStateHandle) ->
        BookingViewModel(
            userRepository = get(),
            sessionRepository = get(),
            savedStateHandle = handle,
            chatRepository = get()
        ) }
    viewModel { (handle: SavedStateHandle) ->
        PublicProfileViewModel(
            userRepository = get(),
            savedStateHandle = handle,
            chatRepository = get()
        ) }
    viewModel { MessagesOverviewViewModel(get()) }
    viewModel { LoginViewModel() }
    viewModel { RegisterViewModel(get(), get()) }
    viewModel { HomeViewModel(get()) }
}
