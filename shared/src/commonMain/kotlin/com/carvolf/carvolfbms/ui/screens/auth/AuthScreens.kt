package com.carvolf.carvolfbms.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockPerson
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef
import com.carvolf.carvolfbms.ui.signin.AuthFrame
import com.carvolf.carvolfbms.ui.signin.AuthHeading

// Design: CRM Reference / "01 — Authentication (Mobile)". 01.1 Login is the live SignInScreen;
// the others are UI only: the mobile API has no reset or 2FA endpoints yet.
val AuthModule = Module(
    "01", "Authentication", Icons.Outlined.LockPerson,
    listOf(
        ScreenDef("01.2", "Forgot Password") { GalleryFrame { ForgotPasswordForm() } },
        ScreenDef("01.3", "Reset Password") { GalleryFrame { ResetPasswordForm() } },
        ScreenDef("01.4", "Two-Factor Auth") { GalleryFrame { TwoFactorForm() } },
    ),
)

@Composable
private fun GalleryFrame(content: @Composable ColumnScope.() -> Unit) {
    val nav = LocalNav.current
    AuthFrame(onBack = { nav.back() }, content = content)
}

@Composable
private fun NotConnectedNote() = Caption("Not connected yet: reset your password from the CarVolf web app.", color = Cv.colors.orange)

@Composable
fun ColumnScope.ForgotPasswordForm() {
    var tried by rememberSaveable { mutableStateOf(false) }
    AuthHeading("Forgot Password?", "Enter your registered workshop email below. We'll send you a secure link to reset your manager account password.")
    CvTextField("Registered Email", "Enter registered email address", leadingIcon = Icons.Outlined.Email, keyboardType = KeyboardType.Email)
    PrimaryButton("Send Reset Link") { tried = true }
    if (tried) NotConnectedNote()
}

@Composable
fun ColumnScope.ResetPasswordForm() {
    val c = Cv.colors
    var tried by rememberSaveable { mutableStateOf(false) }
    AuthHeading("Create New Password", "Choose a strong, secure password for your workspace account.")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CvTextField("New Password", "Enter new password", leadingIcon = Icons.Outlined.Lock, password = true)
        ProgressBar(0.85f, c.green)
        Row {
            Caption("Strong password", Modifier.weight(1f), color = c.green)
            Caption("Safe to proceed")
        }
    }
    CvTextField("Confirm New Password", "Re-enter new password", leadingIcon = Icons.Outlined.Lock, password = true)
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).background(c.background).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Body("Password requirements:", weight = FontWeight.SemiBold)
        listOf("Minimum 12 characters", "At least one uppercase & number", "At least one special symbol (!, @, #, etc.)").forEach {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.CheckCircle, null, tint = c.green, modifier = Modifier.size(16.dp))
                Caption(it, color = c.text)
            }
        }
    }
    PrimaryButton("Update Password") { tried = true }
    if (tried) NotConnectedNote()
}

@Composable
fun ColumnScope.TwoFactorForm() {
    val c = Cv.colors
    var tried by rememberSaveable { mutableStateOf(false) }
    AuthHeading("2FA Verification", "A secure verification code has been sent to your device ending in •492. Enter the 6-digit code below.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("4", "2", "", "", "", "").forEach { d ->
            Box(
                Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(12.dp)).background(c.surface)
                    .border(1.dp, if (d.isNotEmpty()) c.primary else c.stroke, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) { Text(d.ifEmpty { "-" }, style = MaterialTheme.typography.titleMedium, color = if (d.isEmpty()) c.subText else c.text) }
        }
    }
    PrimaryButton("Verify & Continue") { tried = true }
    Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Caption("Didn't receive the code?")
        Caption("Resend Code in 0:45s", color = c.primary)
    }
    if (tried) Caption("Not connected yet: two-step sign-in is finished on the CarVolf web app.", color = c.orange)
}

