package com.bluntsolutions.isitvegan.data

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed interface ProductFetchResult {
    data class Success(val product: Product) : ProductFetchResult
    data class ProductNotFound(val message: String = "Product not found in Open Food Facts. It may not be registered yet.") : ProductFetchResult
    data class NetworkError(val message: String, val cause: Throwable? = null) : ProductFetchResult
    data class ParseError(val message: String, val cause: Throwable? = null) : ProductFetchResult
    data class Unknown(val message: String = "Unknown error occurred", val cause: Throwable? = null) : ProductFetchResult
}

fun normalizeBarcode(barcode: String?, format: String? = null): String {
    if (barcode.isNullOrBlank()) return ""
    val trimmed = barcode.trim()
    // Handle UPC-A (12 digits) -> EAN-13 (13 digits with leading '0')
    if ((format == "UPC_A" || trimmed.length == 12) && trimmed.length == 12 && trimmed.all { it.isDigit() }) {
        return "0$trimmed"
    }
    return trimmed
}

class OpenFoodFactsRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    suspend fun getProduct(barcode: String, format: String? = null): ProductFetchResult = withContext(Dispatchers.IO) {
        val normalized = normalizeBarcode(barcode, format)
        if (normalized.isBlank()) {
            return@withContext ProductFetchResult.ProductNotFound("Barcode cannot be empty")
        }

        val primaryResult = fetchProductForNormalized(normalized)
        if (primaryResult is ProductFetchResult.Success) {
            return@withContext primaryResult
        }

        // Fallback: Try alternative padding (12-digit vs 13-digit with leading zero)
        val fallbackBarcode = if (normalized.length == 13 && normalized.startsWith('0')) {
            normalized.substring(1)
        } else if (normalized.length == 12 && normalized.all { it.isDigit() }) {
            "0$normalized"
        } else {
            null
        }

        if (fallbackBarcode != null) {
            val fallbackResult = fetchProductForNormalized(fallbackBarcode)
            if (fallbackResult is ProductFetchResult.Success) {
                return@withContext fallbackResult
            }
        }

        return@withContext primaryResult
    }

    private fun fetchProductForNormalized(barcode: String): ProductFetchResult {
        try {
            val url = "https://world.openfoodfacts.org/api/v2/product/$barcode?fields=product_name,image_front_url,ingredients_text,ingredients_analysis_tags,nutriscore_grade,nova_group"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "IsItVeganAndroidApp - Android - Version 1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return ProductFetchResult.ProductNotFound(
                        "Product not found in Open Food Facts. It may not be registered yet."
                    )
                }
                if (!response.isSuccessful) {
                    return ProductFetchResult.NetworkError(
                        "Network error: ${response.code}. Please check your connection."
                    )
                }
                val bodyString = response.body?.string()
                    ?: return ProductFetchResult.ParseError("Empty response body from server")

                val productResponse = try {
                    gson.fromJson(bodyString, ProductResponse::class.java)
                } catch (e: Exception) {
                    return ProductFetchResult.ParseError("Error parsing product data", e)
                }

                if (productResponse.status == 1 && productResponse.product != null) {
                    return ProductFetchResult.Success(productResponse.product)
                } else {
                    return ProductFetchResult.ProductNotFound(
                        "Product not found in Open Food Facts. It may not be registered yet."
                    )
                }
            }
        } catch (e: UnknownHostException) {
            Log.e("OpenFoodFactsRepo", "Network connection error", e)
            return ProductFetchResult.NetworkError("Network connection error. Please check your internet connection.", e)
        } catch (e: ConnectException) {
            Log.e("OpenFoodFactsRepo", "Network connection error", e)
            return ProductFetchResult.NetworkError("Network connection error. Please check your internet connection.", e)
        } catch (e: SocketTimeoutException) {
            Log.e("OpenFoodFactsRepo", "Network connection error", e)
            return ProductFetchResult.NetworkError("Network connection error. Please check your internet connection.", e)
        } catch (e: IOException) {
            Log.e("OpenFoodFactsRepo", "Network I/O error", e)
            return ProductFetchResult.NetworkError("Network error occurred. Please check your connection.", e)
        } catch (e: JsonParseException) {
            Log.e("OpenFoodFactsRepo", "JSON parsing error", e)
            return ProductFetchResult.ParseError("Error parsing product data", e)
        } catch (e: Exception) {
            Log.e("OpenFoodFactsRepo", "Error fetching product", e)
            return ProductFetchResult.Unknown(e.localizedMessage ?: "Product not found in Open Food Facts. It may not be registered yet.", e)
        }
    }
}
