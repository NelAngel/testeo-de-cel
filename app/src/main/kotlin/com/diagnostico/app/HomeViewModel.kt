package com.diagnostico.app

import androidx.lifecycle.ViewModel
import com.diagnostico.domain.DeviceInfoProvider
import com.diagnostico.hardware.AndroidDeviceInfoProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel(
    provider: DeviceInfoProvider,
) : ViewModel() {
    private val _state = MutableStateFlow(provider.read())
    val state = _state.asStateFlow()

    // El constructor sin argumentos permite que viewModel() lo cree.
    constructor() : this(AndroidDeviceInfoProvider())
}
