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
        assertTrue(ClipAppSignatureVerifier(packageManager, trusted).isTrusted("com.payclip.blaze.smartpos"))
    }

    @Test
    fun `PinPad se acepta con la firma de cada canal y rechaza otra`() {
        val verifier = ClipAppSignatureVerifier(packageManager, sdkInt = 28)

        listOf(ARGON_CERT, SODIUM_CERT, NITROGEN_CERT, PLAY_CERT).forEach { cert ->
            givenSigningCertificate(PINPAD, cert)
            assertTrue(cert, verifier.isTrusted(PINPAD))
        }

        // La release de Clip (la de Blaze) no vale para PinPad: en terminales va firmado por el fabricante.
        givenSigningCertificate(PINPAD, CURRENT_CERT)
        assertFalse(verifier.isTrusted(PINPAD))
    }

    private fun givenSigningCertificate(packageName: String, sha256: String) {
        every { packageManager.hasSigningCertificate(packageName, any(), any()) } answers {
            secondArg<ByteArray>().joinToString("") { "%02x".format(it) } == sha256
        }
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
        const val PINPAD = "com.payclip.blaze.pinpad"
        const val ARGON_CERT = "961f61d0e3998c3e190383f81cc12a4f8731122c61cb773efb9019a4414c1a8f"
        const val SODIUM_CERT = "007b88bb750bad453a42ce6d69a89765fe5de282eb217f1f4e71259f1ab2b644"
        const val NITROGEN_CERT = "fd0b760178a9c396c8db613dd30e70a3deeae50658e183edb9fa95aaa5830543"
        const val PLAY_CERT = "98334964dbaefa3797efb815bcc3d45be2ca98188c1cbc16274033f24ce53f90"
    }
}
