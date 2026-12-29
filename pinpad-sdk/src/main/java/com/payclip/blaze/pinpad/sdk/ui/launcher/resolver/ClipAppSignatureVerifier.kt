package com.payclip.blaze.pinpad.sdk.ui.launcher.resolver

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.pm.PackageManager
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.P
import java.security.MessageDigest

/**
 * Comprueba que la app que va a cobrar esté firmada por Clip, además de tener un package conocido.
 */
internal class ClipAppSignatureVerifier(
    private val packageManager: PackageManager,
    private val trustedCertificates: Map<String, Set<String>> = ClipApps.TRUSTED_CERTIFICATES,
    private val sdkInt: Int = SDK_INT
) {

    /** True si la firma es de Clip, o si el package no tiene firmas registradas. */
    fun isTrusted(packageName: String): Boolean {
        val trusted = trustedCertificates[packageName] ?: return true
        return try {
            if (sdkInt >= P) hasTrustedCertificate(packageName, trusted) else hasTrustedSignatures(packageName, trusted)
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    // Contempla la rotación de claves: también acepta un certificado anterior del historial de la app.
    @TargetApi(P)
    private fun hasTrustedCertificate(packageName: String, trusted: Set<String>): Boolean = trusted.any {
        packageManager.hasSigningCertificate(packageName, it.hexToBytes(), PackageManager.CERT_INPUT_SHA256)
    }

    // Tienen que ser todas de Clip: aceptar una sola permitiría sumar la de otro.
    @Suppress("DEPRECATION")
    @SuppressLint("PackageManagerGetSignatures")
    private fun hasTrustedSignatures(packageName: String, trusted: Set<String>): Boolean {
        val signatures = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures
        return !signatures.isNullOrEmpty() && signatures.all { it.toByteArray().sha256() in trusted }
    }

    private fun String.hexToBytes(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private fun ByteArray.sha256(): String =
        MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { "%02x".format(it) }
}
