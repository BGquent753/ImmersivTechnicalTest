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

import VideoPlayerPanel
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.platform.LocalSpatialConfiguration
import androidx.xr.compose.spatial.Subspace
import androidx.xr.compose.subspace.SpatialColumn
import androidx.xr.compose.subspace.SpatialCurvedRow
import androidx.xr.compose.subspace.SpatialPanel
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.height
import androidx.xr.compose.subspace.layout.movable
import androidx.xr.compose.subspace.layout.width
import com.example.android.xrfundamentals.ui.component.XRFundamentalsTopAppBar
import com.example.android.xrfundamentals.ui.layout.CompactLayout
import com.example.android.xrfundamentals.ui.layout.ExpandedLayout
import com.example.android.xrfundamentals.videos.VideosJson
import com.example.android.xrfundamentals.videos.VideosViewModel
import io.github.sceneview.Scene
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberRenderer
import io.github.sceneview.rememberScene
import io.github.sceneview.rememberView

@Composable
fun XRFundamentalsApp(
    context: Context,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
) {
    val videosViewModel: VideosViewModel = viewModel()

    var selectedVideo by remember { mutableStateOf<VideosJson?>(null) }
    var isExpanded by remember { mutableStateOf(false) }

    val spatialConfiguration = LocalSpatialConfiguration.current
    val spatialCapabilities = LocalSpatialCapabilities.current

    // Lorsque selectedVideo change -> bascule automatique en ExtendedLayout
    LaunchedEffect(selectedVideo) {
        selectedVideo?.let {
            if (!isExpanded) {
                if (spatialCapabilities.isSpatialUiEnabled) {
                    spatialConfiguration.requestHomeSpaceMode()
                } else {
                    spatialConfiguration.requestFullSpaceMode()
                }
                isExpanded = true
            }
        }
    }

    Scaffold { innerPadding ->
        val modifier = Modifier.padding(innerPadding).fillMaxSize()
        if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT) {
            CompactLayout(
                modifier = modifier,
                primaryContent = {
                    HomeScreen(videosViewModel.videoUiState) { video ->
                        selectedVideo = video
                    }
                }
            )
        } else {
            ExpandedLayout(
                modifier = modifier,
                primaryContent = {
                    HomeScreen(videosViewModel.videoUiState) { video ->
                        selectedVideo = video
                    }
                }
            )
        }
    }

    // --- Spatial Panels
    Subspace {
        SpatialCurvedRow(curveRadius = 825.dp) {
            // Panneau principal
            SpatialPanel(modifier = SubspaceModifier.width(1024.dp).height(800.dp)) {
                Scaffold(topBar = { XRFundamentalsTopAppBar() }) { innerPadding ->
                    Box(Modifier.padding(innerPadding)) {
                        HomeScreen(videosViewModel.videoUiState) { video ->
                            selectedVideo = video
                        }
                    }
                }
            }
            SpatialColumn(modifier = SubspaceModifier.width(1000.dp)) {
                // Panneau secondaire (vidéo)
                SpatialPanel(modifier = SubspaceModifier.height(420.dp).movable(true)) {
                    Surface {
                        selectedVideo?.let { video ->
                            VideoPlayerPanel(
                                video = video,
                                onBack = {
                                    selectedVideo = null
                                    if (spatialCapabilities.isSpatialUiEnabled) {
                                        spatialConfiguration.requestHomeSpaceMode()
                                    }
                                    isExpanded = false
                                }
                            )
                        }
                    }
                }
                SpatialPanel(
                    modifier = SubspaceModifier
                        .width(800.dp)
                        .height(200.dp)
                ) {
                    val engine = rememberEngine()
                    val modelLoader = rememberModelLoader(engine)

                    Scene(
                        modifier = Modifier
                            .width(100.dp)
                            .height(100.dp), // Ajuste la hauteur du modèle 3D sous la vidéo
                        engine = engine,
                        view = rememberView(engine),
                        renderer = rememberRenderer(engine),
                        scene = rememberScene(engine),
                        modelLoader = modelLoader,
                        isOpaque = false,
                        childNodes = rememberNodes {
                            add(
                                ModelNode(
                                    modelInstance = modelLoader.createModelInstance(
                                        assetFileLocation = "models/football_field.glb"
                                    ),
                                    scaleToUnits = 0.7f
                                )
                            )
                        }
                    ){
                    }
                }
            }
        }
    }
}



