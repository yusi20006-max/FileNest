package com.example.filemanager.ui.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class ViewMode { LIST, GRID }

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val viewMode: ViewMode = ViewMode.LIST
)

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("file_manager_settings", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        SettingsUiState(
            themeMode = runCatching { ThemeMode.valueOf(prefs.getString("theme", ThemeMode.SYSTEM.name)!!) }
                .getOrDefault(ThemeMode.SYSTEM),
            viewMode = runCatching { ViewMode.valueOf(prefs.getString("view", ViewMode.LIST.name)!!) }
                .getOrDefault(ViewMode.LIST)
        )
    )
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun setTheme(mode: ThemeMode) {
        prefs.edit().putString("theme", mode.name).apply()
        _state.update { it.copy(themeMode = mode) }
    }

    fun setView(mode: ViewMode) {
        prefs.edit().putString("view", mode.name).apply()
        _state.update { it.copy(viewMode = mode) }
    }

    fun toggleView() = setView(if (state.value.viewMode == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST)
}
