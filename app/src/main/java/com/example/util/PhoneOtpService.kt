package com.example.util

import java.security.SecureRandom

data class OtpChallenge(
    val fullPhoneNumber: String,
    val demoCode: String,
    val expiresAtMillis: Long,
    val isDemoMode: Boolean = true
)

interface PhoneOtpService {
    fun requestOtp(fullPhoneNumber: String): OtpChallenge
    fun verifyOtp(challenge: OtpChallenge, enteredCode: String): Boolean
}

/**
 * Local demo OTP verifier used when no live SMS backend (Firebase Phone Auth / Twilio) is attached.
 * Uses SecureRandom to produce a 6-digit code displayed transparently inside the app.
 * Replace this implementation with a real SMS provider once configured.
 */
class LocalDemoOtpService : PhoneOtpService {
    private val random = SecureRandom()

    override fun requestOtp(fullPhoneNumber: String): OtpChallenge {
        val codeInt = 100000 + random.nextInt(900000)
        return OtpChallenge(
            fullPhoneNumber = fullPhoneNumber,
            demoCode = codeInt.toString(),
            expiresAtMillis = System.currentTimeMillis() + OTP_TTL_MILLIS,
            isDemoMode = true
        )
    }

    override fun verifyOtp(challenge: OtpChallenge, enteredCode: String): Boolean {
        if (System.currentTimeMillis() > challenge.expiresAtMillis) return false
        return challenge.demoCode == enteredCode.trim()
    }

    companion object {
        private const val OTP_TTL_MILLIS = 5 * 60 * 1000L
    }
}
