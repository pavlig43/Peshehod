package ru.pavlig43.peshehod.feature.auth.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.feature.auth.generated.resources.Res
import peshehod.feature.auth.generated.resources.auth_provider_google
import peshehod.feature.auth.generated.resources.auth_provider_vk
import peshehod.feature.auth.generated.resources.auth_sign_in_with
import peshehod.theme.generated.resources.google
import peshehod.theme.generated.resources.vk
import ru.pavlig43.peshehod.theme.PeshehodTheme
import peshehod.theme.generated.resources.Res as ThemeRes



@Composable
internal fun SocialAuth(provider: SocialProvider, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.semantics { role = Role.Button }, onClick = onClick) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(provider.icon),
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterStart).size(36.dp).padding(start = 8.dp),
                tint = Color.Unspecified,
            )
            Text(
                text = stringResource(Res.string.auth_sign_in_with, stringResource(provider.label)),
                modifier = Modifier.padding(horizontal = 44.dp, vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

private class SocialAuthPreviewProvider : PreviewParameterProvider<SocialProvider> {
    override val values = SocialProvider.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun SocialAuthPreview(@PreviewParameter(SocialAuthPreviewProvider::class) provider: SocialProvider) {
    PeshehodTheme {
        SocialAuth(provider = provider, onClick = {})
    }
}
internal enum class SocialProvider(val icon: DrawableResource, val label: StringResource) {
    VK(ThemeRes.drawable.vk, Res.string.auth_provider_vk),
    Google(ThemeRes.drawable.google, Res.string.auth_provider_google),
}
