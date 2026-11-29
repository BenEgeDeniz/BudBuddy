package com.benegedeniz.budsdynamiceq.service

import com.benegedeniz.budsdynamiceq.bluetooth.BudsModel
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode.ADAPTIVE
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode.DEFAULT
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode.IGNORE
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode.NOISE_CANCELLATION
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode.OFF
import com.benegedeniz.budsdynamiceq.data.model.NoiseControlMode.TRANSPARENT
import org.junit.Assert.assertEquals
import org.junit.Test

class NoiseControlCycleTest {

    @Test
    fun cycleAll_includesAdaptiveOnSupportedProModels() {
        assertCycle(BudsModel.BUDS_3_PRO, NOISE_CANCELLATION, TRANSPARENT, ADAPTIVE, OFF)
        assertCycle(BudsModel.BUDS_4_PRO, NOISE_CANCELLATION, TRANSPARENT, ADAPTIVE, OFF)
    }

    @Test
    fun cycleAll_skipsAdaptiveOnTransparencyOnlyModel() {
        assertCycle(BudsModel.BUDS_2_PRO, NOISE_CANCELLATION, TRANSPARENT, OFF)
    }

    @Test
    fun cycleAll_skipsTransparencyAndAdaptiveWhenNeitherIsSupported() {
        assertCycle(BudsModel.BUDS_4, NOISE_CANCELLATION, OFF)
    }

    @Test
    fun cycleAll_keepsTransparencyButSkipsAdaptiveOnUnknownModel() {
        assertCycle(BudsModel.UNKNOWN, NOISE_CANCELLATION, TRANSPARENT, OFF)
    }

    @Test
    fun cycleAll_fromStaleTransparencyGoesToOff() {
        assertEquals(OFF, nextCycleAllMode(TRANSPARENT, BudsModel.BUDS_4))
    }

    @Test
    fun cycleAll_fromStaleAdaptiveGoesToAnc() {
        assertEquals(NOISE_CANCELLATION, nextCycleAllMode(ADAPTIVE, BudsModel.BUDS_2_PRO))
        assertEquals(NOISE_CANCELLATION, nextCycleAllMode(ADAPTIVE, BudsModel.UNKNOWN))
    }

    @Test
    fun cycleAll_withoutConcreteCurrentModeStartsAtAnc() {
        for (currentMode in listOf(null, DEFAULT, IGNORE)) {
            assertEquals(NOISE_CANCELLATION, nextCycleAllMode(currentMode, BudsModel.BUDS_3_PRO))
        }
    }

    private fun assertCycle(model: BudsModel, vararg expectedModes: NoiseControlMode) {
        var currentMode = OFF
        for (expectedMode in expectedModes) {
            val nextMode = nextCycleAllMode(currentMode, model)
            assertEquals("Mode after $currentMode on $model", expectedMode, nextMode)
            currentMode = nextMode
        }
    }
}
