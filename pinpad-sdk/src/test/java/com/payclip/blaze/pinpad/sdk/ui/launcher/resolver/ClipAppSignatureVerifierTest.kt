package com.payclip.blaze.pinpad.sdk.ui.launcher.resolver

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import io.mockk.every
import io.mockk.mockk
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipAppSignatureVerifierTest {

    private val packageManager = mockk<PackageManager>()
    private val clipCert = "clip".toByteArray()
    private val otherCert = "otra".toByteArray()
    private val clipHash = MessageDigest.getInstance("SHA-256").digest(clipCert)
    private val trusted = mapOf(BLAZE to setOf(clipHash.joinToString("") { "%02x".format(it) }))

    @Test
    fun `desde Android 9 acepta el certificado de Clip y rechaza otro`() {
        val verifier = ClipAppSignatureVerifier(packageManager, trusted, sdkInt = 28)

        every { packageManager.hasSigningCertificate(BLAZE, match { it.contentEquals(clipHash) }, any()) } returns true
        assertTrue(verifier.isTrusted(BLAZE))

        every { packageManager.hasSigningCertificate(BLAZE, any(), any()) } returns false
        assertFalse(verifier.isTrusted(BLAZE))
    }

    @Test
    fun `antes de Android 9 exige que todas las firmas sean de Clip`() {
        val verifier = ClipAppSignatureVerifier(packageManager, trusted, sdkInt = 27)

        givenSignatures(clipCert)
        assertTrue(verifier.isTrusted(BLAZE))

        givenSignatures(otherCert)
        assertFalse(verifier.isTrusted(BLAZE))

        givenSignatures(clipCert, otherCert)
        assertFalse(verifier.isTrusted(BLAZE))

        givenSignatures()
        assertFalse(verifier.isTrusted(BLAZE))
    }

    @Test
    fun `un package sin firmas registradas no se valida`() {
        assertTrue(ClipAppSignatureVerifier(packageManager, trusted).isTrusted("com.payclip.blaze.pinpad"))
    }

    @Test
    fun `Blaze se acepta con la firma actual y con la nueva`() {
        val verifier = ClipAppSignatureVerifier(packageManager, sdkInt = 28)

        listOf(CURRENT_CERT, NEW_CERT).forEach { cert ->
            every { packageManager.hasSigningCertificate(BLAZE, any(), any()) } answers {
                secondArg<ByteArray>().joinToString("") { "%02x".format(it) } == cert
            }
            assertTrue(cert, verifier.isTrusted(BLAZE))
        }
    }

    @Test
    fun `antes de Android 9 tambien acepta cualquiera de las firmas registradas`() {
        val hashes = listOf(clipCert, otherCert).map { cert ->
            MessageDigest.getInstance("SHA-256").digest(cert).joinToString("") { "%02x".format(it) }
        }
        val verifier = ClipAppSignatureVerifier(packageManager, mapOf(BLAZE to hashes.toSet()), sdkInt = 27)

        givenSignatures(clipCert)
        assertTrue(verifier.isTrusted(BLAZE))

        givenSignatures(otherCert)
        assertTrue(verifier.isTrusted(BLAZE))
    }

    @Test
    fun `los builds de prueba de Blaze no se validan y el de produccion si`() {
        every { packageManager.hasSigningCertificate(any<String>(), any(), any()) } returns false
        val verifier = ClipAppSignatureVerifier(packageManager, sdkInt = 28)

        assertTrue(verifier.isTrusted("$BLAZE.dev"))
        assertTrue(verifier.isTrusted("$BLAZE.testing"))
        assertFalse(verifier.isTrusted(BLAZE))
    }

    @Test
    fun `las firmas registradas son SHA-256 en hexadecimal en minusculas`() {
        val hashes = ClipApps.TRUSTED_CERTIFICATES.values.flatten()

        assertEquals(emptyList<String>(), hashes.filterNot { it.matches(Regex("[0-9a-f]{64}")) })
    }

    @Suppress("DEPRECATION")
    private fun givenSignatures(vararg certs: ByteArray) {
        val info = PackageInfo().apply {
            signatures = certs.map { cert -> mockk<Signature> { every { toByteArray() } returns cert } }.toTypedArray()
        }
        every { packageManager.getPackageInfo(BLAZE, any<Int>()) } returns info
    }

    private companion object {
        const val BLAZE = "com.payclip.clip"
        const val CURRENT_CERT = "fb0ae134fe0eb50a6faa0861f7f427ba5ee4fa4b5ad1ee7ce893f70b76965419"
        const val NEW_CERT = "e88db42ee817b9b1badf7c82fcf38d50ae2f6f5964ff75e683f4399175590150"
    }
}
