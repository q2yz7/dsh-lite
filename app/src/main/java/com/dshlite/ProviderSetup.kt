package com.dshlite

/** 切换供应商时的默认值：上一个供应商的接口、Key、模型不能带过来。 */
data class ProviderDefaults(val baseUrl: String, val apiKey: String, val model: String)

fun providerDefaults(id: String): ProviderDefaults = if (id == "deepseek") {
    ProviderDefaults("https://api.deepseek.com/v1", "", "deepseek-flash")
} else {
    ProviderDefaults("", "", "")
}
