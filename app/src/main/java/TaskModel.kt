package com.example.btvn_tuan7
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

data class Task(
    val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val priority: String?,
    val category: String?,
    val date: String?,
    val colorCode: String?
)
interface TaskApiService {
    @GET("researchUTH/tasks_")
    suspend fun getTasks(): List<Task>
    @GET("researchUTH/task_new/{id}")
    suspend fun getTaskDetail(@Path("id") id: String): Task
    @DELETE("researchUTH/task_/{id}")
    suspend fun deleteTask(@Path("id") id: String)
}
object RetrofitClient {
    private const val BASE_URL = "https://amock.io/api/"

    val api: TaskApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TaskApiService::class.java)
    }
}