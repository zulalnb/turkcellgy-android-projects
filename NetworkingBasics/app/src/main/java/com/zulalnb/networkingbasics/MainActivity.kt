package com.zulalnb.networkingbasics

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.gson.GsonBuilder
import com.zulalnb.networkingbasics.databinding.ActivityMainBinding
import com.zulalnb.networkingbasics.model.Post
import com.zulalnb.networkingbasics.network.NetworkResult
import com.zulalnb.networkingbasics.network.RetrofitClient
import com.zulalnb.networkingbasics.network.ServiceConstants
import com.zulalnb.networkingbasics.network.WebService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Okhttp kütüphanesi, android dünyasında network işlemleri için en fazla tercih edilen kütüphanelerden birisidir.

// Retrofit kütüphanesi, Okhttp kütüphanesi gibi network işlemleri için en fazla tercih edilen
// kütüphanelerden birisidir.

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val webService = WebService()
    private val prettyGson = GsonBuilder().setPrettyPrinting().create()
    private var activeRequestJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupOkHttpButtons()
        setupRetrofitButtons()
        setupResultScroll()
    }

    // Dış NestedScrollView'in iç sonuç kutusundaki kaydırmayı kesmesini engeller.
    @SuppressLint("ClickableViewAccessibility")
    private fun setupResultScroll() {
        binding.scrollResultBody.setOnTouchListener { view, event ->
            val canScroll = view.canScrollVertically(1) || view.canScrollVertically(-1)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    view.parent.requestDisallowInterceptTouchEvent(canScroll)
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        }
    }

    private fun setupOkHttpButtons() = with(binding) {
        btnOkHttpGetObject.setOnClickListener {
            executeRequest(
                clientName = CLIENT_OKHTTP,
                methodLabel = getString(R.string.http_get_object),
                request = { webService.getObject() },
                formatter = { post -> prettyGson.toJson(post) }
            )
        }

        btnOkHttpGetArray.setOnClickListener {
            executeRequest(
                clientName = CLIENT_OKHTTP,
                methodLabel = getString(R.string.http_get_array),
                request = { webService.getArray() },
                formatter = { posts -> formatPostList(posts) }
            )
        }

        btnOkHttpPost.setOnClickListener {
            executeRequest(
                clientName = CLIENT_OKHTTP,
                methodLabel = getString(R.string.http_post),
                request = { webService.createPost(sampleCreatePost()) },
                formatter = { post -> prettyGson.toJson(post) }
            )
        }

        btnOkHttpPut.setOnClickListener {
            executeRequest(
                clientName = CLIENT_OKHTTP,
                methodLabel = getString(R.string.http_put),
                request = { webService.updatePost(sampleUpdatePost()) },
                formatter = { post -> prettyGson.toJson(post) }
            )
        }

        btnOkHttpDelete.setOnClickListener {
            executeRequest(
                clientName = CLIENT_OKHTTP,
                methodLabel = getString(R.string.http_delete),
                request = { webService.deletePost() },
                formatter = { rawBody ->
                    rawBody.ifBlank { getString(R.string.result_delete_success) }
                }
            )
        }
    }

    private fun setupRetrofitButtons() = with(binding) {
        btnRetrofitGetObject.setOnClickListener {
            executeRequest(
                clientName = CLIENT_RETROFIT,
                methodLabel = getString(R.string.http_get_object),
                request = { RetrofitClient.safeApiCall { RetrofitClient.service.getObject() } },
                formatter = { post -> prettyGson.toJson(post) }
            )
        }

        btnRetrofitGetArray.setOnClickListener {
            executeRequest(
                clientName = CLIENT_RETROFIT,
                methodLabel = getString(R.string.http_get_array),
                request = { RetrofitClient.safeApiCall { RetrofitClient.service.getArray() } },
                formatter = { posts -> formatPostList(posts) }
            )
        }

        btnRetrofitPost.setOnClickListener {
            executeRequest(
                clientName = CLIENT_RETROFIT,
                methodLabel = getString(R.string.http_post),
                request = {
                    RetrofitClient.safeApiCall {
                        RetrofitClient.service.createPost(sampleCreatePost())
                    }
                },
                formatter = { post -> prettyGson.toJson(post) }
            )
        }

        btnRetrofitPut.setOnClickListener {
            executeRequest(
                clientName = CLIENT_RETROFIT,
                methodLabel = getString(R.string.http_put),
                request = {
                    RetrofitClient.safeApiCall {
                        RetrofitClient.service.updatePost(sampleUpdatePost())
                    }
                },
                formatter = { post -> prettyGson.toJson(post) }
            )
        }

        btnRetrofitDelete.setOnClickListener {
            executeRequest(
                clientName = CLIENT_RETROFIT,
                methodLabel = getString(R.string.http_delete),
                request = { RetrofitClient.safeApiCall { RetrofitClient.service.deletePost() } },
                formatter = { getString(R.string.result_delete_success) }
            )
        }
    }

    private fun <T> executeRequest(
        clientName: String,
        methodLabel: String,
        request: suspend () -> NetworkResult<T>,
        formatter: (T) -> String
    ) {
        // Önceki tamamlanmamış isteği iptal ederek çakışmayı önler.
        activeRequestJob?.cancel()
        // Activity yaşam döngüsüne bağlı çalışır; ekran kapanınca otomatik iptal olur.
        activeRequestJob = lifecycleScope.launch {
            showLoading(clientName, methodLabel)
            Log.d(TAG, "[$clientName] $methodLabel isteği başlatıldı")

            when (val result = request()) {
                is NetworkResult.Success -> {
                    // Uzun JSON listelerini formatlarken UI thread'i bloklamamak için Default dispatcher kullanılır.
                    val formatted = withContext(Dispatchers.Default) {
                        formatter(result.data)
                    }
                    showSuccess(clientName, methodLabel, result.statusCode, formatted)
                    Log.d(
                        TAG,
                        "[$clientName] $methodLabel BAŞARILI (HTTP ${result.statusCode}):\n$formatted"
                    )
                }

                is NetworkResult.Error -> {
                    showError(clientName, methodLabel, result.statusCode, result.message)
                    Log.e(
                        TAG,
                        "[$clientName] $methodLabel HATA (HTTP ${result.statusCode ?: "-"}): ${result.message}"
                    )
                }
            }
        }
    }

    private fun showLoading(clientName: String, methodLabel: String) = with(binding) {
        progressLoading.isVisible = true
        tvResultStatus.text = getString(R.string.result_loading_format, clientName, methodLabel)
        tvResultStatus.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.section_subtitle))
        tvResultBody.text = ""
        scrollResultBody.scrollTo(0, 0)
    }

    private fun showSuccess(
        clientName: String,
        methodLabel: String,
        statusCode: Int,
        bodyText: String
    ) = with(binding) {
        progressLoading.isVisible = false
        tvResultStatus.text = getString(
            R.string.result_status_format,
            clientName,
            methodLabel,
            statusCode
        )
        tvResultStatus.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.status_success))
        tvResultBody.text = bodyText
        scrollResultBody.scrollTo(0, 0)
    }

    private fun showError(
        clientName: String,
        methodLabel: String,
        statusCode: Int?,
        errorMessage: String
    ) = with(binding) {
        progressLoading.isVisible = false
        tvResultStatus.text = if (statusCode != null) {
            getString(R.string.result_error_status_format, clientName, methodLabel, statusCode)
        } else {
            getString(R.string.result_error_format, clientName, methodLabel)
        }
        tvResultStatus.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.status_error))
        tvResultBody.text = errorMessage
        scrollResultBody.scrollTo(0, 0)
    }

    private fun formatPostList(posts: List<Post>): String {
        val allItemsJson = prettyGson.toJson(posts)
        return getString(R.string.result_array_summary, posts.size, allItemsJson)
    }

    private fun sampleCreatePost(): Post = Post(
        userId = ServiceConstants.SAMPLE_USER_ID,
        title = ServiceConstants.SAMPLE_TITLE,
        body = ServiceConstants.SAMPLE_BODY
    )

    private fun sampleUpdatePost(): Post = Post(
        id = 1,
        userId = ServiceConstants.SAMPLE_USER_ID,
        title = ServiceConstants.SAMPLE_UPDATED_TITLE,
        body = ServiceConstants.SAMPLE_UPDATED_BODY
    )

    companion object {
        private const val TAG = "NetworkingBasics"
        private const val CLIENT_OKHTTP = "OkHttp"
        private const val CLIENT_RETROFIT = "Retrofit"
    }
}
