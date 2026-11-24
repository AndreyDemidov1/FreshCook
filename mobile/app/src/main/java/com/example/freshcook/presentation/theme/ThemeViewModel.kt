package com.example.freshcook.presentation.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import com.example.freshcook.domain.model.UserSettings
import com.example.freshcook.domain.usecase.ObserveUserSettingsUseCase
import com.example.freshcook.domain.usecase.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel
    @Inject
    constructor(
        observeSettings: ObserveUserSettingsUseCase,
        private val setThemeMode: SetThemeModeUseCase,
    ) : ViewModel() {
        val settings: StateFlow<UserSettings> =
            observeSettings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

        private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val errors = _errors.asSharedFlow()

        fun setDarkTheme(enabled: Boolean) {
            viewModelScope.launch {
                val mode = if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT
                if (setThemeMode(mode) is DomainResult.Failure) {
                    _errors.emit("Не удалось сохранить выбранную тему")
                }
            }
        }
    }
