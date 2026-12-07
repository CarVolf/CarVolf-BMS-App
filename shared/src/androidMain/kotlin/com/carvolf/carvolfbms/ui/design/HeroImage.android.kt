package com.carvolf.carvolfbms.ui.design

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.carvolf.carvolfbms.shared.R

@Composable
actual fun HeroImage(modifier: Modifier) {
    Image(painterResource(R.drawable.auth_hero), contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
}
