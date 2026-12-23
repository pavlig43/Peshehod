package ru.pavlig43.peshehod.feature.avatar.component

import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ru.pavlig43.peshehod.feature.avatar.data.AvatarRepository
import ru.pavlig43.utils.componentCoroutineScope

interface AvatarComponent {
    val photo: StateFlow<PlatformFile?>
}

@AssistedInject
class AvatarComponentImpl(
    @Assisted componentContext: ComponentContext,
    @Assisted userId: String,
    avatarRepository: AvatarRepository,
) : ComponentContext by componentContext,
    AvatarComponent {

    private val coroutineScope = componentCoroutineScope()
    override val photo = avatarRepository.getPhotoFlow(userId).stateIn(
        coroutineScope,
        SharingStarted.Lazily,
        null,
    )
}
