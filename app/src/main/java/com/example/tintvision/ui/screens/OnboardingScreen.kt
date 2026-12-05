package com.example.tintvision.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tintvision.R
import com.example.tintvision.ui.theme.Background
import com.example.tintvision.ui.theme.Cyan
import kotlinx.coroutines.launch

private data class OnboardPage(
    @DrawableRes val image: Int,
    @DrawableRes val icon: Int,
    val title: String,
    val highlight: String,
    val description: String
)

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pages = listOf(
        OnboardPage(
            R.drawable.onboarding_1,
            R.drawable.icon_camera,
            stringResource(R.string.onboarding_capture_title),
            stringResource(R.string.onboarding_capture_highlight),
            stringResource(R.string.onboarding_capture_description)
        ),
        OnboardPage(
            R.drawable.onboarding_2,
            R.drawable.icon_brain,
            stringResource(R.string.onboarding_ai_title),
            stringResource(R.string.onboarding_ai_highlight),
            stringResource(R.string.onboarding_ai_description)
        ),
        OnboardPage(
            R.drawable.onboarding_3,
            R.drawable.icon_shield,
            stringResource(R.string.onboarding_tint_title),
            stringResource(R.string.onboarding_tint_highlight),
            stringResource(R.string.onboarding_tint_description)
        )
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { index ->
                OnboardingPage(page = pages[index], number = index + 1)
            }

            // Bouton Next / Get Started
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF3BE8FF), Color(0xFF00B4EE))
                        )
                    )
                    .clickable {
                        if (isLast) onFinished()
                        else scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                    .padding(horizontal = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (isLast) R.string.get_started else R.string.next
                        ),
                        color = Background,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (isLast) Icons.Default.RocketLaunch
                        else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Background
                    )
                }
            }
            Spacer(Modifier.navigationBarsPadding().height(24.dp))
        }

        // Skip
        TextButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 8.dp)
        ) {
            Text(
                stringResource(R.string.skip),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OnboardingPage(page: OnboardPage, number: Int) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Image du haut avec dégradé fluide vers le bas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.25f)
        ) {
            Image(
                painter = painterResource(page.image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.55f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Background.copy(alpha = 0.7f),
                                Background
                            )
                        )
                    )
            )
        }

        // Compteur —— 1 / 3 —— مع خطوط متلاشية الجوانب
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Cyan)
                        )
                    )
            )
            Text(
                text = "  $number / 3  ",
                color = Cyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Cyan, Color.Transparent)
                        )
                    )
            )
        }

        Spacer(Modifier.height(16.dp))

        // Titre
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White)) { append(page.title) }
                withStyle(SpanStyle(color = Cyan)) { append(page.highlight) }
            },
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic
        )

        Spacer(Modifier.height(12.dp))

        // Description
        Text(
            text = page.description,
            color = Color.White,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        GlowIcon(page.icon)
    }
}

@Composable
private fun GlowIcon(@DrawableRes icon: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        // رسم خلفية التوهج الشعاعي ودوائر HUD المضيئة والخطوط الأفقية
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            // 1. التوهج الشعاعي السماوي خلف الأيقونة
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Cyan.copy(alpha = 0.22f), Color.Transparent),
                    center = center,
                    radius = 120.dp.toPx()
                ),
                radius = 120.dp.toPx(),
                center = center
            )

            // 2. خط أفق مضيء بتقنية نيون مع تدرج متلاشٍ عند الأطراف
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Cyan.copy(alpha = 0.3f),
                        Cyan.copy(alpha = 0.95f),
                        Cyan.copy(alpha = 0.3f),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, center.y),
                end = Offset(size.width, center.y),
                strokeWidth = 3.dp.toPx()
            )

            // 3. دوائر HUD التكنولوجية المضيئة المزدوة حول الأيقونة
            val outerRadius = 54.dp.toPx()
            val innerRadius = 44.dp.toPx()

            // الدائرة الخارجية المضيئة
            drawCircle(
                color = Cyan.copy(alpha = 0.4f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // الدائرة الداخلية المركزية
            drawCircle(
                color = Cyan.copy(alpha = 0.85f),
                radius = innerRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // الأيقونة المضيئة المستهدفة في المنتصف
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(92.dp)
        )
    }
}