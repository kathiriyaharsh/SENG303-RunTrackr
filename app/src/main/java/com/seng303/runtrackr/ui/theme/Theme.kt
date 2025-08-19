package com.seng303.runtrackr.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


data class AppColors(
    val scaffold: Color,
    val floatingAddRun: Color,
    val cardContainer: Color,
    val editButton: Color,
    val progressCircle: Color,
    val graphShadow: Color,
    val graphLine: Color,
    val topBar: Color,
    val slideActive: Color,
    val slideInactive: Color,
    val contentOfButton: Color,
    val text: Color
)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        scaffold = LightMode.Scaffold,
        floatingAddRun = LightMode.FloatingAddRun,
        cardContainer = LightMode.CardContainer,
        editButton = LightMode.EditButton,
        progressCircle = LightMode.ProgressCircle,
        graphShadow = LightMode.GraphShadow,
        graphLine = LightMode.GraphLine,
        topBar = LightMode.TopBar,
        slideActive = LightMode.SlideActive,
        slideInactive = LightMode.SlideInactive,
        contentOfButton = LightMode.ContentOfButton,
        text = LightMode.Text
    )
}

@Composable
fun RunTrackrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if(darkTheme) {
        AppColors(
            scaffold = DarkMode.Scaffold,
            floatingAddRun = DarkMode.FloatingAddRun,
            cardContainer = DarkMode.CardContainer,
            editButton = DarkMode.EditButton,
            progressCircle = DarkMode.ProgressCircle,
            graphShadow = DarkMode.GraphShadow,
            graphLine = DarkMode.GraphLine,
            topBar = DarkMode.TopBar,
            slideActive = DarkMode.SlideActive,
            slideInactive = DarkMode.SlideInactive,
            contentOfButton = DarkMode.ContentOfButton,
            text = DarkMode.Text

        )
    } else {
        AppColors(
            scaffold = LightMode.Scaffold,
            floatingAddRun = LightMode.FloatingAddRun,
            cardContainer = LightMode.CardContainer,
            editButton = LightMode.EditButton,
            progressCircle = LightMode.ProgressCircle,
            graphShadow = LightMode.GraphShadow,
            graphLine = LightMode.GraphLine,
            topBar = LightMode.TopBar,
            slideActive = LightMode.SlideActive,
            slideInactive = LightMode.SlideInactive,
            contentOfButton = LightMode.ContentOfButton,
            text = LightMode.Text
        )
    }

    CompositionLocalProvider(LocalAppColors provides colorScheme) {
        MaterialTheme(
            colorScheme = if(darkTheme) darkColorScheme() else lightColorScheme(),
            typography = Typography,
            content = content
        )
    }
}