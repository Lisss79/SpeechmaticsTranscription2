package com.lisss79.smt2sdk.data.api

import com.lisss79.smt2sdk.data.model.response.CreateTranscriptionJobResponseDto
import com.lisss79.smt2sdk.data.model.response.GetAllJobsResponseDto
import com.lisss79.smt2sdk.data.model.response.GetJobResponseDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface Smt2Api {

    @GET("jobs/{id}")
    suspend fun getJob(@Path("id") id: String): GetJobResponseDto

    @DELETE("jobs/{id}")
    suspend fun deleteJob(@Path("id") id: String): GetJobResponseDto

    @GET("jobs")
    suspend fun getAllJobs(): GetAllJobsResponseDto

    @POST("jobs")
    @Multipart
    suspend fun createTranscriptionJob(
        @Part("config") config: RequestBody,
        @Part dataFile: MultipartBody.Part,
    ): CreateTranscriptionJobResponseDto

    @GET("jobs/{id}/transcript")
    suspend fun getTranscript(@Path("id") id: String): GetTranscriptDto
}