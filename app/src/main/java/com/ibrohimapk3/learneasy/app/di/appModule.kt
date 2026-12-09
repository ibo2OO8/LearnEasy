package com.ibrohimapk3.learneasy.app.di

import androidx.room.Room
import com.ibrohimapk3.learneasy.data.database.AppDatabase
import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.data.preferences.FavoritesDataStore
import com.ibrohimapk3.learneasy.data.preferences.ReviewSettingsDataStore
import com.ibrohimapk3.learneasy.data.repository.GrammarRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.LanguageRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.LevelQuizRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.LevelRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.NameRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.OnBoardingRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.ProfilePhotoRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.ReviewRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.StoryRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.StreakRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.VocabularyRepositoryImpl
import com.ibrohimapk3.learneasy.domain.repository.FavoritesRepository
import com.ibrohimapk3.learneasy.domain.repository.GrammarRepository
import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository
import com.ibrohimapk3.learneasy.domain.repository.LevelQuizRepository
import com.ibrohimapk3.learneasy.domain.repository.LevelRepository
import com.ibrohimapk3.learneasy.domain.repository.NameRepository
import com.ibrohimapk3.learneasy.domain.repository.OnBoardingRepository
import com.ibrohimapk3.learneasy.domain.repository.ProfilePhotoRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.repository.StoryRepository
import com.ibrohimapk3.learneasy.domain.repository.StreakRepository
import com.ibrohimapk3.learneasy.domain.repository.VocabularyRepository
import com.ibrohimapk3.learneasy.domain.usecase.grammar.GetAllItemUseCase
import com.ibrohimapk3.learneasy.domain.usecase.grammar.GetItemByIdUseCase
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.CompleteUseCase
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.IsCompletedUseCase
import com.ibrohimapk3.learneasy.domain.usecase.quiz.LevelQuizUseCase
import com.ibrohimapk3.learneasy.domain.usecase.profile.GetProfilePhotoUseCase
import com.ibrohimapk3.learneasy.domain.usecase.profile.SaveProfilePhotoUseCase
import com.ibrohimapk3.learneasy.domain.usecase.review.AnswerReviewCardUseCase
import com.ibrohimapk3.learneasy.domain.usecase.review.GetReviewQueueUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.GetLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.ObserveLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.SaveLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.SaveLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.GetNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.SaveNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.story.GetStoryListUseCase
import com.ibrohimapk3.learneasy.domain.usecase.story.GetStoryUseCase
import com.ibrohimapk3.learneasy.domain.usecase.streak.GetStreakUseCase
import com.ibrohimapk3.learneasy.domain.usecase.streak.UpdateStreakUseCase
import com.ibrohimapk3.learneasy.domain.usecase.vocabulary.GetAllIVocabularyUseCase
import com.ibrohimapk3.learneasy.presentation.activity.MainActivityViewModel
import com.ibrohimapk3.learneasy.presentation.screen.game.viewmodel.WordTranslationViewModel
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarItemViewModel
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarQuizViewModel
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarViewModel
import com.ibrohimapk3.learneasy.presentation.screen.home.viewmodel.HomeScreenViewModel
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.ChooseLevelViewModel
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.GetNameViewModel
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.LevelQuizViewModel
import com.ibrohimapk3.learneasy.presentation.screen.profile.viewmodel.ProfileViewModel
import com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel.ReviewViewModel
import com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel.StoryItemViewModel
import com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel.StoryViewModel
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel.VocabularyViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AppPreferences(androidContext()) }
    single<FavoritesRepository> { FavoritesDataStore(androidContext()) }

    single<OnBoardingRepository> { OnBoardingRepositoryImpl(get()) }
    factory { CompleteUseCase(get()) }
    factory { IsCompletedUseCase(get()) }
    viewModel { MainActivityViewModel(get(), get(), get()) }

    viewModel { HomeScreenViewModel(get(), get(), get(), get(), get(), get()) }
    single<VocabularyRepository> { VocabularyRepositoryImpl(androidContext(), get()) }
    factory { GetAllIVocabularyUseCase(get()) }
    viewModel { VocabularyViewModel(get(), get(), get(), get()) }

    single<GrammarRepository> { GrammarRepositoryImpl(androidContext()) }
    factory { GetAllItemUseCase(get()) }
    viewModel { GrammarViewModel(get(), get()) }

    factory { GetItemByIdUseCase(get()) }
    viewModel { GrammarItemViewModel(get(), get()) }
    viewModel { GrammarQuizViewModel(get(), get()) }

    single<LevelQuizRepository> { LevelQuizRepositoryImpl(androidContext()) }
    factory { LevelQuizUseCase(get()) }
    viewModel { LevelQuizViewModel(get(), get()) }

    single<LevelRepository> { LevelRepositoryImpl(get()) }
    factory { GetLevelUseCase(get()) }
    factory { SaveLevelUseCase(get()) }
    viewModel { ChooseLevelViewModel(get()) }

    single<NameRepository> { NameRepositoryImpl(get()) }
    factory { GetNameUseCase(get()) }
    factory { SaveNameUseCase(get()) }
    viewModel { GetNameViewModel(get()) }

    single<ProfilePhotoRepository> { ProfilePhotoRepositoryImpl(get()) }
    factory { GetProfilePhotoUseCase(get()) }
    factory { SaveProfilePhotoUseCase(get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get(), get(), get()) }

    single<LanguageRepository> { LanguageRepositoryImpl(get()) }
    factory { GetLanguageUseCase(get()) }
    factory { ObserveLanguageUseCase(get()) }
    factory { SaveLanguageUseCase(get()) }

    single<StreakRepository> { StreakRepositoryImpl(get()) }
    factory { GetStreakUseCase(get()) }
    factory { UpdateStreakUseCase(get()) }

    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "learneasy.db").build()
    }
    single { get<AppDatabase>().reviewCardDao() }
    single<ReviewRepository> { ReviewRepositoryImpl(get()) }
    single<ReviewSettingsRepository> { ReviewSettingsDataStore(androidContext()) }
    factory { GetReviewQueueUseCase(get(), get()) }
    factory { AnswerReviewCardUseCase(get()) }

    viewModel { WordTranslationViewModel(get(), get(), get()) }
    viewModel { ReviewViewModel(get(), get(), get(), get(), get()) }

    single<StoryRepository> { StoryRepositoryImpl(androidContext()) }
    factory { GetStoryListUseCase(get()) }
    factory { GetStoryUseCase(get()) }

    viewModel { StoryViewModel(get(), get()) }
    viewModel { StoryItemViewModel(get(), get()) }

}
