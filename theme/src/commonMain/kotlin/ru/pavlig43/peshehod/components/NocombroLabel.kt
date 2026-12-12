package ru.pavlig43.peshehod.components

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import org.jetbrains.compose.resources.painterResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.nocombro_label

@Composable
fun NocombroLabel(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.nocombro_label),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        contentDescription = null,
        modifier = modifier,
    )
}
