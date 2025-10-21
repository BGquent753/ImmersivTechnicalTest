/*
 * Copyright 2024 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.xrfundamentals

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.xr.runtime.Session
import com.example.android.xrfundamentals.ui.theme.XRFundamentalsTheme
import com.example.android.xrfundamentals.mobile.MobileLayout

val isXRDevice: Boolean
    get() {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()
        val product = Build.PRODUCT.lowercase()

        return listOf(manufacturer, model, product).any {
            it.contains("xr") || it.contains("quest") || it.contains("vision") || it.contains("vr")
        }
    }

class MainActivity : ComponentActivity() {
    private var xrSession: Session? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            if(isXRDevice){
                XRFundamentalsTheme {
                    XRFundamentalsApp(this)
                }
            }
            else{
                MobileLayout()
            }
        }

    }
}
