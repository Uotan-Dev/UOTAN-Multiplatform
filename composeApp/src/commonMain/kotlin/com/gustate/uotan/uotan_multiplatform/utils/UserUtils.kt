package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.avatar_description
import uotan_multiplatform.composeapp.generated.resources.avatar_loading_description
import uotan_multiplatform.composeapp.generated.resources.unknown_user

object UserUtils {
    @Composable
    fun nameToAvatarDesc(
        isLoading: Boolean,
        userName: String? = stringResource(
            resource = Res.string.unknown_user
        )
    ): String {
        val name = userName ?: stringResource(
            resource = Res.string.unknown_user
        )
        val description = if (isLoading) {
            stringResource(
                resource = Res.string
                    .avatar_loading_description,
            )
        } else stringResource(
            resource = Res.string.avatar_description,
            name
        )
        return description
    }
}