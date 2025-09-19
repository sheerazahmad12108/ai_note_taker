package com.example.ainotetaker.utils

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class TabViewModel : ViewModel() {
    var selectedTabIndex by mutableStateOf(0)
    var selectedSubTabIndex by mutableStateOf(0)
}