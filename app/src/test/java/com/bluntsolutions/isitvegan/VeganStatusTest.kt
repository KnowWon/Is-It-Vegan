package com.bluntsolutions.isitvegan

import com.bluntsolutions.isitvegan.viewmodel.VeganStatus
import com.bluntsolutions.isitvegan.viewmodel.determineVeganStatus
import com.bluntsolutions.isitvegan.viewmodel.hasNonVeganIngredients
import com.bluntsolutions.isitvegan.viewmodel.parseVeganStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeganStatusTest {

    @Test
    fun testParseMaybeVegan() {
        val tags = listOf("en:maybe-vegan", "en:uncertain-ingredients")
        assertEquals(VeganStatus.MAYBE_VEGAN, parseVeganStatus(tags))
    }

    @Test
    fun testParseVegan() {
        val tags = listOf("en:vegan", "en:palm-oil-free")
        assertEquals(VeganStatus.VEGAN, parseVeganStatus(tags))
    }

    @Test
    fun testParseNotVegan() {
        val tags = listOf("en:non-vegan", "en:milk")
        assertEquals(VeganStatus.NOT_VEGAN, parseVeganStatus(tags))
    }

    @Test
    fun testParseUnknownOrMissing() {
        assertEquals(VeganStatus.UNKNOWN, parseVeganStatus(null))
        assertEquals(VeganStatus.UNKNOWN, parseVeganStatus(emptyList()))
        assertEquals(VeganStatus.UNKNOWN, parseVeganStatus(listOf("en:vegan-status-unknown")))
        assertEquals(VeganStatus.UNKNOWN, parseVeganStatus(listOf("en:unknown-tag")))
    }

    @Test
    fun testPrecedenceMaybeVeganOverVegan() {
        val tags = listOf("en:vegan", "en:maybe-vegan")
        assertEquals(VeganStatus.MAYBE_VEGAN, parseVeganStatus(tags))
    }

    @Test
    fun testPrecedenceVeganOverNonVegan() {
        val tags = listOf("en:non-vegan", "en:vegan")
        assertEquals(VeganStatus.VEGAN, parseVeganStatus(tags))
    }

    @Test
    fun testPrecedenceMaybeVeganOverNonVegan() {
        val tags = listOf("en:non-vegan", "en:maybe-vegan")
        assertEquals(VeganStatus.MAYBE_VEGAN, parseVeganStatus(tags))
    }

    @Test
    fun testHasNonVeganIngredientsDetection() {
        assertFalse(hasNonVeganIngredients("Water, sugar, salt, wheat flour"))
        assertFalse(hasNonVeganIngredients("Organic coconut milk, cocoa butter, organic agave"))
        assertFalse(hasNonVeganIngredients("Eggplant, olive oil, garlic, salt"))

        assertTrue(hasNonVeganIngredients("Sugar, water, whole milk powder"))
        assertTrue(hasNonVeganIngredients("BUTTER, salt, flour"))
        assertTrue(hasNonVeganIngredients("Corn syrup, honey, gelatin"))
        assertTrue(hasNonVeganIngredients("Beef extract, salt, spices"))
    }

    @Test
    fun testDetermineVeganStatusOfficialTakesPrecedence() {
        val tags = listOf("en:vegan")
        val ingredients = "Contains milk and honey"
        assertEquals(VeganStatus.VEGAN, determineVeganStatus(tags, ingredients))
    }

    @Test
    fun testDetermineVeganStatusFallbackAllIngredientsListedVegan() {
        val tags = emptyList<String>()
        val ingredients = "Water, organic cane sugar, organic lemon juice concentrate"
        assertEquals(VeganStatus.ALL_INGREDIENTS_LISTED_VEGAN, determineVeganStatus(tags, ingredients))
        assertEquals(VeganStatus.ALL_INGREDIENTS_LISTED_VEGAN, determineVeganStatus(null, ingredients))
    }

    @Test
    fun testDetermineVeganStatusFallbackNotVeganInferred() {
        val tags = listOf("en:vegan-status-unknown")
        val ingredients = "Water, sugar, whey protein isolate, lecithin"
        assertEquals(VeganStatus.NOT_VEGAN_INFERRED, determineVeganStatus(tags, ingredients))
    }

    @Test
    fun testDetermineVeganStatusUnknownWhenMissingIngredients() {
        assertEquals(VeganStatus.UNKNOWN, determineVeganStatus(null, null))
        assertEquals(VeganStatus.UNKNOWN, determineVeganStatus(emptyList(), ""))
        assertEquals(VeganStatus.UNKNOWN, determineVeganStatus(listOf("en:unknown"), "   "))
    }

    @Test
    fun testDetermineVeganStatusMaybeVeganUpgradedToAllIngredientsListedVegan() {
        val tags = listOf("en:maybe-vegan")
        val ingredients = "Water, organic sugar, sea salt"
        assertEquals(VeganStatus.ALL_INGREDIENTS_LISTED_VEGAN, determineVeganStatus(tags, ingredients))
    }

    @Test
    fun testDetermineVeganStatusMaybeVeganInferredNotVegan() {
        val tags = listOf("en:maybe-vegan")
        val ingredients = "Water, sugar, whole milk powder"
        assertEquals(VeganStatus.NOT_VEGAN_INFERRED, determineVeganStatus(tags, ingredients))
    }

    @Test
    fun testDetermineVeganStatusMaybeVeganMissingIngredientsStaysMaybeVegan() {
        val tags = listOf("en:maybe-vegan")
        assertEquals(VeganStatus.MAYBE_VEGAN, determineVeganStatus(tags, null))
        assertEquals(VeganStatus.MAYBE_VEGAN, determineVeganStatus(tags, ""))
        assertEquals(VeganStatus.MAYBE_VEGAN, determineVeganStatus(tags, "   "))
    }
}
