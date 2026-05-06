package com.example.moneybud.splashscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneybud.R
import com.example.moneybud.data.AppRepository
import com.example.moneybud.ui.HideStatusBarWhileShown
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToUserDetails: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    HideStatusBarWhileShown()

    LaunchedEffect(Unit) {
        if (AppRepository.isOnboarded) {
            delay(100)
            onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.brand_blue)).padding(bottom = 15.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 10.dp, vertical = 50.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.appnew),
                contentDescription = stringResource(R.string.content_desc_splash_logo),
                modifier = Modifier.height(40.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.splashicon),
                contentDescription = stringResource(R.string.content_desc_splash_logo),
                modifier = Modifier.height(30.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterStart)
                .padding(top = 40.dp, start = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.splash_line_1),
                color = colorResource(R.color.brand_blue_light),
                fontSize = 45.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.splash_line_2),
                color = colorResource(R.color.white),
                fontSize = 50.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.splash_tagline),
                color = colorResource(R.color.brand_blue_light),
                fontSize = 45.sp,
                lineHeight = 50.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = {
                if (AppRepository.isOnboarded) {
                    onNavigateToHome()
                } else {
                    onNavigateToUserDetails()
                }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.white),
                contentColor = colorResource(R.color.black)
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.splash_get_started),
                fontSize = 16.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashPreview() {
    SplashScreen(onNavigateToUserDetails = {}, onNavigateToHome = {})
}
