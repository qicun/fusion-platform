package com.raite.crcc.systemui.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.ui.main.MainFragment
import com.raite.crcc.systemui.util.commitWithDefault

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