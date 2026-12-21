package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.scene.SceneStrategy

/**
 *
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class ThreadResDetailSceneStrategy<T : Any>(
    private val delegate: ListDetailSceneStrategy<T>
) : SceneStrategy<T> by delegate {
    //object ThreadDetail
}