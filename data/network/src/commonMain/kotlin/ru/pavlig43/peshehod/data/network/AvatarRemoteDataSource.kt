package ru.pavlig43.peshehod.data.network

import io.ktor.http.ContentType
import io.supabase.SupabaseClient
import io.supabase.exceptions.RestException
import io.supabase.storage.StorageRestException
import io.supabase.storage.storage

interface AvatarRemoteDataSource {
    suspend fun uploadRemoteAvatar(userId: String, avatar: ByteArray)
    suspend fun getRemoteAvatar(userId: String): ByteArray?
    suspend fun deleteRemoteAvatar(userId: String)
}

class AvatarRemoteDataSourceImpl(client: SupabaseClient) : AvatarRemoteDataSource {
    private val storage = client.storage.from("avatars")

    private fun avatarPath(userId: String): String = "$userId/avatar.jpg"

    override suspend fun uploadRemoteAvatar(userId: String, avatar: ByteArray) {
        storage.upload(avatarPath(userId), avatar) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }
    }

    override suspend fun getRemoteAvatar(userId: String): ByteArray? =
        try {
            storage.downloadAuthenticated(avatarPath(userId))
        } catch (e: StorageRestException) {
            if (e.code == "NoSuchKey") null else throw e
        }

    override suspend fun deleteRemoteAvatar(userId: String) {
        storage.delete(avatarPath(userId))
    }
}
