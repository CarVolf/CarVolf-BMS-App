package com.carvolf.carvolfbms.app.signin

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.BrandLogo
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.resources.Res
import com.carvolf.carvolfbms.app.resources.garage_hero
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private enum class LoginPage { SignIn, ForgotPassword, NewPassword, Verification }

/**
 * Sign-in plus the account recovery screens, using the shared web sign-in design language.
 * [onExploreDemo] (debug builds only) opens the sample module screens without a session.
 */
@Composable
fun SignInScreen(viewModel: SignInViewModel = koinViewModel(), onExploreDemo: (() -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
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
        LoginPage.SignIn -> "Welcome back to CarVolf BMS."
        LoginPage.ForgotPassword -> "Enter your registered workshop email below. We'll send you a secure link to reset your manager account password."
        LoginPage.NewPassword -> "Choose a strong, secure password for your workspace account."
        LoginPage.Verification -> "Enter the 6-digit verification code sent to your registered device."
    }

    Box(Modifier.fillMaxSize().background(colorScheme.surface), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())
                .widthIn(max = Widths.form).fillMaxWidth(),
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
                        Brush.verticalGradient(listOf(colorScheme.surface.copy(alpha = 0.02f), colorScheme.surface.copy(alpha = 0.82f)))
                    )
                )
                Column(
                    Modifier.align(Alignment.BottomStart).padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Text("TRUST  •  EXPERTISE  •  TECHNOLOGY", style = typography.labelSmall, color = colorScheme.onSurface)
                    BrandLogo(Modifier.width(152.dp))
                }
                if (page != LoginPage.SignIn) {
                    IconButton(
                        onClick = { page = LoginPage.SignIn; notice = null },
                        modifier = Modifier.align(Alignment.TopStart).padding(start = Spacing.sm, top = Spacing.sm),
                    ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back") }
                    Text("CarVolf BMS", style = typography.titleMedium, color = colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = Spacing.sm, top = Spacing.sm))
                }
            }

            Column(
                Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.sm)
                    .widthIn(max = Widths.form).fillMaxWidth(),
            ) {
                Text(pageTitle, style = typography.headlineSmall, color = colorScheme.onSurface, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(Spacing.xs))
                Text(subtitle, style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(Spacing.lg))

                when (page) {
                    LoginPage.SignIn -> FieldGroup {
                        OutlinedTextField(
                            state = viewModel.email,
                            modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.Username + ContentType.EmailAddress },
                            label = { Text("Email") },
                            placeholder = { Text("Enter email address") },
                            leadingIcon = FieldKind.Email.icon?.let { { Icon(it, contentDescription = null) } },
                            supportingText = state.emailError?.let { { Text(it) } },
                            isError = state.emailError != null,
                            enabled = !state.busy,
                            keyboardOptions = FieldKind.Email.keyboardOptions.copy(imeAction = ImeAction.Next),
                            onKeyboardAction = KeyboardActionHandler { focus.moveFocus(FocusDirection.Down) },
                            lineLimits = TextFieldLineLimits.SingleLine,
                        )
                        PasswordField(
                            state = viewModel.password, label = "Password", placeholder = "Enter password",
                            enabled = !state.busy, error = state.passwordError,
                            onImeAction = { focus.clearFocus(); viewModel.signIn() },
                            fieldModifier = Modifier.semantics { contentType = ContentType.Password },
                        )
                        state.error?.let { InlineAlert(it, tone = Tone.Error) }
                        Button(
                            onClick = { focus.clearFocus(); viewModel.signIn() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.busy,
                        ) {
                            if (state.busy) {
                                CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
                            } else {
                                Text("Sign In")
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text("Forgot password?", style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
                            TextButton(onClick = { page = LoginPage.ForgotPassword; notice = null }) { Text("Contact your owner") }
                        }
                        if (onExploreDemo != null) {
                            TextButton(onClick = onExploreDemo, modifier = Modifier.fillMaxWidth()) { Text("Explore Demo") }
                        }
                    }

                    LoginPage.ForgotPassword -> FieldGroup {
                        OutlinedTextField(
                            state = viewModel.email,
                            modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.EmailAddress },
                            label = { Text("Registered Email") },
                            placeholder = { Text("Enter registered email address") },
                            leadingIcon = FieldKind.Email.icon?.let { { Icon(it, contentDescription = null) } },
                            supportingText = state.emailError?.let { { Text(it) } },
                            isError = state.emailError != null,
                            enabled = true,
                            keyboardOptions = FieldKind.Email.keyboardOptions,
                            lineLimits = TextFieldLineLimits.SingleLine,
                        )
                        notice?.let { InlineAlert(it, tone = Tone.Info) }
                        Button(onClick = {
                            notice = "Password resets are managed by your garage owner. Please contact them for a reset link."
                        }, modifier = Modifier.fillMaxWidth()) { Text("Send Reset Link") }
                        TextButton(onClick = { page = LoginPage.NewPassword; notice = null }) { Text("I have a reset link") }
                    }

                    LoginPage.NewPassword -> FieldGroup {
                        PasswordField(state = newPassword, label = "New Password", placeholder = "Create a password")
                        PasswordStrength(newPassword.text.toString())
                        PasswordField(state = confirmPassword, label = "Confirm New Password", placeholder = "Re-enter password")
                        Text("Password requirements:", style = typography.labelLarge, color = colorScheme.onSurface)
                        RequirementLine("Minimum 12 characters", newPassword.text.length >= 12)
                        RequirementLine("At least one uppercase letter and number",
                            newPassword.text.any(Char::isUpperCase) && newPassword.text.any(Char::isDigit))
                        RequirementLine("At least one special symbol",
                            newPassword.text.any { !it.isLetterOrDigit() })
                        notice?.let { InlineAlert(it, tone = Tone.Info) }
                        Button(onClick = {
                            notice = if (newPassword.text.length < 12 || newPassword.text.toString() != confirmPassword.text.toString()) {
                                "Check that both passwords match and meet the requirements."
                            } else {
                                "Password reset isn't connected yet. Please ask your garage owner for help."
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Reset Password") }
                        TextButton(onClick = { page = LoginPage.Verification; notice = null }) { Text("Continue to verification") }
                    }

                    LoginPage.Verification -> FieldGroup {
                        OutlinedTextField(
                            state = verificationCode,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Enter 6-digit code") },
                            keyboardOptions = FieldKind.Number.keyboardOptions,
                            inputTransformation = DigitsOnly(max = 6),
                            lineLimits = TextFieldLineLimits.SingleLine,
                        )
                        notice?.let { InlineAlert(it, tone = Tone.Info) }
                        Button(onClick = {
                            notice = if (verificationCode.text.length == 6) "Two-step verification isn't connected yet." else "Enter the 6-digit code."
                        }, modifier = Modifier.fillMaxWidth()) { Text("Verify") }
                        Column(Modifier.fillMaxWidth().padding(top = Spacing.sm), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Didn't receive the code?", style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
                            TextButton(onClick = {
                                notice = "Code delivery isn't connected yet. Please contact your garage owner."
                            }) { Text("Resend code") }
                        }
                    }
                }
            }
        }
    }
}

/** The sign-in form's fields and actions, [Spacing.field] apart. */
@Composable
private fun FieldGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) { content() }
}

/** A password: lock icon, show/hide button, the Done key runs [onImeAction]. */
@Composable
private fun PasswordField(
    state: TextFieldState,
    label: String,
    placeholder: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    onImeAction: (() -> Unit)? = null,
    fieldModifier: Modifier = Modifier,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedSecureTextField(
        state = state,
        modifier = Modifier.fillMaxWidth().then(fieldModifier),
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                )
            }
        },
        textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        supportingText = error?.let { { Text(it) } },
        isError = error != null,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        onKeyboardAction = onImeAction?.let { action -> KeyboardActionHandler { action() } },
    )
}

@Composable
private fun PasswordStrength(password: String) {
    val colorScheme = MaterialTheme.colorScheme
    val carVolf = MaterialTheme.carVolf
    val strong = password.length >= 12 && password.any(Char::isUpperCase) &&
        password.any(Char::isDigit) && password.any { !it.isLetterOrDigit() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(4) { index ->
            Spacer(
                Modifier.weight(1f).height(3.dp)
                    .background(if (strong || index < password.length / 4) carVolf.success else colorScheme.outlineVariant)
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(if (strong) "Strong password" else "Password strength", style = MaterialTheme.typography.bodySmall,
            color = if (strong) carVolf.successText else colorScheme.onSurfaceVariant)
        Text(if (strong) "Safe to proceed" else "Add length and variety", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RequirementLine(label: String, met: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(if (met) "✓" else "○", style = MaterialTheme.typography.labelLarge, color = if (met) MaterialTheme.carVolf.success else colorScheme.onSurfaceVariant)
        Text(label, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
    }
}
