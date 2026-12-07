package com.carvolf.carvolfbms.ui.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carvolf.carvolfbms.auth.AuthRepository
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.HeroImage
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.nav.PlatformBackHandler
import com.carvolf.carvolfbms.ui.screens.auth.ForgotPasswordForm

/**
 * Signed-out flow: 01.1 Login (live API) and 01.2 Forgot Password (UI only).
 * [onDemo] is non-null only in debug builds; it opens the app with sample data and no session.
 */
@Composable
fun SignInScreen(auth: AuthRepository, onDemo: (() -> Unit)? = null) {
    var forgot by rememberSaveable { mutableStateOf(false) }
    PlatformBackHandler(forgot) { forgot = false }
    if (forgot) AuthFrame(onBack = { forgot = false }) { ForgotPasswordForm() }
    else AuthFrame { LoginForm(auth, onForgot = { forgot = true }, onDemo = onDemo) }
}

/** Hero backdrop with the white rounded form card overlapping it (design frames 01.1–01.4). */
@Composable
fun AuthFrame(onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val c = Cv.colors
    Box(Modifier.fillMaxSize().background(c.background)) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(280.dp)) {
                HeroImage(Modifier.fillMaxSize().statusBarsPadding())
                if (onBack != null) Box(Modifier.padding(start = 16.dp, top = 48.dp)) { CvIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack) }
            }
            Column(
                Modifier.offset(y = (-32).dp).widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(36.dp)).background(c.surface).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                content = content,
            )
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
fun AuthHeading(title: String, body: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = Cv.colors.text)
        if (body != null) Caption(body)
    }
}

@Composable
private fun ColumnScope.LoginForm(auth: AuthRepository, onForgot: () -> Unit, onDemo: (() -> Unit)?, viewModel: SignInViewModel = viewModel { SignInViewModel(auth) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val c = Cv.colors
    AuthHeading("Sign In", "Use the email and password you use on the CarVolf web app.")
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CvTextField(
            "Email", "Enter email address",
            value = state.email, onValueChange = viewModel::onEmail,
            error = state.emailError, enabled = !state.busy, leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email, imeAction = ImeAction.Next,
            fieldModifier = Modifier.semantics { contentType = ContentType.Username + ContentType.EmailAddress },
        )
        CvTextField(
            "Password", "Enter password",
            value = viewModel.password, onValueChange = viewModel::onPassword,
            error = state.passwordError, enabled = !state.busy, leadingIcon = Icons.Outlined.Lock, password = true,
            imeAction = ImeAction.Done, keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); viewModel.signIn() }),
            fieldModifier = Modifier.semantics { contentType = ContentType.Password },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                "Forgot Password?", color = c.primary, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable(onClick = onForgot).padding(4.dp),
            )
        }
    }
    state.error?.let { Text(it, color = c.red, style = MaterialTheme.typography.bodyMedium) }
    if (state.busy) {
        Box(Modifier.fillMaxWidth().height(51.dp).clip(RoundedCornerShape(12.dp)).background(c.primary), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        }
    } else {
        PrimaryButton("Sign In") { focus.clearFocus(); viewModel.signIn() }
    }
    if (onDemo != null) {
        Text(
            "Explore demo (debug build, sample data)", color = c.subText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onDemo).padding(8.dp),
        )
    }
}
