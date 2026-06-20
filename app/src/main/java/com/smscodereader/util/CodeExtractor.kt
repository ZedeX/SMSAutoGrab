package com.smscodereader.util

import android.util.Log

/**
 * Verification code extraction engine.
 * Supports Chinese + English SMS, numeric + alphanumeric codes (4-8 chars),
 * bank and carrier formats.
 */
object CodeExtractor {

    private const val TAG = "CodeExtractor"

    // Common verification code patterns, ordered by specificity
    private val PATTERNS = listOf(
        // Chinese patterns
        Regex("""(?:验证码|校验码|确认码|动态码|安全码|授权码|登录码|注册码|识别码|交易码)[：:\s]*(\d{4,8})"""),
        Regex("""(\d{4,8})\s*(?:是您的|为您的|为您|是你的|为你的)(?:验证码|校验码|确认码|动态码|安全码|授权码|登录码|注册码)"""),
        Regex("""(?:验证码|校验码|确认码|动态码|安全码|授权码|登录码|注册码)[为是：:\s]*(\d{4,8})"""),
        Regex("""(?:您|你)(?:的)?(?:验证码|校验码|确认码|动态码|安全码|授权码|登录码|注册码)[为是：:\s]*(\d{4,8})"""),
        Regex("""(?:code|Code|CODE)[：:\s]*(\d{4,8})"""),
        Regex("""(?:verification|confirm|security|auth|login|register)\s*code[：:\s]*(\d{4,8})""", RegexOption.IGNORE_CASE),
        Regex("""(?:your|Your)\s+(?:verification|confirm|security|auth|login|register)\s+code\s+is[：:\s]*(\d{4,8})""", RegexOption.IGNORE_CASE),

        // Bank patterns - often use "动态密码" or "交易码"
        Regex("""(?:动态密码|交易密码|支付密码|安全密码)[：:\s]*(\d{4,8})"""),
        Regex("""(?:尾号\d{4})(?:的)?(?:动态密码|验证码|交易码)[：:\s]*(\d{4,8})"""),

        // Carrier patterns
        Regex("""(?:短信|消息)(?:验证)?码[：:\s]*(\d{4,8})"""),

        // Alphanumeric codes (e.g., ABC123)
        Regex("""(?:验证码|校验码|确认码|code|Code|CODE)[：:\s]*([A-Za-z0-9]{4,8})"""),

        // Generic fallback: standalone code after keyword
        Regex("""(?:码|code|Code|CODE)[：:\s]*(\d{4,8})"""),

        // Last resort: find a 4-8 digit number that looks like a code
        Regex("""(?<!\d)(\d{4,8})(?!\d)""")
    )

    // Keywords that indicate the SMS contains a verification code
    private val CODE_KEYWORDS = listOf(
        "验证码", "校验码", "确认码", "动态码", "安全码", "授权码", "登录码", "注册码",
        "识别码", "交易码", "动态密码", "交易密码", "支付密码",
        "code", "Code", "CODE", "verification", "confirm", "security", "auth"
    )

    /**
     * Extract verification code from SMS body.
     * @param body SMS text content
     * @return extracted code, or null if not found
     */
    fun extractCode(body: String): String? {
        if (!isLikelyCodeMessage(body)) {
            Log.d(TAG, "SMS does not appear to be a verification code message")
            return null
        }

        for ((index, pattern) in PATTERNS.withIndex()) {
            val match = pattern.find(body)
            if (match != null) {
                val code = match.groupValues[1]
                // Validate: must be primarily numeric or alphanumeric, 4-8 chars
                if (isValidCode(code)) {
                    Log.d(TAG, "Extracted code '$code' using pattern #$index")
                    return code
                }
            }
        }

        Log.d(TAG, "No verification code found in SMS")
        return null
    }

    /**
     * Check if SMS body likely contains a verification code.
     */
    private fun isLikelyCodeMessage(body: String): Boolean {
        return CODE_KEYWORDS.any { keyword -> body.contains(keyword, ignoreCase = true) }
    }

    /**
     * Validate that the extracted string looks like a valid code.
     */
    private fun isValidCode(code: String): Boolean {
        if (code.length !in 4..8) return false
        // Must contain at least one digit
        if (code.none { it.isDigit() }) return false
        // If alphanumeric, must have at least as many digits as letters
        val digitCount = code.count { it.isDigit() }
        val letterCount = code.count { it.isLetter() }
        return digitCount >= letterCount
    }
}
