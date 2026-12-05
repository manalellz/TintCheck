package com.example.tintvision.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tintvision.R
import com.example.tintvision.data.model.ScanRecord
import com.example.tintvision.ui.theme.Background
import com.example.tintvision.ui.theme.NeonPurpleBright
import com.example.tintvision.ui.theme.NeonViolet
import com.example.tintvision.ui.theme.NeonVioletLight
import com.example.tintvision.ui.viewmodel.TintAnalysisViewModel

private val MutedText = Color(0xFFC9BEDD)
private val CardSurface = Color(0xD9140924)

@Composable
fun ResultScreen(
    viewModel: TintAnalysisViewModel,
    onAnalyzeAnother: () -> Unit,
    onSaveToHistory: () -> Unit
) {
    val result by viewModel.currentAnalysisResult.collectAsState()
    val scrollState = rememberScrollState()
    val scan = result

    Scaffold(
        containerColor = Background,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .background(Background.copy(alpha = 0.96f))
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAnalyzeAnother,
                    enabled = scan != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(12.dp, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPurpleBright,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF39313F),
                        disabledContentColor = MutedText
                    )
                ) {
                    Icon(
                        Icons.Default.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        stringResource(R.string.analyze_another_image),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                OutlinedButton(
                    onClick = onSaveToHistory,
                    enabled = scan != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        NeonViolet.copy(alpha = 0.8f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NeonVioletLight,
                        disabledContentColor = MutedText
                    )
                ) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.save_to_history),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF080410), Color(0xFF05020B), Color(0xFF090414))
                    )
                )
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-180).dp)
                    .size(390.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(NeonPurpleBright.copy(alpha = 0.17f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.analysis_results),
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = stringResource(R.string.results_subtitle),
                    color = MutedText,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(20.dp))

                if (scan == null) {
                    EmptyResultCard()
                } else {
                    VltGaugeCard(scan)
                    Spacer(Modifier.height(14.dp))
                    TintLevelCard(scan.vltPercentage)
                    Spacer(Modifier.height(14.dp))
                    ConfidenceCard()
                    Spacer(Modifier.height(14.dp))
                    AnalyzedImageCard(scan)
                    Spacer(Modifier.height(14.dp))
                    AnalysisDateCard(scan)
                    Spacer(Modifier.height(14.dp))
                    QualityInformationCard()
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun VltGaugeCard(scan: ScanRecord) {
    val targetProgress = (scan.vltPercentage / 100.0).toFloat().coerceIn(0f, 1f)
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1100),
        label = "vltGaugeProgress"
    )
    val gaugeColor = NeonVioletLight
    val cardShape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, cardShape)
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xE91A0B2C), Color(0xE7090613), Color(0xE9160927))
                )
            )
            .border(
                1.2.dp,
                Brush.linearGradient(
                    listOf(NeonVioletLight, NeonPurpleBright.copy(alpha = 0.5f), NeonViolet)
                ),
                cardShape
            )
            .padding(vertical = 22.dp, horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.estimated_vlt),
            color = MutedText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.3.sp
        )
        Spacer(Modifier.height(13.dp))

        Box(
            modifier = Modifier.size(216.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(9.dp)
            ) {
                val stroke = 12.dp.toPx()
                val inset = stroke / 2f
                val topLeft = Offset(inset, inset)
                val arcSize = androidx.compose.ui.geometry.Size(
                    size.width - stroke,
                    size.height - stroke
                )
                drawArc(
                    color = Color(0xFF352447),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = gaugeColor.copy(alpha = 0.22f),
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 23.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(NeonViolet, NeonVioletLight, Color.White, NeonPurpleBright, NeonViolet)
                    ),
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatVlt(scan.vltPercentage),
                    color = Color.White,
                    fontSize = 49.sp,
                    lineHeight = 54.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "VLT",
                    color = NeonVioletLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }

        Spacer(Modifier.height(11.dp))
        Text(
            text = stringResource(R.string.visible_light_transmission),
            color = MutedText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun TintLevelCard(vlt: Double) {
    val level = when {
        vlt >= 70.0 -> R.string.tint_very_light
        vlt >= 50.0 -> R.string.tint_slightly_tinted
        vlt >= 30.0 -> R.string.tint_moderately_tinted
        vlt >= 15.0 -> R.string.tint_heavily_tinted
        else -> R.string.tint_very_heavily_tinted
    }
    ResultInfoCard(
        icon = Icons.Default.Info,
        title = stringResource(R.string.tint_level),
        value = stringResource(level)
    )
}

@Composable
private fun ConfidenceCard() {
    ResultInfoCard(
        icon = Icons.Default.Verified,
        title = stringResource(R.string.ai_confidence),
        value = stringResource(R.string.confidence_unavailable),
        supportingText = stringResource(R.string.confidence_not_provided)
    )
}

@Composable
private fun AnalyzedImageCard(scan: ScanRecord) {
    ResultCard {
        Column {
            CardHeading(
                icon = Icons.Default.PhotoCamera,
                title = stringResource(R.string.analyzed_image)
            )
            Spacer(Modifier.height(12.dp))
            val bitmap = scan.capturedImage
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.captured_scan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, NeonViolet.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF100B19))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.BrokenImage,
                        contentDescription = null,
                        tint = NeonVioletLight
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(R.string.analyzed_image_unavailable),
                        color = MutedText,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalysisDateCard(scan: ScanRecord) {
    ResultInfoCard(
        icon = Icons.Default.CalendarMonth,
        title = stringResource(R.string.analysis_date_time),
        value = scan.formattedDate.ifBlank {
            stringResource(R.string.analysis_date_unavailable)
        }
    )
}

@Composable
private fun QualityInformationCard() {
    ResultCard {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = NeonVioletLight,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(21.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    stringResource(R.string.image_quality_not_assessed_title),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.image_quality_not_assessed_message),
                    color = MutedText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun ResultInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    supportingText: String? = null
) {
    ResultCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardHeadingIcon(icon)
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    value,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                if (supportingText != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        supportingText,
                        color = MutedText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CardHeading(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CardHeadingIcon(icon)
        Spacer(Modifier.width(11.dp))
        Text(
            title,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CardHeadingIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(NeonViolet.copy(alpha = 0.17f))
            .border(1.dp, NeonViolet.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonVioletLight,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun ResultCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(CardSurface, Color(0xE90C0716))
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(NeonViolet.copy(alpha = 0.7f), Color(0x665A189A))
                ),
                shape
            )
            .padding(15.dp),
        content = content
    )
}

@Composable
private fun EmptyResultCard() {
    ResultCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = NeonVioletLight,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.no_analysis_result),
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatVlt(vlt: Double): String =
    if (vlt % 1.0 == 0.0) vlt.toInt().toString() else "%.1f".format(vlt)
