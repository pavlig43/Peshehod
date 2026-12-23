package ru.pavlig43.peshehod.feature.avatar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.avatar_photo
import peshehod.theme.generated.resources.route_waterfall
import ru.pavlig43.peshehod.feature.avatar.component.AvatarComponent
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun AvatarLayout(size: Dp, component: AvatarComponent,modifier: Modifier = Modifier) {
    val photo by component.photo.collectAsState()
    AsyncImage(
        model = photo,
        fallback = if (LocalInspectionMode.current) painterResource(Res.drawable.route_waterfall) else null,
        contentDescription = if (photo == null) null else stringResource(Res.string.avatar_photo),
        contentScale = ContentScale.Crop,
        modifier = modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer),
    )
}

val previewAvatar: AvatarComponent = object : AvatarComponent {
    override val photo = MutableStateFlow<PlatformFile?>(null)
}

@PreviewLightDark
@Composable
private fun AvatarLayoutPreview() {
    PeshehodTheme {
        AvatarLayout(size = 104.dp, component = previewAvatar)
    }
}
