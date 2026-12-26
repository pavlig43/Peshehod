package ru.pavlig43.peshehod.feature.avatar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import io.github.vinceglb.filekit.PlatformFile
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.avatar_photo
import peshehod.theme.generated.resources.ms_person
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun AvatarLayout(size: Dp, photo: PlatformFile?, name: CharSequence, modifier: Modifier = Modifier) {
    val avatarModifier = modifier
        .size(size)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainer)

    if (photo == null) {
        AvatarPlaceholder(name, modifier = avatarModifier)
    } else {
        SubcomposeAsyncImage(
            model = photo,
            contentDescription = stringResource(Res.string.avatar_photo),
            modifier = avatarModifier,
            contentScale = ContentScale.Crop,
            loading = { AvatarPlaceholder(name) },
            error = { AvatarPlaceholder(name) },
        )
    }
}

@Suppress("MagicNumber")
@Composable
private fun AvatarPlaceholder(name: CharSequence, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (name.isNotBlank()) {
            Text(
                text = name.trimStart().first().uppercase(),
                style = MaterialTheme.typography.headlineLarge,
            )
        } else {
            Icon(
                painter = painterResource(Res.drawable.ms_person),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(0.5f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AvatarLayoutPreview() {
    PeshehodTheme {
        AvatarLayout(size = 104.dp, photo = null, name = "")
    }
}
