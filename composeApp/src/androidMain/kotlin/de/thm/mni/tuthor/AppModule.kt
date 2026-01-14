package de.thm.mni.tuthor

import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.api.UniversityRepository
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.api.UserRepository
import de.thm.mni.tuthor.testData.FakeUniApi
import de.thm.mni.tuthor.testData.FakeUserApi
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.LoginViewModel
import de.thm.mni.tuthor.viewModels.RegisterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // APIs
    single<UserApi> { FakeUserApi() }
    single<UniversityApi> { FakeUniApi() }

    // Repositories
    single { UserRepository(get()) }
    single { UniversityRepository(get()) }

    // ViewModels
    single { AuthViewModel() }
    single { FilterViewModel() }
    single { SearchViewModel(get()) }

    viewModel { LoginViewModel() }
    viewModel { RegisterViewModel(get()) }
}
