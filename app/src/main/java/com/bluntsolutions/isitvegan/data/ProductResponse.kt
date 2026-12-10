package com.bluntsolutions.isitvegan.data

import com.google.gson.annotations.SerializedName

data class ProductResponse(
    @SerializedName("code") val code: String?,
    @SerializedName("status") val status: Int?,
    @SerializedName("status_verbose") val statusVerbose: String?,
    @SerializedName("product") val product: Product?
)

data class Product(
    @SerializedName("product_name") val productName: String?,
    @SerializedName("image_front_url") val imageFrontUrl: String?,
    @SerializedName("ingredients_text") val ingredientsText: String?,
    @SerializedName("ingredients_analysis_tags") val ingredientsAnalysisTags: List<String>?,
    @SerializedName("nutriscore_grade") val nutriscoreGrade: String?,
    @SerializedName("nova_group") val novaGroup: Int?
)
