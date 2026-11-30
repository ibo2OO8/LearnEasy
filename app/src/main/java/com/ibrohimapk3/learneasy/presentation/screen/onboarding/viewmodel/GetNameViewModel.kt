package com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.usecase.saveName.SaveNameUseCase
import kotlinx.coroutines.launch

class GetNameViewModel(
    private val saveNameUseCase: SaveNameUseCase,
) : ViewModel() {

    fun saveName(name: String) {
        viewModelScope.launch { saveNameUseCase.saveName(name) }
    }
}
