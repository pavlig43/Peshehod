package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberCameraPickerLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.ms_delete
import peshehod.theme.generated.resources.ms_edit
import peshehod.theme.generated.resources.ms_photo_camera
import peshehod.theme.generated.resources.ms_photo_library
import peshehod.theme.generated.resources.profile_choose_photo
import peshehod.theme.generated.resources.profile_delete_photo
import peshehod.theme.generated.resources.profile_edit_photo
import peshehod.theme.generated.resources.profile_take_photo
import ru.pavlig43.peshehod.components.PeshehodListItem
import ru.pavlig43.peshehod.components.PeshehodModalBottomSheet
import ru.pavlig43.peshehod.feature.avatar.ui.AvatarLayout

@Composable
internal fun ProfileAvatar(
    avatar: PlatformFile?,
    nameState: String?,
    onEditAvatar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        AvatarLayout(
            size = 180.dp,
            photo = avatar,
            name = nameState.orEmpty(),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        if (nameState != null) {
            OutlinedIconButton(
                onClick = onEditAvatar,
                modifier = Modifier.align(Alignment.BottomEnd),
                shape = CircleShape,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                colors = IconButtonDefaults.outlinedIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ms_edit),
                    contentDescription = stringResource(Res.string.profile_edit_photo),
                )
            }
        }
    }
}

@Composable
internal fun AvatarMbs(
    photo: PlatformFile?,
    onUpsertAvatar: (PlatformFile) -> Unit,
    onDeleteAvatar: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val galleryLauncher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.Single,
    ) { file ->
        file?.let { onUpsertAvatar(it) }
    }
    val cameraLauncher = rememberCameraPickerLauncher { file ->
        file?.let { onUpsertAvatar(it) }
    }

    PeshehodModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = stringResource(Res.string.profile_edit_photo),
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            PeshehodListItem(
                icon = Res.drawable.ms_photo_library,
                title = stringResource(Res.string.profile_choose_photo),
                modifier = Modifier.clickable { galleryLauncher.launch() },
                divider = true,
                showChevron = false,
            )
            PeshehodListItem(
                icon = Res.drawable.ms_photo_camera,
                title = stringResource(Res.string.profile_take_photo),
                modifier = Modifier.clickable { cameraLauncher.launch() },
                divider = photo != null,
                showChevron = false,
            )
            if (photo != null) {
                PeshehodListItem(
                    icon = Res.drawable.ms_delete,
                    title = stringResource(Res.string.profile_delete_photo),
                    modifier = Modifier.clickable(onClick = onDeleteAvatar),
                    showChevron = false,
                    contentColor = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
