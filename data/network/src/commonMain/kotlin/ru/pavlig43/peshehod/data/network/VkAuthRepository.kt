package ru.pavlig43.peshehod.data.network

interface VkAuthRepository {
    suspend fun authVk(): Result<VkData?>
}
data class VkData(
    val token: String,
    val deviceId: String
)
