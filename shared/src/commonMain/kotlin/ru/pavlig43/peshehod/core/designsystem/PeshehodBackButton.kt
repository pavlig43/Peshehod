package ru.pavlig43.peshehod.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_chevron_right

@Composable
fun PeshehodBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Назад",
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(MaterialTheme.dimensions.minTouchTarget),
    ) {
        Box(
            modifier = Modifier.size(MaterialTheme.dimensions.backButtonSurface),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.18f)
                    .background(MaterialTheme.colorScheme.onSurface, CircleShape)
                    .border(MaterialTheme.dimensions.backButtonBorder, MaterialTheme.colorScheme.onSurface, CircleShape),
            )
            CatalogIcon(
                resource = Res.drawable.ms_chevron_right,
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(MaterialTheme.dimensions.icon)
                    .rotate(180f),
            )
        }
    }
}
