package com.example.kirvana.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.enterMain
import com.example.kirvana.navigation.finishAuth

private const val TERMS_URL = "https://kirvana.example/terms"
private const val PRIVACY_URL = "https://kirvana.example/privacy"

fun NavGraphBuilder.authGraph(nav: NavHostController) {
    navigation(route = Routes.AUTH_GRAPH, startDestination = Routes.CREATE_ACCOUNT) {

        composable(Routes.CREATE_ACCOUNT) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            val uriHandler = LocalUriHandler.current
            CreateAccountScreen(
                socialLoading = state.socialLoading,
                onBack = { nav.popBackStack() },
                onGoogle = { vm.signInWith(SocialProvider.GOOGLE) },
                onApple = { vm.signInWith(SocialProvider.APPLE) },
                onEmail = { vm.clearPassword(); nav.navigate(Routes.EMAIL_SIGNUP) },
                onPhone = { nav.navigate(Routes.PHONE) },
                onLogIn = { vm.clearPassword(); nav.switchTo(Routes.LOGIN, Routes.CREATE_ACCOUNT) },
                onTerms = { uriHandler.openUri(TERMS_URL) },
                onPrivacy = { uriHandler.openUri(PRIVACY_URL) },
            )
        }

        composable(Routes.LOGIN) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            LoginScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onPasswordChange = vm::onPasswordChange,
                onForgotPassword = { nav.navigate(Routes.forgotPassword(state.email)) },
                onLogIn = vm::logIn,
                onGoogle = { vm.signInWith(SocialProvider.GOOGLE) },
                onApple = { vm.signInWith(SocialProvider.APPLE) },
                onPhone = { nav.navigate(Routes.PHONE) },
                onCreateAccount = { vm.clearPassword(); nav.switchTo(Routes.CREATE_ACCOUNT, Routes.LOGIN) },
            )
        }

        composable(Routes.EMAIL_SIGNUP) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            EmailSignUpScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onPasswordChange = vm::onPasswordChange,
                onCreateAccount = vm::createAccount,
            )
        }

        composable(Routes.PHONE) { entry ->
            val vm = authViewModel(nav, entry)
            val state by vm.state.collectAsStateWithLifecycle()
            AuthEventsEffect(vm, nav)
            var pickerOpen by rememberSaveable { mutableStateOf(false) }
            var query by rememberSaveable { mutableStateOf("") }
            PhoneScreen(
                state = state,
                pickerOpen = pickerOpen,
                countryQuery = query,
                onBack = { nav.popBackStack() },
                onPhoneChange = vm::onPhoneChange,
                onOpenCountryPicker = { pickerOpen = true },
                onCountryQueryChange = { query = it },
                onCountrySelected = vm::onCountrySelected,
                onDismissCountryPicker = { pickerOpen = false; query = "" },
                onSendCode = vm::sendSmsCode,
            )
        }

        composable(Routes.OTP, arguments = listOf(navArgument("channel") { type = NavType.StringType })) {
            val vm: OtpViewModel = viewModel(factory = OtpViewModel.Factory)
            val state by vm.state.collectAsStateWithLifecycle()
            OtpScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onChangeDestination = { nav.popBackStack() },
                onCodeChange = vm::onCodeChange,
                onVerify = vm::verify,
                onTryAgain = vm::tryAgain,
                onResend = vm::resend,
                onSendNewCode = vm::sendNewCode,
                onContinue = { nav.finishAuth() },
            )
        }

        composable(
            Routes.FORGOT_PASSWORD,
            arguments = listOf(navArgument(PasswordResetViewModel.ARG_EMAIL) { type = NavType.StringType; defaultValue = "" }),
        ) {
            val vm: PasswordResetViewModel = viewModel(factory = PasswordResetViewModel.Factory)
            val state by vm.state.collectAsStateWithLifecycle()
            LaunchedEffect(vm) {
                vm.events.collect { event ->
                    // An empty path segment would crash route matching, so never navigate with a blank email.
                    if (event is PasswordResetEvent.LinkSent && event.email.isNotBlank()) {
                        nav.navigate(Routes.checkEmail(event.email))
                    }
                }
            }
            ForgotPasswordScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onEmailChange = vm::onEmailChange,
                onEmailBlur = vm::onEmailBlur,
                onSend = vm::sendLink,
                onBackToLogIn = { nav.backToLogIn() },
            )
        }

        composable(
            Routes.CHECK_EMAIL,
            arguments = listOf(navArgument(PasswordResetViewModel.ARG_EMAIL) { type = NavType.StringType }),
        ) {
            val vm: PasswordResetViewModel = viewModel(factory = PasswordResetViewModel.Factory)
            CheckEmailRoute(vm = vm, onBackToLogIn = { nav.backToLogIn() })
        }
    }
}

/** Graph-scoped AuthViewModel: one instance is shared by every destination inside `auth`. */
@Composable
private fun authViewModel(nav: NavHostController, entry: NavBackStackEntry): AuthViewModel {
    val parentEntry = remember(entry) { nav.getBackStackEntry(Routes.AUTH_GRAPH) }
    return viewModel(parentEntry, factory = AuthViewModel.Factory)
}

/** Collects one-shot navigation events while this destination is on screen. */
@Composable
private fun AuthEventsEffect(vm: AuthViewModel, nav: NavHostController) {
    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                AuthEvent.LoggedIn -> nav.enterMain(MainTab.HOME)
                AuthEvent.SocialSignedIn -> nav.finishAuth()
                AuthEvent.EmailCodeSent -> nav.navigate(Routes.otp(OtpChannel.EMAIL))
                AuthEvent.SmsCodeSent -> nav.navigate(Routes.otp(OtpChannel.SMS))
            }
        }
    }
}

/** Contract edge: popBackStack(LOGIN, false). Falls back to opening LOGIN if it is somehow not on the stack. */
private fun NavHostController.backToLogIn() {
    if (!popBackStack(Routes.LOGIN, inclusive = false)) navigate(Routes.LOGIN)
}

/**
 * Swaps [from] for [target] without stacking duplicates: if [target] is already below on the stack, pop back to it
 * (Create account -> Log in -> Create account -> ...); otherwise replace [from] with it.
 */
private fun NavHostController.switchTo(target: String, from: String) {
    if (!popBackStack(target, inclusive = false)) {
        navigate(target) { popUpTo(from) { inclusive = true } }
    }
}
