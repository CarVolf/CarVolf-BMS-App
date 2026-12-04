package com.carvolf.carvolfgarage.app.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.components.BrandLogo
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonSize
import com.carvolf.carvolfgarage.app.designsystem.components.CvAlert
import com.carvolf.carvolfgarage.app.designsystem.components.CvButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvFieldGroup
import com.carvolf.carvolfgarage.app.designsystem.components.CvPasswordField
import com.carvolf.carvolfgarage.app.designsystem.components.CvTextField
import com.carvolf.carvolfgarage.app.designsystem.components.FieldKind
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvLayout
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import org.koin.compose.viewmodel.koinViewModel

/** Sign-in, laid out as the web's: the dark wordmark, the title and one line, then the form. */
@Composable
fun SignInScreen(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val colors = CvTheme.colors
    LaunchedEffect(viewModel) {
        snapshotFlow { viewModel.password.text.toString() }.collect { viewModel.onPasswordChanged() }
    }
    LaunchedEffect(viewModel) {
        snapshotFlow { viewModel.email.text.toString() }.collect { viewModel.onEmailChanged() }
    }
    val submit = { focus.clearFocus(); viewModel.signIn() }

    Box(Modifier.fillMaxSize().background(colors.surface), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = CvSpacing.xxl, vertical = CvSpacing.page)
                .widthIn(max = CvLayout.formMaxWidth).fillMaxWidth(),
        ) {
            Spacer(Modifier.height(CvSpacing.huge))
            BrandLogo(Modifier.width(176.dp))
            Spacer(Modifier.height(40.dp))
            Text("Sign In", style = CvType.h1, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(CvSpacing.xs))
            Text("Use the email your garage registered for you.", style = CvType.body, color = colors.textMuted)
            Spacer(Modifier.height(CvSpacing.xxxl))
            CvFieldGroup {
                CvTextField(
                    state = viewModel.email,
                    label = "Email",
                    placeholder = "name@garage.in",
                    kind = FieldKind.Email,
                    imeAction = ImeAction.Next,
                    onImeAction = { focus.moveFocus(FocusDirection.Down) },
                    enabled = !state.busy,
                    error = state.emailError,
                    fieldModifier = Modifier.semantics { contentType = ContentType.Username + ContentType.EmailAddress },
                )
                CvPasswordField(
                    state = viewModel.password,
                    label = "Password",
                    helper = "The same password as on the web.",
                    enabled = !state.busy,
                    error = state.passwordError,
                    onImeAction = submit,
                    fieldModifier = Modifier.semantics { contentType = ContentType.Password },
                )
                state.error?.let { CvAlert(it, tone = Tone.Error) }
                CvButton("Sign In", onClick = submit, size = ButtonSize.Large, loading = state.busy, fullWidth = true)
            }
        }
    }
}
