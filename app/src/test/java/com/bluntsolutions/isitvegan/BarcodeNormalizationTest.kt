package com.bluntsolutions.isitvegan

import com.bluntsolutions.isitvegan.data.normalizeBarcode
import org.junit.Assert.assertEquals
import org.junit.Test

class BarcodeNormalizationTest {

    @Test
    fun testTrimWhitespace() {
        assertEquals("7622210449283", normalizeBarcode("  7622210449283  \n"))
    }

    @Test
    fun testUpc12ToEan13() {
        assertEquals("0762221044928", normalizeBarcode("762221044928"))
    }

    @Test
    fun testUpcAFormatConversion() {
        assertEquals("0762221044928", normalizeBarcode("762221044928", "UPC_A"))
    }

    @Test
    fun testEan13KeptAsIs() {
        assertEquals("7622210449283", normalizeBarcode("7622210449283", "EAN_13"))
    }

    @Test
    fun testNullOrBlank() {
        assertEquals("", normalizeBarcode(null))
        assertEquals("", normalizeBarcode("   "))
    }
}
