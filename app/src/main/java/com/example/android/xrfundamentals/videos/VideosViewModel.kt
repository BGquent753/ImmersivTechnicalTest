/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.android.xrfundamentals.videos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.xrfundamentals.VideosApi
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * UI state for the Home screen
 */
sealed interface VideosUiState {
    data class Success(val videos: List<VideosJson>) : VideosUiState
    object Error : VideosUiState
    object Loading : VideosUiState
}

class VideosViewModel : ViewModel() {
    /** The mutable State that stores the status of the most recent request */
    var videoUiState: VideosUiState by mutableStateOf(VideosUiState.Loading)
        private set

    /**
     * Call getMarsPhotos() on init so we can display status immediately.
     */
    init {
        getTestVideos()
    }

    /**
     * Gets Mars photos information from the Mars API Retrofit service and updates the
     * [MarsPhoto] [List] [MutableList].
     */
    fun getTestVideos() {
        viewModelScope.launch {
            videoUiState = VideosUiState.Loading
            videoUiState = try {
                val listResult = VideosApi.retrofitService.getVideos()
                VideosUiState.Success(
                    listResult
                )
            } catch (e: IOException) {
                VideosUiState.Error
            } catch (e: HttpException) {
                VideosUiState.Error
            }
        }
    }
}
