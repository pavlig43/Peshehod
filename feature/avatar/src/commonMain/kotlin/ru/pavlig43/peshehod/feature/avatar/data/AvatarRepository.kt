package ru.pavlig43.peshehod.feature.avatar.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.copyTo
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.filesDir
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.avatar.AvatarDto
import ru.pavlig43.peshehod.data.database.avatar.PhotoSyncStatus
import kotlin.uuid.Uuid

interface AvatarRepository {
    fun getPhotoFlow(userId: String): Flow<PlatformFile?>
    suspend fun savePhoto(userId: String, file: PlatformFile)
    suspend fun deletePhoto(userId: String)
}

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class AvatarRepositoryImpl(database: PeshehodDatabase) : AvatarRepository {
    private fun AvatarDto.toPlatformFile(): PlatformFile = FileKit.filesDir / userId / photoId
    private val avatarDao = database.avatarDao()
    override fun getPhotoFlow(userId: String): Flow<PlatformFile?> = avatarDao.getPhotoFlow(userId).map { dto ->
        dto?.takeUnless {
            it.syncStatus == PhotoSyncStatus.PENDING_DELETE
        }?.toPlatformFile()
    }

    override suspend fun savePhoto(userId: String, file: PlatformFile) {
        val oldPhoto = avatarDao.getPhotoFlow(userId).first()
        val newPhotoDto = AvatarDto(
            userId = userId,
            photoId = Uuid.random().toString(),
            syncStatus = PhotoSyncStatus.PENDING_UPLOAD,
        )
        (FileKit.filesDir / userId).createDirectories()
        file.copyTo(newPhotoDto.toPlatformFile())
        avatarDao.upsertAvatar(newPhotoDto)
        oldPhoto?.toPlatformFile()?.delete(mustExist = false)
    }

    override suspend fun deletePhoto(userId: String) {
        val dto = avatarDao.getPhotoFlow(userId).first()
            ?: return

        avatarDao.upsertAvatar(
            dto.copy(syncStatus = PhotoSyncStatus.PENDING_DELETE),
        )

        dto.toPlatformFile().delete(mustExist = false)
    }
}
