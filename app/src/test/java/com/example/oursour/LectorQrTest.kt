package com.example.oursour

import com.example.oursour.model.leerCodigoProducto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LectorQrTest {

    @Test
    fun qrDeOurSourDevuelveElIdDelProducto() {
        assertEquals(5L, leerCodigoProducto("oursour:producto:5"))
    }

    @Test
    fun qrDeOtraAppDevuelveNull() {
        assertNull(leerCodigoProducto("https://www.google.com"))
    }

    @Test
    fun qrConPrefijoPeroSinNumeroDevuelveNull() {
        assertNull(leerCodigoProducto("oursour:producto:abc"))
    }
}
