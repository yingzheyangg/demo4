package com.bytedance.trainingcamp

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParser
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/**
 * 世界银行 API 工具类
 * 使用 OkHttp 进行网络请求
 */
object WorldBankApi {
    // TAG 用于日志打印
    private const val TAG = "WorldBankApi"

    // API 基础地址
    private const val BASE_URL = "https://api.worldbank.org/v2/"

    // OkHttp 客户端（单例），配置了耗时拦截器
    private val client = OkHttpClient.Builder()
        .addInterceptor(TimingInterceptor())
        .build()

    // Gson 用于 JSON 解析
    private val gson = Gson()

    // 主线程 Handler，用于在主线程回调结果
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * 耗时统计拦截器
     * 用于记录每个网络请求的耗时
     */
    private class TimingInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()

            // 记录请求开始时间
            val startTime = System.currentTimeMillis()

            // 打印请求开始日志
            Log.d(TAG, "开始请求: ${request.url}")

            try {
                // 执行请求
                val response = chain.proceed(request)

                // 计算耗时
                val duration = System.currentTimeMillis() - startTime

                // 打印请求完成日志
                Log.d(TAG, "请求完成: ${request.url} | 耗时: ${duration}ms | 状态码: ${response.code}")

                return response
            } catch (e: Exception) {
                // 计算耗时
                val duration = System.currentTimeMillis() - startTime

                // 打印请求失败日志
                Log.e(TAG, "请求失败: ${request.url} | 耗时: ${duration}ms | 错误: ${e.message}")

                throw e
            }
        }
    }

    /**
     * 获取南亚地区国家列表
     * @param callback 回调接口
     */
    fun getSouthAsiaCountries(callback: ApiCallback<List<Country>>) {
        // 构建请求地址
        val url = "${BASE_URL}country?format=json&region=SAS"

        // 创建请求
        val request = Request.Builder()
            .url(url)
            .build()

        // 异步执行请求
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // 请求失败，在主线程回调错误
                mainHandler.post { callback.onError(e) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful && response.body != null) {
                    try {
                        // 世界银行 API 返回的是一个包含两个元素的数组
                        // 第一个元素是分页信息，第二个元素是数据数组
                        val json = response.body!!.string()
                        val jsonArray = JsonParser.parseString(json).asJsonArray

                        if (jsonArray.size() >= 2) {
                            // 获取第二个元素（国家数据数组）
                            val countriesArray = jsonArray[1].asJsonArray
                            val countries = mutableListOf<Country>()

                            for (element in countriesArray) {
                                val country = gson.fromJson(element, Country::class.java)
                                countries.add(country)
                            }

                            // 在主线程回调成功结果
                            mainHandler.post { callback.onSuccess(countries) }
                        } else {
                            mainHandler.post {
                                callback.onError(Exception("Invalid response format"))
                            }
                        }
                    } catch (e: Exception) {
                        // 解析失败
                        mainHandler.post { callback.onError(e) }
                    }
                } else {
                    // 响应不成功
                    mainHandler.post {
                        callback.onError(IOException("Response not successful: ${response.code}"))
                    }
                }
            }
        })
    }

    /**
     * 获取指定国家的 GDP 增长率数据
     * @param countryCode 国家代码（如 "CN", "IND"）
     * @param callback 回调接口
     */
    fun getGdpGrowthData(countryCode: String, callback: ApiCallback<List<GdpGrowthData>>) {
        // 构建请求地址
        val url = "${BASE_URL}country/$countryCode/indicator/NY.GDP.MKTP.KD.ZG?format=json"

        // 创建请求
        val request = Request.Builder()
            .url(url)
            .build()

        // 异步执行请求
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // 请求失败，在主线程回调错误
                mainHandler.post { callback.onError(e) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful && response.body != null) {
                    try {
                        // 世界银行 API 返回的是一个包含两个元素的数组
                        // 第一个元素是分页信息，第二个元素是数据数组
                        val json = response.body!!.string()
                        val jsonArray = JsonParser.parseString(json).asJsonArray

                        if (jsonArray.size() >= 2) {
                            // 获取第二个元素（GDP 数据数组）
                            val dataArray = jsonArray[1].asJsonArray
                            val gdpDataList = mutableListOf<GdpGrowthData>()

                            for (element in dataArray) {
                                // 跳过 null 元素
                                if (!element.isJsonNull) {
                                    val gdpData = gson.fromJson(element, GdpGrowthData::class.java)
                                    // 只添加有值的数据
                                    if (gdpData.value != null) {
                                        gdpDataList.add(gdpData)
                                    }
                                }
                            }

                            // 在主线程回调成功结果
                            mainHandler.post { callback.onSuccess(gdpDataList) }
                        } else {
                            mainHandler.post {
                                callback.onError(Exception("Invalid response format"))
                            }
                        }
                    } catch (e: Exception) {
                        // 解析失败
                        mainHandler.post { callback.onError(e) }
                    }
                } else {
                    // 响应不成功
                    mainHandler.post {
                        callback.onError(IOException("Response not successful: ${response.code}"))
                    }
                }
            }
        })
    }

    /**
     * API 回调接口
     * @param T 返回数据类型
     */
    interface ApiCallback<T> {
        /**
         * 请求成功回调
         * @param data 返回的数据
         */
        fun onSuccess(data: T)

        /**
         * 请求失败回调
         * @param e 异常信息
         */
        fun onError(e: Exception)
    }
}