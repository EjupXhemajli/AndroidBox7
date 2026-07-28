package com.exiptv.core.device

import com.exiptv.core.model.DeviceCapabilityManager
import com.exiptv.core.model.InputModeController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceModule {

    @Binds
    @Singleton
    abstract fun bindDeviceCapabilityManager(
        impl: AndroidDeviceCapabilityManager,
    ): DeviceCapabilityManager

    @Binds
    @Singleton
    abstract fun bindInputModeController(
        impl: DefaultInputModeController,
    ): InputModeController
}
