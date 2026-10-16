package com.example.kirvana.navigation

import android.net.Uri
import com.example.kirvana.data.auth.OtpChannel

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val TOUR = "tour"

    const val AUTH_GRAPH = "auth"
    const val CREATE_ACCOUNT = "create_account"
    const val LOGIN = "login"
    const val EMAIL_SIGNUP = "email_signup"
    const val PHONE = "phone"
    const val OTP = "otp/{channel}"
    fun otp(channel: OtpChannel) = "otp/${channel.name}"
    const val FORGOT_PASSWORD = "forgot_password?email={email}"
    fun forgotPassword(email: String = "") = "forgot_password?email=${Uri.encode(email)}"
    const val CHECK_EMAIL = "check_email/{email}"
    fun checkEmail(email: String) = "check_email/${Uri.encode(email)}"

    const val PROFILE = "profile"

    const val LOCATION = "location"
    const val CONSENT = "consent"
    const val CONSENT_DETAIL = "consent_detail/{item}"
    /** [item] ∈ "hipaa" | "tips" | "research" */
    fun consentDetail(item: String) = "consent_detail/$item"
    const val NOTIFICATIONS = "notifications"
    const val ALL_SET = "all_set"

    const val HOME = "home"
    const val CHECK = "check"
    const val LEARN = "learn"
    const val ACCOUNT = "account"

    const val ARTICLE = "article/{id}"
    fun article(id: String) = "article/$id"
    const val VIDEO = "video/{id}"
    fun video(id: String) = "video/$id"
    const val GALLERY = "gallery/{id}"
    fun gallery(id: String) = "gallery/$id"
}
