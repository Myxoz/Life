package com.myxoz.life.lifecore.ldc

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LargeDataCache {
    // From https://www.bundesbank.de/de/aufgaben/unbarer-zahlungsverkehr/serviceangebot/bankleitzahlen/download-bankleitzahlen-602592
    val bankMap = LDCStore("blz.csv") {
        val split = it.split(";")
        split[0].trim('"') to Bank(
            split[2].trim('"'),
            split[3].trim('"'),
            split[4].trim('"'),
            split[7].trim('"')
        )
    }

    // From https://www.bundesnetzagentur.de/DE/Fachthemen/Telekommunikation/Nummerierung/ONRufnr/Einteilung_ONB/start.html?r=1
    val vorwahlMap = LDCStore("vorwahlen.csv") {
        val split = it.split(";")
        split[0] to LandlinePrefix(split[0], split[1])
    }

    // From https://www.bundesnetzagentur.de/DE/Fachthemen/Telekommunikation/Nummerierung/MobileDienste/zugeteilteRNB/start.html
    val carrierMap = LDCStore("cariermap.csv") {
        it.substringBefore(";") to CarrierInformation(it.substringBefore(";"), it.substringAfter(";"))
    }

    // From https://www.itu.int/dms_pub/itu-t/opb/sp/T-SP-E.164B-2012-PDF-E.pdf
    val mobileCountryCodes = LDCStore("country_codes.csv") {
        it.substringAfterLast(";") to MobileCountryCode(it.substringAfterLast(";"), it.substringBeforeLast(";"))
    }
    class LDCStore<K, T>(private val filename: String, private val mapLine: (String) -> Pair<K, T>) {
        @Volatile
        private var resolved: Map<K, T>? = null
        private val mutex = Mutex()
        suspend fun get(context: Context, key: K) = getContent(context)[key]
        suspend fun getContent(context: Context): Map<K, T> {
            resolved?.let { return it }

            return mutex.withLock {
                resolved?.let { return@withLock it }

                withContext(Dispatchers.IO) {
                    val map = buildMap {
                        context.assets.open(filename).bufferedReader().useLines { lines ->
                            lines.forEach { line ->
                                val (key, value) = mapLine(line)
                                put(key, value)
                            }
                        }
                    }

                    resolved = map
                    map
                }
            }
        }
    }
}