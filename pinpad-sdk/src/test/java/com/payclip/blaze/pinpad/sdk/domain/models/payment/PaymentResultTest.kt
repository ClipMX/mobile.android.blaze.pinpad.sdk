package com.payclip.blaze.pinpad.sdk.domain.models.payment

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentResultTest {

    @Test
    fun `el id de la orden viaja en el JSON`() {
        val result = PaymentResult("REF", "approved", "10.00", pinpadRequestId = "pinpad-1")

        assertEquals(result, Gson().fromJson(Gson().toJson(result), PaymentResult::class.java))
    }

    @Test
    fun `la respuesta de una app de Clip anterior se lee sin id`() {
        val json = """{"reference":"REF","status":"approved","amount":"10.00","wasSessionReplaced":false}"""

        assertNull(Gson().fromJson(json, PaymentResult::class.java).pinpadRequestId)
    }

    @Test
    fun `se conserva el constructor con el que se compilaron las librerias anteriores`() {
        val string = String::class.java
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")

        PaymentResult::class.java.getDeclaredConstructor(
            string, string, string, string, string,
            Boolean::class.javaPrimitiveType, Int::class.javaPrimitiveType, marker
        )
    }

    @Test
    fun `se conserva el copy anterior y no pierde el id de la orden`() {
        val string = String::class.java
        val copy = PaymentResult::class.java.getDeclaredMethod(
            "copy", string, string, string, string, string, Boolean::class.javaPrimitiveType
        )
        val result = PaymentResult("REF", "approved", "10.00", pinpadRequestId = "pinpad-1")

        assertEquals(result.copy(amount = "20.00"), copy.invoke(result, "REF", "approved", "20.00", null, null, false))
    }
}
