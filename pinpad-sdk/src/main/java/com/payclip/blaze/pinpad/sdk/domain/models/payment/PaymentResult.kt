package com.payclip.blaze.pinpad.sdk.domain.models.payment

import androidx.annotation.Keep

@Keep
data class PaymentResult(
    val reference: String,
    val status: String,
    val amount: String,
    val tipAmount: String? = null,
    val receiptNumber: String? = null,
    /**
     * True when the PinPad application had an active session of a DIFFERENT account and it was
     * replaced by the credentials provided through `setLoginCredentials` before processing the
     * payment. False when there was no session, the session already belonged to the provided
     * account, or no credentials were provided.
     */
    val wasSessionReplaced: Boolean = false,
    /**
     * Id of the order in the Clip Pinpad API. Use it from your server to confirm the payment
     * (`GET /f2f/pinpad/v1/payment?pinpadRequestId={id}`). Null when the order was not created or
     * the installed Clip app does not send it yet.
     */
    val pinpadRequestId: String? = null
) {
    /** Keeps the previous constructor in the bytecode for libraries built against older SDKs. */
    @Deprecated("Binary compatibility only", level = DeprecationLevel.HIDDEN)
    constructor(
        reference: String,
        status: String,
        amount: String,
        tipAmount: String? = null,
        receiptNumber: String? = null,
        wasSessionReplaced: Boolean = false
    ) : this(reference, status, amount, tipAmount, receiptNumber, wasSessionReplaced, null)
}
