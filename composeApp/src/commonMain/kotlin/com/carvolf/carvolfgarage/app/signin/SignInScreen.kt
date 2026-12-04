package com.carvolf.carvolfgarage.app.signin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.components.BrandLogo
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonSize
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonVariant
import com.carvolf.carvolfgarage.app.designsystem.components.CvAlert
import com.carvolf.carvolfgarage.app.designsystem.components.CvButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvFieldGroup
import com.carvolf.carvolfgarage.app.designsystem.components.CvIconButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvPasswordField
import com.carvolf.carvolfgarage.app.designsystem.components.CvTextField
import com.carvolf.carvolfgarage.app.designsystem.components.DigitsOnly
import com.carvolf.carvolfgarage.app.designsystem.components.FieldKind
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvLayout
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import carvolfgarage.composeapp.generated.resources.Res
import carvolfgarage.composeapp.generated.resources.garage_hero
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private enum class LoginPage { SignIn, ForgotPassword, NewPassword, Verification }

/** Sign-in plus the account recovery screens, using the shared web sign-in design language. */
@Composable
fun SignInScreen(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val colors = CvTheme.colors
    var page by rememberSaveable { mutableStateOf(LoginPage.SignIn) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    val newPassword = remember { TextFieldState() }
    val confirmPassword = remember { TextFieldState() }
    val verificationCode = remember { TextFieldState() }

    LaunchedEffect(viewModel) {
        snapshotFlow { viewModel.password.text.toString() }.collect { viewModel.onPasswordChanged() }
    }
    LaunchedEffect(viewModel) {
        snapshotFlow { viewModel.email.text.toString() }.collect { viewModel.onEmailChanged() }
    }

    val pageTitle = when (page) {
        LoginPage.SignIn -> "Sign In"
        LoginPage.ForgotPassword -> "Forgot Password?"
        LoginPage.NewPassword -> "Create New Password"
        LoginPage.Verification -> "2FA Verification"
    }
    val subtitle = when (page) {
        LoginPage.SignIn -> "Welcome back to CarVolf Garage."
        LoginPage.ForgotPassword -> "Enter your registered workshop email below. We'll send you a secure link to reset your manager account password."
        LoginPage.NewPassword -> "Choose a strong, secure password for your workspace account."
        LoginPage.Verification -> "Enter the 6-digit verification code sent to your registered device."
    }

    Box(Modifier.fillMaxSize().background(colors.surface), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())
                .widthIn(max = CvLayout.formMaxWidth).fillMaxWidth(),
        ) {
            Box(Modifier.fillMaxWidth().height(194.dp)) {
                Image(
                    painter = painterResource(Res.drawable.garage_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(colors.surface.copy(alpha = 0.02f), colors.surface.copy(alpha = 0.82f)))
                    )
                )
                Column(
                    Modifier.align(Alignment.BottomStart).padding(horizontal = CvSpacing.xxl, vertical = CvSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(CvSpacing.sm),
                ) {
                    Text("TRUST  •  EXPERTISE  •  TECHNOLOGY", style = CvType.overline, color = colors.textSecondary)
                    BrandLogo(Modifier.width(152.dp))
                }
                if (page != LoginPage.SignIn) {
                    CvIconButton(
                        CvIcons.ArrowLeft, "Back",
                        onClick = { page = LoginPage.SignIn; notice = null },
                        modifier = Modifier.align(Alignment.TopStart).padding(start = CvSpacing.md, top = CvSpacing.sm),
                        size = ButtonSize.Medium,
                    )
                    Text("CarVolf Garage", style = CvType.h4, color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 58.dp, top = 19.dp))
                }
            }

            Column(
                Modifier.padding(horizontal = CvSpacing.xxl, vertical = CvSpacing.xxl)
                    .widthIn(max = CvLayout.formMaxWidth).fillMaxWidth(),
            ) {
                Text(pageTitle, style = CvType.h1, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(CvSpacing.xs))
                Text(subtitle, style = CvType.body, color = colors.textMuted)
                Spacer(Modifier.height(CvSpacing.xxl))

                when (page) {
                    LoginPage.SignIn -> CvFieldGroup {
                        CvTextField(
                            state = viewModel.email, label = "Email", placeholder = "Enter email address",
                            kind = FieldKind.Email, imeAction = ImeAction.Next,
                            onImeAction = { focus.moveFocus(FocusDirection.Down) },
                            enabled = !state.busy, error = state.emailError,
                            fieldModifier = Modifier.semantics { contentType = ContentType.Username + ContentType.EmailAddress },
                        )
                        CvPasswordField(
                            state = viewModel.password, label = "Password", placeholder = "Enter password",
                            enabled = !state.busy, error = state.passwordError,
                            onImeAction = { focus.clearFocus(); viewModel.signIn() },
                            fieldModifier = Modifier.semantics { contentType = ContentType.Password },
                        )
                        if (state.biometricAvailable) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Checkbox(
                                    checked = state.biometricEnabled,
                                    onCheckedChange = viewModel::setBiometricEnabled,
                                    enabled = !state.busy,
                                    modifier = Modifier.size(40.dp),
                                )
                                Column {
                                    Text("Use fingerprint next time", style = CvType.body, color = colors.textPrimary)
                                    Text("Your password is protected by this device's biometrics.", style = CvType.caption, color = colors.textMuted)
                                }
                            }
                        }
                        state.error?.let { CvAlert(it, tone = Tone.Error) }
                        CvButton("Sign In", onClick = { focus.clearFocus(); viewModel.signIn() },
                            size = ButtonSize.Large, loading = state.busy, fullWidth = true)
                        if (state.biometricEnabled) {
                            CvButton(
                                "Sign in with fingerprint",
                                onClick = { focus.clearFocus(); viewModel.signInWithBiometrics() },
                                size = ButtonSize.Large,
                                loading = state.busy,
                                fullWidth = true,
                            )
                            CvButton(
                                "Remove fingerprint sign-in",
                                onClick = viewModel::disableBiometricLogin,
                                variant = ButtonVariant.Link,
                                size = ButtonSize.Small,
                                enabled = !state.busy,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
                            Text("Forgot password?", style = CvType.caption, color = colors.textMuted)
                            CvButton("Contact your owner", onClick = { page = LoginPage.ForgotPassword; notice = null },
                                variant = ButtonVariant.Link, size = ButtonSize.Small)
                        }
                    }

                    LoginPage.ForgotPassword -> CvFieldGroup {
                        CvTextField(
                            state = viewModel.email, label = "Registered Email",
                            placeholder = "Enter registered email address", kind = FieldKind.Email,
                            enabled = true, error = state.emailError,
                            fieldModifier = Modifier.semantics { contentType = ContentType.EmailAddress },
                        )
                        notice?.let { CvAlert(it, tone = Tone.Info) }
                        CvButton("Send Reset Link", onClick = {
                            notice = "Password resets are managed by your garage owner. Please contact them for a reset link."
                        }, size = ButtonSize.Large, fullWidth = true)
                        CvButton("I have a reset link", onClick = { page = LoginPage.NewPassword; notice = null },
                            variant = ButtonVariant.Link, size = ButtonSize.Small)
                    }

                    LoginPage.NewPassword -> CvFieldGroup {
                        CvPasswordField(state = newPassword, label = "New Password", placeholder = "Create a password")
                        PasswordStrength(newPassword.text.toString())
                        CvPasswordField(state = confirmPassword, label = "Confirm New Password", placeholder = "Re-enter password")
                        Text("Password requirements:", style = CvType.label, color = colors.textPrimary)
                        RequirementLine("Minimum 12 characters", newPassword.text.length >= 12)
                        RequirementLine("At least one uppercase letter and number",
                            newPassword.text.any(Char::isUpperCase) && newPassword.text.any(Char::isDigit))
                        RequirementLine("At least one special symbol",
                            newPassword.text.any { !it.isLetterOrDigit() })
                        notice?.let { CvAlert(it, tone = Tone.Info) }
                        CvButton("Reset Password", onClick = {
                            notice = if (newPassword.text.length < 12 || newPassword.text.toString() != confirmPassword.text.toString()) {
                                "Check that both passwords match and meet the requirements."
                            } else {
                                "Password reset isn't connected yet. Please ask your garage owner for help."
                            }
                        }, size = ButtonSize.Large, fullWidth = true)
                        CvButton("Continue to verification", onClick = { page = LoginPage.Verification; notice = null },
                            variant = ButtonVariant.Link, size = ButtonSize.Small)
                    }

                    LoginPage.Verification -> CvFieldGroup {
                        CvTextField(
                            state = verificationCode, label = null, placeholder = "Enter 6-digit code",
                            kind = FieldKind.Number, inputTransformation = DigitsOnly(max = 6),
                        )
                        notice?.let { CvAlert(it, tone = Tone.Info) }
                        CvButton("Verify", onClick = {
                            notice = if (verificationCode.text.length == 6) "Two-step verification isn't connected yet." else "Enter the 6-digit code."
                        }, size = ButtonSize.Large, fullWidth = true)
                        Column(Modifier.fillMaxWidth().padding(top = CvSpacing.md), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Didn't receive the code?", style = CvType.caption, color = colors.textMuted)
                            CvButton("Resend code", onClick = {
                                notice = "Code delivery isn't connected yet. Please contact your garage owner."
                            }, variant = ButtonVariant.Link, size = ButtonSize.Small)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordStrength(password: String) {
    val colors = CvTheme.colors
    val strong = password.length >= 12 && password.any(Char::isUpperCase) &&
        password.any(Char::isDigit) && password.any { !it.isLetterOrDigit() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(4) { index ->
            Spacer(
                Modifier.weight(1f).height(3.dp)
                    .background(if (strong || index < password.length / 4) colors.success else colors.border)
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(if (strong) "Strong password" else "Password strength", style = CvType.caption,
            color = if (strong) colors.successText else colors.textMuted)
        Text(if (strong) "Safe to proceed" else "Add length and variety", style = CvType.caption, color = colors.textMuted)
    }
}

@Composable
private fun RequirementLine(label: String, met: Boolean) {
    val colors = CvTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(if (met) "✓" else "○", style = CvType.label, color = if (met) colors.success else colors.textMuted)
        Text(label, style = CvType.caption, color = colors.textMuted)
    }
}
