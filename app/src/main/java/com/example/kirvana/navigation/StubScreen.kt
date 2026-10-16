package com.example.kirvana.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors

/**
 * Temporary destination used until a track replaces it with the real screen.
 * Shows [label] as the title and one button per action (label → onClick).
 */
@Composable
fun StubScreen(label: String, vararg actions: Pair<String, () -> Unit>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(Dimens.InGroup),
    ) {
        ScreenTitle(text = label)
        actions.forEach { (text, onClick) ->
            SecondaryButton(text = text, onClick = onClick, modifier = Modifier.fillMaxWidth())
        }
    }
}
