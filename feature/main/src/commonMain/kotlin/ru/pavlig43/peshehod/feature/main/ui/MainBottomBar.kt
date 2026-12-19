package ru.pavlig43.peshehod.feature.main.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.ms_person
import peshehod.theme.generated.resources.ms_route
import peshehod.theme.generated.resources.navigation_profile
import peshehod.theme.generated.resources.navigation_routes
import ru.pavlig43.peshehod.feature.main.component.Config
import ru.pavlig43.peshehod.theme.PeshehodTheme


private val Config.icon: DrawableResource
    get() = when (this) {
        Config.Routes -> Res.drawable.ms_route
        Config.Profile -> Res.drawable.ms_person
    }

private val Config.label: StringResource
    get() = when (this) {
        Config.Routes -> Res.string.navigation_routes
        Config.Profile -> Res.string.navigation_profile
    }

@Composable
internal fun MainBottomBar(
    items: List<Config>,
    selectedConfig: Config,
    onSelectTab: (Config) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
            ) {
                items.forEach { config ->
                    BottomBarItem(
                        selected = config == selectedConfig,
                        icon = config.icon,
                        label = config.label,
                        onClick = { onSelectTab(config) },
                    )
                }
            }

            WormIndicator(
                selectedItem = items.indexOf(selectedConfig),
                itemCount = items.size,
            )
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(
    selected: Boolean,
    icon: DrawableResource,
    label: StringResource,
    onClick: () -> Unit,
) {
    val color by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = color,
        )

        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}

@Composable
private fun WormIndicator(selectedItem: Int, itemCount: Int, modifier: Modifier = Modifier) {
    val position by animateFloatAsState(
        targetValue = selectedItem.toFloat(),
        animationSpec = spring(
            dampingRatio = 1f,
            stiffness = Spring.StiffnessMediumLow,
        ),
    )

    val color = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .height(8.dp),
    ) {
        val itemWidth = size.width / itemCount
        val progress = (position % 1) * 2
        val center = (position.toInt() + 0.5f) * itemWidth
        val radius = size.height / 2

        val left = center + itemWidth * (progress - 1).coerceAtLeast(0f)
        val right = center + itemWidth * progress.coerceAtMost(1f)

        drawRoundRect(
            color = color,
            topLeft = Offset(left - radius, 0f),
            size = Size(right - left + size.height, size.height),
            cornerRadius = CornerRadius(radius),
        )
    }
}

@PreviewLightDark
@Composable
private fun MainBottomBarPreview() {
    var selectedConfig by remember {
        mutableStateOf<Config>(Config.Routes)
    }

    PeshehodTheme {
        MainBottomBar(
            items = Config.entries,
            selectedConfig = selectedConfig,
            onSelectTab = { selectedConfig = it },
        )
    }
}
