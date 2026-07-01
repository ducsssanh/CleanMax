package com.cleanmax.core.devtools

data class SeedResult(
    val affectedItems: Int,
    val message: String
)

interface DemoDataSeeder {
    suspend fun seed(): SeedResult
    suspend fun clear(): SeedResult
}

class NoOpDemoDataSeeder : DemoDataSeeder {
    override suspend fun seed(): SeedResult = SeedResult(0, "Demo data tools are unavailable in this build")

    override suspend fun clear(): SeedResult = SeedResult(0, "Demo data tools are unavailable in this build")
}
