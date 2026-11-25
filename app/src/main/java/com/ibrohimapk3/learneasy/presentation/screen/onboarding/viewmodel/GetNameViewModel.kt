package com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import com.ibrohimapk3.learneasy.domain.usecase.saveName.SaveNameUseCase

class GetNameViewModel(
    private val saveNameUseCase: SaveNameUseCase,
) : ViewModel() {

    fun saveName(name: String) {
        saveNameUseCase.saveName(name)
    }
}
