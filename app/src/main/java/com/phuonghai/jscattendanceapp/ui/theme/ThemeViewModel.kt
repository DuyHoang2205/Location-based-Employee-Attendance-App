package com.phuonghai.jscattendanceapp.ui.theme

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltViewModel
class ThemeViewModel @Inject constructor(
    @ApplicationContext
    @SuppressLint("StaticFieldLeak")
    private val context: Context
) : ViewModel() {

    // Observable dark mode state
    val isDarkMode: StateFlow<Boolean> = ThemePreferences.isDarkMode(context)
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    // Toggle dark mode
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            ThemePreferences.setDarkMode(context, enabled)
        }
    }
}