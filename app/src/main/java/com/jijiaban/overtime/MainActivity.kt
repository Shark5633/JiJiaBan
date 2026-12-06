package com.jijiaban.overtime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jijiaban.overtime.data.AppDatabase
import com.jijiaban.overtime.data.RecordRepository
import com.jijiaban.overtime.ui.JiaBanApp
import com.jijiaban.overtime.ui.theme.JiaBanTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)

        val repository = RecordRepository(AppDatabase.get(this).recordDao())

        setContent {
            JiaBanTheme {
                JiaBanApp(repository = repository)
            }
        }
    }
}
