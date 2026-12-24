package com.diagnostico.hardware

import android.os.Build
import com.diagnostico.domain.DeviceInfo
import com.diagnostico.domain.DeviceInfoProvider

class AndroidDeviceInfoProvider : DeviceInfoProvider {
    override fun read() = DeviceInfo(
        manufacturer = Build.MANUFACTURER,
        brand = Build.BRAND,
        model = Build.MODEL,
        androidVersion = Build.VERSION.RELEASE,
        apiLevel = Build.VERSION.SDK_INT,
        buildNumber = Build.DISPLAY,
        abis = Build.SUPPORTED_ABIS.toList(),
        cpuCores = Runtime.getRuntime().availableProcessors(),
    )
}
