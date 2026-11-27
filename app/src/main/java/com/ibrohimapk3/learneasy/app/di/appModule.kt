package com.ibrohimapk3.learneasy.app.di

import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.data.repository.GrammarRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.LevelQuizRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.LevelRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.NameRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.OnBoardingRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.StoryRepositoryImpl
import com.ibrohimapk3.learneasy.data.repository.VocabularyRepositoryImpl
import com.ibrohimapk3.learneasy.domain.repository.GrammarRepository
import com.ibrohimapk3.learneasy.domain.repository.LevelQuizRepository
import com.ibrohimapk3.learneasy.domain.repository.LevelRepository
import com.ibrohimapk3.learneasy.domain.repository.NameRepository
import com.ibrohimapk3.learneasy.domain.repository.OnBoardingRepository
import com.ibrohimapk3.learneasy.domain.repository.StoryRepository
import com.ibrohimapk3.learneasy.domain.repository.VocabularyRepository
import com.ibrohimapk3.learneasy.domain.usecase.grammar.GetAllItemUseCase
import com.ibrohimapk3.learneasy.domain.usecase.grammar.GetItemByIdUseCase
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.CompleteUseCase
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.IsCompletedUseCase
import com.ibrohimapk3.learneasy.domain.usecase.quiz.LevelQuizUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.SaveLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.GetNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.SaveNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.story.GetStoryListUseCase
import com.ibrohimapk3.learneasy.domain.usecase.story.GetStoryUseCase
import com.ibrohimapk3.learneasy.domain.usecase.vocabulary.GetAllIVocabularyUseCase
import com.ibrohimapk3.learneasy.presentation.activity.MainActivityViewModel
import com.ibrohimapk3.learneasy.presentation.screen.game.viewmodel.WordTranslationViewModel
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarItemViewModel
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarViewModel
import com.ibrohimapk3.learneasy.presentation.screen.home.viewmodel.HomeScreenViewModel
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.ChooseLevelViewModel
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.GetNameViewModel
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.LevelQuizViewModel
import com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel.StoryItemViewModel
import com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel.StoryViewModel
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel.VocabularyViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.ibrohimapk3.learneasy.data.repository.LanguageRepositoryImpl
import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.GetLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.SaveLanguageUseCase
import com.ibrohimapk3.learneasy.presentation.screen.language.viewmodel.LanguageViewModel

val appModule = module {
    single { AppPreferences(androidContext()) }

    single<OnBoardingRepository> { OnBoardingRepositoryImpl(get()) }
    factory { CompleteUseCase(get()) }
    factory { IsCompletedUseCase(get()) }
    viewModel { MainActivityViewModel(get(), get()) }

    viewModel { HomeScreenViewModel(get(), get(), get()) }
    single<VocabularyRepository> { VocabularyRepositoryImpl(androidContext(), get()) }
    factory { GetAllIVocabularyUseCase(get()) }
    viewModel { VocabularyViewModel(get(), get()) }

    single<GrammarRepository> { GrammarRepositoryImpl(androidContext()) }
    factory { GetAllItemUseCase(get()) }
    viewModel { GrammarViewModel(get(), get()) }

    factory { GetItemByIdUseCase(get()) }
    viewModel { GrammarItemViewModel(get(), get()) }

    single<LevelQuizRepository> { LevelQuizRepositoryImpl(androidContext()) }
    factory { LevelQuizUseCase(get()) }
    viewModel { LevelQuizViewModel(get()) }

    single<LevelRepository> { LevelRepositoryImpl(get()) }
    factory { GetLevelUseCase(get()) }
    factory { SaveLevelUseCase(get()) }
    viewModel { ChooseLevelViewModel(get()) }

    single<NameRepository> { NameRepositoryImpl(get()) }
    factory { GetNameUseCase(get()) }
    factory { SaveNameUseCase(get()) }
    viewModel { GetNameViewModel(get()) }

    single<LanguageRepository> { LanguageRepositoryImpl(get()) }
    factory { GetLanguageUseCase(get()) }
    factory { SaveLanguageUseCase(get()) }
    viewModel { LanguageViewModel(get()) }

    viewModel { WordTranslationViewModel(get(), get()) }

    single<StoryRepository> { StoryRepositoryImpl(androidContext()) }
    factory { GetStoryListUseCase(get()) }
    factory { GetStoryUseCase(get()) }

    viewModel { StoryViewModel(get(), get()) }
    viewModel { StoryItemViewModel(get(), get()) }

}