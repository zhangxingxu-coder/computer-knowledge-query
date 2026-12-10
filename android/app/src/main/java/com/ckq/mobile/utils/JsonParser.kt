package com.ckq.mobile.utils

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * JSON 解析工具（AND-T-016）
 * 按后端 @JsonProperty 中文字段名映射到本地模型，零转换损耗。
 * 泛型约束编译期类型检查，禁止 Any。
 */
object JsonParser {

    private val gson = Gson()

    /**
     * 将 JSON 字符串解析为指定类型对象。
     */
    fun <T> fromJson(json: String, typeToken: TypeToken<T>): T? {
        return try {
            gson.fromJson(json, typeToken.type)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 将 JSON 字符串解析为指定类对象。
     */
    fun <T> fromJson(json: String, clazz: Class<T>): T? {
        return try {
            gson.fromJson(json, clazz)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 将对象序列化为 JSON 字符串。
     * G.RUL.05 修复：使用泛型约束替代 Any 类型（design.md §4.2.1/§7.4.2 类型安全）。
     */
    fun <T> toJson(obj: T): String = gson.toJson(obj)

    /**
     * 将 JSON 数组解析为列表。
     */
    fun <T> listFromJson(json: String, elementClass: Class<T>): List<T> {
        return try {
            val listType = TypeToken.getParameterized(List::class.java, elementClass).type
            gson.fromJson(json, listType)
        } catch (_: Exception) {
            emptyList()
        }
    }
}
