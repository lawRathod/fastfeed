package com.lawrathod.fastfeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.lawrathod.fastfeed.ui.FastFeedApp
import com.lawrathod.fastfeed.ui.theme.FastFeedTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FastFeedTheme {
                FastFeedApp()
            }
        }
    }
}
