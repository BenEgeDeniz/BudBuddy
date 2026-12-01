package com.benegedeniz.budsdynamiceq.service

import com.benegedeniz.budsdynamiceq.bluetooth.BudsModel
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode

internal fun nextCycleAllMode(currentMode: NoiseControlMode?, model: BudsModel): NoiseControlMode {
    if (currentMode == NoiseControlMode.TRANSPARENT && !model.supportsTransparencyNC) {
        return NoiseControlMode.OFF
    }

    val cycle = buildList {
        add(NoiseControlMode.NOISE_CANCELLATION)
        if (model.supportsTransparencyNC) add(NoiseControlMode.TRANSPARENT)
        if (model != BudsModel.UNKNOWN && model.supportsAdaptiveNC) add(NoiseControlMode.ADAPTIVE)
        add(NoiseControlMode.OFF)
    }
    return cycle.getOrElse(cycle.indexOf(currentMode) + 1) { cycle.first() }
}
