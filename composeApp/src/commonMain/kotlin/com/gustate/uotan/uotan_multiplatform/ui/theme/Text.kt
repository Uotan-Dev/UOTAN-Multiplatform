package com.gustate.uotan.uotan_multiplatform.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun collapsedHeaderTextStyle() = TextStyle(
    color = uotanColors.onBackgroundPrimary,
    fontSize = 18.sp,
    fontWeight = FontWeight.W600
)

@Composable
fun expandedHeaderTextStyle() = TextStyle(
    color = uotanColors.onBackgroundPrimary,
    fontSize = 28.sp,
    fontWeight = FontWeight.W800
)

@Composable
fun buttonBasicTextStyle() = TextStyle(
    fontSize = 16.sp,
    fontWeight = FontWeight.W600
)

@Composable
fun inputTextStyle() = TextStyle(
    color = uotanColors.onCardPrimary,
    fontSize = 16.sp,
    fontWeight = FontWeight.W600
)

@Composable
fun describeTextStyle() = TextStyle(
    color = uotanColors.onBackgroundSecondary,
    fontSize = 12.sp,
    fontWeight = FontWeight.W400
)

@Composable
fun optionGroupTitleTextStyle() = TextStyle(
    color = uotanColors.onBackgroundSubtitle,
    fontSize = 12.sp,
    fontWeight = FontWeight.W400
)

@Composable
fun optionTitleTextStyle() = TextStyle(
    color = uotanColors.onCardPrimary,
    fontSize = 18.sp,
    fontWeight = FontWeight.W600
)

@Composable
fun optionDescriptionTextStyle() = TextStyle(
    color = uotanColors.onCardSecondary,
    fontSize = 14.sp,
    fontWeight = FontWeight.W500
)