package ru.pavlig43.peshehod.feature.auth.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.google
import peshehod.theme.generated.resources.vk
import ru.pavlig43.peshehod.theme.PeshehodTheme



@Composable
internal fun SocialAuth(
    icon: DrawableResource,
    socialName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier, onClick = onClick) {
        Box(
            Modifier.fillMaxWidth().height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterStart).size(36.dp).padding(start = 8.dp),
                tint = Color.Unspecified
            )
            Text("Войти с $socialName", style = MaterialTheme.typography.titleMedium)
        }
    }
}


private class SocialAuthPreviewProvider :
    PreviewParameterProvider<Pair<DrawableResource, String>> {
    override val values: Sequence<Pair<DrawableResource, String>>
        get() = sequenceOf(
            Res.drawable.vk to "VK",
            Res.drawable.google to "Google"
        )
}

@PreviewLightDark
@Composable
private fun SocialAuthPreview(
    @PreviewParameter(SocialAuthPreviewProvider::class)
    account: Pair<DrawableResource, String>
) {
    val [icon, name] = account
    PeshehodTheme {
        SocialAuth(
            icon = icon,
            socialName = name,
            onClick = {},
        )
    }

}
