package com.myxoz.life.lifecore.ldc

import android.content.Context

class PhoneNumberParser(
    val mobileCountryCodes: LargeDataCache.LDCStore<String, String>,
    val carrierMap: LargeDataCache.LDCStore<String, String>,
    val vorwahlMap: LargeDataCache.LDCStore<String, String>,
    val context: Context
) {
    suspend fun getPhoneInfo(number: String): String? {
        val sanitizedNumber = number.replace("[^0-9]".toRegex(), "")
        return buildString {
            if(sanitizedNumber.startsWith("0") || sanitizedNumber.startsWith("49")) {
                append(mobileCountryCodes.getContent(context)["49"]+" · ")
                val trimN = if (sanitizedNumber.startsWith("0")) 1 else 2
                val withoutCountry = sanitizedNumber.substring(trimN)
                carrierStart(withoutCountry)?.let {
                    append(it)
                    return@buildString
                }
                vorwahlStart(withoutCountry)?.let {
                    append(it)
                    return@buildString
                }
                return null
            } else {
                mobileMapStart(sanitizedNumber)?.let {
                    append(it)
                    return@buildString
                }
                return null
            }
        }
    }
    private suspend fun carrierStart(withoutCountry: String): String? =
        carrierMap.getContent(context).firstNotNullOfOrNull {
            if(withoutCountry.startsWith(it.value)) it.value else null
        }

    private suspend fun vorwahlStart(withoutCountry: String): String? =
        vorwahlMap.getContent(context).firstNotNullOfOrNull {
            if(withoutCountry.startsWith(it.value)) it.value else null
        }

    private suspend fun mobileMapStart(sanitizedNumber: String): String? =
        mobileCountryCodes.getContent(context).firstNotNullOfOrNull {
            if(sanitizedNumber.startsWith(it.value)) it.value else null
        }

    suspend fun formatPhoneNumber(number: String): String {
        val endNumber = number.replace("[^0-9]".toRegex(), "") + "               "
        if(endNumber.startsWith("0") || endNumber.startsWith("49")) {
            val trimN = if(endNumber.startsWith("0")) 1 else 2
            val withoutCountry = endNumber.substring(trimN)
            carrierStart(withoutCountry)?.let {
                return "+49 $it ${withoutCountry.substring(it.length).trim()}"
            }
            vorwahlStart(withoutCountry)?.let {
                return "+49 $it ${withoutCountry.substring(it.length).trim()}"
            }
            return "+49 $withoutCountry".trim() // Do not format if not mobile nor festnetz
        }
        mobileMapStart(endNumber)?.let {
            return "+$it ${endNumber.substring(it.length)}".trim()
        }
        return number // If everything fails, just return
    }
}