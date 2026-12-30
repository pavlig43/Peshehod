package ru.pavlig43.peshehod.feature.avatar.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.compressImage
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.avatar.AvatarDto
import ru.pavlig43.peshehod.data.database.avatar.AvatarSyncStatus
import ru.pavlig43.peshehod.data.network.AvatarRemoteDataSource
import ru.pavlig43.peshehod.data.network.Syncable
import ru.pavlig43.peshehod.data.network.SyncableResult
import kotlin.uuid.Uuid

interface AvatarRepository {
    fun getLocalAvatar(userId: String): Flow<PlatformFile?>
    suspend fun saveLocalAvatar(userId: String, file: PlatformFile)
    suspend fun deleteLocalAvatar(userId: String)
}

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AvatarRepository>()
)
@ContributesIntoSet(
    scope = AppScope::class,
    binding = binding<Syncable>()
)
@SingleIn(AppScope::class)
@Inject
class AvatarRepositoryImpl(
    private val remote: AvatarRemoteDataSource,
    database: PeshehodDatabase,
) : AvatarRepository, Syncable {
    private fun AvatarDto.toPlatformFile(): PlatformFile = FileKit.filesDir / userId / avatarId
    private val avatarDao = database.avatarDao()

    override fun getLocalAvatar(userId: String): Flow<PlatformFile?> =
        avatarDao.getLocalAvatarFlow(userId).map { dto ->
            dto?.takeUnless {
                it.syncStatus == AvatarSyncStatus.PENDING_DELETE
            }?.toPlatformFile()
        }

    override suspend fun saveLocalAvatar(userId: String, file: PlatformFile) {
        val oldAvatar = avatarDao.getLocalAvatar(userId)
        val newAvatarDto = AvatarDto(
            userId = userId,
            avatarId = Uuid.random().toString(),
            syncStatus = AvatarSyncStatus.PENDING_UPLOAD,
        )
        val newAvatar = FileKit.compressImage(
            file = file,
            maxWidth = 1024,
            maxHeight = 1024
        )
        (FileKit.filesDir / userId).createDirectories()
        newAvatarDto.toPlatformFile().write(newAvatar)
        avatarDao.upsertLocalAvatar(newAvatarDto)
        oldAvatar?.toPlatformFile()?.delete(mustExist = false)
    }

    override suspend fun deleteLocalAvatar(userId: String) {
        val dto = avatarDao.getLocalAvatar(userId)
            ?: return

        avatarDao.upsertLocalAvatar(
            dto.copy(syncStatus = AvatarSyncStatus.PENDING_DELETE),
        )

        dto.toPlatformFile().delete(mustExist = false)
    }

    /**
     * Если в локальной БД есть запись об аватаре, отправляет изменения на сервер.
     * Если записи нет, пытается скачать аватар. Скачанное фото не заменит снимок,
     * который пользователь выбрал за это время.
     */
    override suspend fun sync(userId: String): SyncableResult {
        return syncResult {
            val localAvatarDto = avatarDao.getLocalAvatar(userId)
            if (localAvatarDto != null) {
                pushChanges(localAvatarDto)
                return@syncResult
            }

            val remoteAvatar = remote.getRemoteAvatar(userId) ?: return@syncResult
            val newAvatarDto = AvatarDto(
                userId = userId,
                avatarId = Uuid.random().toString(),
                syncStatus = AvatarSyncStatus.SYNCED
            )
            (FileKit.filesDir / userId).createDirectories()
            newAvatarDto.toPlatformFile().write(remoteAvatar)
            if (avatarDao.insertIfAbsent(newAvatarDto) == -1L) {
                newAvatarDto.toPlatformFile().delete(mustExist = false)
            }
        }
    }

    /**
     * Загружает новое фото на сервер или удаляет старое по запросу пользователя.
     * Если изменений нет, к серверу не обращается.
     */
    override suspend fun pushChanges(userId: String): SyncableResult {
        return syncResult {
            val localAvatarDto = avatarDao.getLocalAvatar(userId) ?: return@syncResult
            pushChanges(localAvatarDto)
        }
    }

    private suspend fun pushChanges(localAvatarDto: AvatarDto) {
        val userId = localAvatarDto.userId
        when (localAvatarDto.syncStatus) {
            AvatarSyncStatus.PENDING_UPLOAD -> {
                remote.uploadRemoteAvatar(
                    userId = userId,
                    avatar = localAvatarDto.toPlatformFile().readBytes()
                )
                avatarDao.confirmRemoteUpload(
                    userId = userId,
                    avatarId = localAvatarDto.avatarId
                )
            }
            AvatarSyncStatus.SYNCED -> Unit
            AvatarSyncStatus.PENDING_DELETE -> {
                remote.deleteRemoteAvatar(userId)
                avatarDao.confirmRemoteDelete(
                    userId = userId,
                    avatarId = localAvatarDto.avatarId
                )
            }
        }
    }
}
