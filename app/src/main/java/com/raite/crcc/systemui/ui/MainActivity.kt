/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.raite.crcc.common.util.commitWithDefault
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.ui.main.MainFragment

class MainActivity : AppCompatActivity(R.layout.activity_main) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            supportFragmentManager.commitWithDefault {
                add(R.id.main_fragment_container, MainFragment.newInstance(), null)
            }
        }
    }

}