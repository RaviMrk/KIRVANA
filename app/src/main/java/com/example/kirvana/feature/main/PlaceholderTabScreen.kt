package com.example.kirvana.feature.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.kirvana.ui.components.InfoLine
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors

/** Home / Check / Account have no designs yet. */
@Composable
fun PlaceholderTabScreen(title: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(Dimens.InGroup),
    ) {
        ScreenTitle(text = title)
        InfoLine(text = "$title is coming soon.")
    }
}
