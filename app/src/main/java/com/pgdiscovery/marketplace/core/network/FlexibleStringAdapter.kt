package com.pgdiscovery.marketplace.core.network

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type

/**
 * Gson adapter that accepts JSON string, number, or boolean as [String],
 * and maps null / object / array (e.g. OpenAPI `{}` placeholders) to null.
 */
class FlexibleStringAdapter : JsonDeserializer<String?>, JsonSerializer<String?> {

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): String? {
        if (json == null || json.isJsonNull) return null
        if (!json.isJsonPrimitive) {
            if (json.isJsonObject) {
                val obj = json.asJsonObject
                for (key in listOf("name", "title", "label", "value", "cityName", "addressLine1")) {
                    val elem = obj.get(key)
                    if (elem != null && elem.isJsonPrimitive && elem.asJsonPrimitive.isString) {
                        return elem.asString
                    }
                }
            }
            return null
        }
        val primitive = json.asJsonPrimitive
        return when {
            primitive.isString -> primitive.asString
            primitive.isNumber -> primitive.asNumber.toString()
            primitive.isBoolean -> primitive.asBoolean.toString()
            else -> null
        }
    }

    override fun serialize(
        src: String?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?,
    ): JsonElement = if (src == null) JsonNull.INSTANCE else JsonPrimitive(src)
}
