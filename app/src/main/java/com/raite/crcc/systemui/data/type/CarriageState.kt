/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.data.type

import androidx.annotation.StringRes
import com.raite.crcc.systemui.R

/**
 * 车厢
 */
sealed class CarriageState(@StringRes val nameRes: Int) {
    data object Unknown : CarriageState(R.string.str_systemui_type_unknown)
    data object CentralizedControl : CarriageState(R.string.carriage_control_def)
    data object MC1 : CarriageState(R.string.carriage_mc1_def)
    data object T : CarriageState( R.string.carriage_t_def)
    data object MC2 : CarriageState(R.string.carriage_mc2_def)

}
