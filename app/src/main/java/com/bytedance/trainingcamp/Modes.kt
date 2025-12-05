package com.bytedance.trainingcamp

import com.google.gson.annotations.SerializedName

/**
 * 国家信息数据模型
 * 对应世界银行 API 返回的国家对象
 */
data class Country(
    @SerializedName("id")
    val id: String = "",  // 国家代码，如 "BGD"

    @SerializedName("iso2Code")
    val iso2Code: String = "",  // ISO 两字母代码，如 "BD"

    @SerializedName("name")
    val name: String = "",  // 国家名称，如 "Bangladesh"

    @SerializedName("incomeLevel")
    val incomeLevel: IncomeLevel? = null,  // 收入水平

    @SerializedName("capitalCity")
    val capitalCity: String = "",  // 首都

    @SerializedName("longitude")
    val longitude: String = "",  // 经度

    @SerializedName("latitude")
    val latitude: String = ""  // 纬度
)

/**
 * 收入水平
 */
data class IncomeLevel(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("iso2code")
    val iso2Code: String = "",

    @SerializedName("value")
    val value: String = ""  // 如 "Lower middle income"
)

/**
 * GDP 增长率数据
 */
data class GdpGrowthData(
    @SerializedName("indicator")
    val indicator: Indicator? = null,  // 指标信息

    @SerializedName("countryiso3code")
    val countryIso3Code: String = "",  // 国家代码

    @SerializedName("date")
    val date: String = "",  // 年份，如 "2024"

    @SerializedName("value")
    val value: Double? = null  // GDP 增长率值
)

/**
 * 指标信息
 */
data class Indicator(
    @SerializedName("id")
    val id: String = "",  // 如 "NY.GDP.MKTP.KD.ZG"

    @SerializedName("value")
    val value: String = ""  // 如 "GDP growth (annual %)"
)