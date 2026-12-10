package com.bluntsolutions.isitvegan.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluntsolutions.isitvegan.data.OpenFoodFactsRepository
import com.bluntsolutions.isitvegan.data.Product
import com.bluntsolutions.isitvegan.data.ProductFetchResult
import kotlinx.coroutines.launch

sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(val product: Product, val barcode: String) : UiState
    data class Error(val message: String) : UiState
}

enum class VeganStatus {
    VEGAN,
    NOT_VEGAN,
    MAYBE_VEGAN,
    ALL_INGREDIENTS_LISTED_VEGAN,
    NOT_VEGAN_INFERRED,
    UNKNOWN
}

fun parseVeganStatus(tags: List<String>?): VeganStatus {
    if (tags == null) return VeganStatus.UNKNOWN
    return when {
        tags.contains("en:maybe-vegan") -> VeganStatus.MAYBE_VEGAN
        tags.contains("en:vegan") -> VeganStatus.VEGAN
        tags.contains("en:non-vegan") -> VeganStatus.NOT_VEGAN
        else -> VeganStatus.UNKNOWN
    }
}

fun hasNonVeganIngredients(text: String): Boolean {
    val lower = text.lowercase()
    val sanitized = lower
        .replace("coconut milk", "plant_milk")
        .replace("almond milk", "plant_milk")
        .replace("soy milk", "plant_milk")
        .replace("oat milk", "plant_milk")
        .replace("rice milk", "plant_milk")
        .replace("cashew milk", "plant_milk")
        .replace("hemp milk", "plant_milk")
        .replace("pea milk", "plant_milk")
        .replace("macadamia milk", "plant_milk")
        .replace("hazelnut milk", "plant_milk")
        .replace("cocoa butter", "plant_butter")
        .replace("shea butter", "plant_butter")
        .replace("mango butter", "plant_butter")
        .replace("almond butter", "plant_butter")
        .replace("peanut butter", "plant_butter")
        .replace("cashew butter", "plant_butter")
        .replace("walnut butter", "plant_butter")
        .replace("sunflower seed butter", "plant_butter")
        .replace("pumpkin seed butter", "plant_butter")
        .replace("vegan cheese", "plant_cheese")
        .replace("vegan butter", "plant_butter")
        .replace("vegan cream", "plant_cream")
        .replace("eggplant", "solanum_melongena")
        .replace("aubergine", "solanum_melongena")

    val nonVeganKeywords = listOf(
        "milk", "cream", "butter", "cheese", "whey", "casein", "lactose", "ghee",
        "buttermilk", "yogurt", "curd", "caseinate", "lactoserum", "milkfat", "milk powder",
        "egg", "albumin", "albumen", "ovalbumin", "lysozyme", "mayonnaise",
        "honey", "beeswax", "royal jelly", "propolis",
        "gelatin", "collagen", "isinglass", "bone char",
        "meat", "beef", "pork", "chicken", "turkey", "lamb", "veal", "duck",
        "venison", "bison", "rabbit", "sausage", "bacon", "ham", "pepperoni", "salami", "steak",
        "fish", "shrimp", "crab", "lobster", "clam", "mussel", "oyster", "scallop",
        "anchovy", "salmon", "tuna", "cod", "sardine", "caviar", "squid", "octopus", "seafood",
        "lard", "tallow", "suet", "animal fat", "poultry fat", "duck fat", "goose fat",
        "shellac", "carmine", "cochineal",
        "rennet", "pepsin"
    )

    return nonVeganKeywords.any { keyword ->
        val regex = "\\b$keyword\\b".toRegex()
        regex.containsMatchIn(sanitized)
    }
}

fun determineVeganStatus(tags: List<String>?, ingredientsText: String?): VeganStatus {
    val official = parseVeganStatus(tags)
    if (official == VeganStatus.VEGAN || official == VeganStatus.NOT_VEGAN) {
        return official
    }
    if (official == VeganStatus.MAYBE_VEGAN) {
        if (ingredientsText.isNullOrBlank()) {
            return VeganStatus.MAYBE_VEGAN
        }
        return if (hasNonVeganIngredients(ingredientsText)) {
            VeganStatus.NOT_VEGAN_INFERRED
        } else {
            VeganStatus.ALL_INGREDIENTS_LISTED_VEGAN
        }
    }
    if (ingredientsText.isNullOrBlank()) {
        return VeganStatus.UNKNOWN
    }
    return if (hasNonVeganIngredients(ingredientsText)) {
        VeganStatus.NOT_VEGAN_INFERRED
    } else {
        VeganStatus.ALL_INGREDIENTS_LISTED_VEGAN
    }
}

class MainViewModel : ViewModel() {
    private val repository = OpenFoodFactsRepository()

    var uiState by mutableStateOf<UiState>(UiState.Idle)
        private set

    var manualBarcode by mutableStateOf("")

    fun fetchProduct(barcode: String, format: String? = null) {
        if (barcode.isBlank()) {
            uiState = UiState.Error("Barcode cannot be empty")
            return
        }
        uiState = UiState.Loading
        viewModelScope.launch {
            val result = repository.getProduct(barcode, format)
            uiState = when (result) {
                is ProductFetchResult.Success -> {
                    UiState.Success(result.product, barcode)
                }
                is ProductFetchResult.ProductNotFound -> {
                    UiState.Error(result.message)
                }
                is ProductFetchResult.NetworkError -> {
                    UiState.Error(result.message)
                }
                is ProductFetchResult.ParseError -> {
                    UiState.Error(result.message)
                }
                is ProductFetchResult.Unknown -> {
                    UiState.Error(result.message)
                }
            }
        }
    }

    fun resetState() {
        uiState = UiState.Idle
        manualBarcode = ""
    }
}
