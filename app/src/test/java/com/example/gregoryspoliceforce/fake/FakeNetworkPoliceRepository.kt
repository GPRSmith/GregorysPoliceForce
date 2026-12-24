package com.example.gregoryspoliceforce.fake

import com.example.gregoryspoliceforce.state.PoliceRepository
import com.example.gregoryspoliceforce.data.model.Force
import com.example.gregoryspoliceforce.data.model.ForceDetail
import kotlinx.coroutines.CompletableDeferred
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

class FakeNetworkPoliceRepository : PoliceRepository {
    override suspend fun getForceList(): List<Force> {
        return FakeDataSource.fakeForceList
    }

    override suspend fun getSpecificForce(id: String): ForceDetail {
        return FakeDataSource.fakeForceDetail
    }
}

/** Fails every call the way Retrofit does when the API returns 429 Too Many Requests. */
class RateLimitedPoliceRepository : PoliceRepository {
    override suspend fun getForceList(): List<Force> = throw tooManyRequests()

    override suspend fun getSpecificForce(id: String): ForceDetail = throw tooManyRequests()

    private fun tooManyRequests() =
        HttpException(Response.error<Any>(429, ResponseBody.create(null, "")))
}

/** Holds each detail request open until the test calls [respond]. */
class ControllablePoliceRepository : PoliceRepository {
    private val responses = mutableMapOf<String, CompletableDeferred<ForceDetail>>()

    override suspend fun getForceList(): List<Force> = FakeDataSource.fakeForceList

    override suspend fun getSpecificForce(id: String): ForceDetail = responseFor(id).await()

    fun respond(id: String) {
        responseFor(id).complete(FakeDataSource.fakeForceDetail.copy(id = id))
    }

    private fun responseFor(id: String) = responses.getOrPut(id) { CompletableDeferred() }
}
