package com.payclip.blaze.pinpad.sdk.ui.launcher.resolver

import android.content.ComponentName
import com.payclip.blaze.pinpad.sdk.BuildConfig

internal object ClipApps {
    const val PINPAD_BASE_PACKAGE = "com.payclip.blaze.pinpad"
    const val SMARTPOS_BASE_PACKAGE = "com.payclip.blaze.smartpos"
    const val BLAZE_BASE_PACKAGE = "com.payclip.clip"

    val PINPAD_PACKAGE = PINPAD_BASE_PACKAGE + BuildConfig.CLIP_APP_SUFFIX
    val SMARTPOS_PACKAGE = SMARTPOS_BASE_PACKAGE + BuildConfig.CLIP_APP_SUFFIX
    val BLAZE_PACKAGE = BLAZE_BASE_PACKAGE + BuildConfig.BLAZE_APP_SUFFIX

    // La entry activity se queda con el namespace de PinPad aunque el applicationId lleve sufijo.
    val PINPAD_ENTRY = ComponentName(PINPAD_PACKAGE, "$PINPAD_BASE_PACKAGE.shared.ui.MainActivity")

    // SHA-256 del certificado de cada app. Solo se validan las que tienen entrada, y la lista de cada una
    // tiene que incluir todos sus certificados: si falta uno, esa app deja de poder cobrar.
    val TRUSTED_CERTIFICATES: Map<String, Set<String>> = mapOf(
        PINPAD_BASE_PACKAGE to setOf(
            "961f61d0e3998c3e190383f81cc12a4f8731122c61cb773efb9019a4414c1a8f",
            "007b88bb750bad453a42ce6d69a89765fe5de282eb217f1f4e71259f1ab2b644",
            "fd0b760178a9c396c8db613dd30e70a3deeae50658e183edb9fa95aaa5830543",
            "98334964dbaefa3797efb815bcc3d45be2ca98188c1cbc16274033f24ce53f90"
        ),
        BLAZE_BASE_PACKAGE to setOf(
            "fb0ae134fe0eb50a6faa0861f7f427ba5ee4fa4b5ad1ee7ce893f70b76965419", // firma actual
            "e88db42ee817b9b1badf7c82fcf38d50ae2f6f5964ff75e683f4399175590150" // firma nueva
        )
    )

    // El orden es el del selector cuando hay más de una instalada.
    val ALLOWED_PACKAGES = listOf(PINPAD_PACKAGE, SMARTPOS_PACKAGE, BLAZE_PACKAGE)
}
