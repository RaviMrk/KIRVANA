package com.example.kirvana.feature.auth

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain
import com.example.kirvana.navigation.finishAuth

fun NavGraphBuilder.authGraph(nav: NavHostController) {
    navigation(startDestination = Routes.CREATE_ACCOUNT, route = Routes.AUTH_GRAPH) {
        composable(Routes.CREATE_ACCOUNT) {
            StubScreen(
                "S-04 Create account",
                "Continue with Google" to { nav.finishAuth() },
                "Continue with Apple" to { nav.finishAuth() },
                "Continue with email" to { nav.navigate(Routes.EMAIL_SIGNUP) },
                "Continue with phone" to { nav.navigate(Routes.PHONE) },
                "Log in" to { nav.navigate(Routes.LOGIN) },
            )
        }
        composable(Routes.LOGIN) {
            StubScreen(
                "S-05 Log in",
                "Log in" to { nav.enterMain(MainTab.HOME) },
                "Forgot password?" to { nav.navigate(Routes.forgotPassword("")) },
                "Create account" to {
                    nav.navigate(Routes.CREATE_ACCOUNT) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
            )
        }
        composable(Routes.EMAIL_SIGNUP) {
            StubScreen(
                "S-06 Sign up with email",
                "Create account" to { nav.navigate(Routes.otp(OtpChannel.EMAIL)) },
            )
        }
        composable(Routes.PHONE) {
            StubScreen(
                "S-07 Phone number",
                "Send code" to { nav.navigate(Routes.otp(OtpChannel.SMS)) },
            )
        }
        composable(
            route = Routes.OTP,
            arguments = listOf(navArgument("channel") { type = NavType.StringType }),
        ) { entry ->
            val channel = entry.arguments?.getString("channel").orEmpty()
            StubScreen(
                "S-08 Verify code · $channel",
                "Continue" to { nav.finishAuth() },
                "Change number or email" to {
                    nav.popBackStack()
                    Unit
                },
            )
        }
        composable(
            route = Routes.FORGOT_PASSWORD,
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            val email = entry.arguments?.getString("email").orEmpty()
            StubScreen(
                "S-09a Forgot password",
                "Send" to { nav.navigate(Routes.checkEmail(email.ifBlank { "margaret.ellis@gmail.com" })) },
                "Back to log in" to {
                    nav.popBackStack(Routes.LOGIN, inclusive = false)
                    Unit
                },
            )
        }
        composable(
            route = Routes.CHECK_EMAIL,
            arguments = listOf(navArgument("email") { type = NavType.StringType }),
        ) { entry ->
            val email = entry.arguments?.getString("email").orEmpty()
            StubScreen(
                "S-09b Check your email · $email",
                "Back to log in" to {
                    nav.popBackStack(Routes.LOGIN, inclusive = false)
                    Unit
                },
            )
        }
    }
}
