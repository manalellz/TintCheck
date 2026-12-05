package com.example.tintvision.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tintvision.R
import com.example.tintvision.ui.theme.Background
import com.example.tintvision.ui.theme.NeonPurpleBright
import com.example.tintvision.ui.theme.NeonViolet
import com.example.tintvision.ui.theme.NeonVioletLight
import com.example.tintvision.ui.viewmodel.TintAnalysisViewModel

@Composable
fun CaptureScreen(
    viewModel: TintAnalysisViewModel,
    onImageCaptured: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isFlashOn by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap?.let { b ->
                    viewModel.setCapturedImage(b)
                    onImageCaptured()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun captureSampleBitmap(): Bitmap {
        val width = 600
        val height = 800
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint()
        paint.color = android.graphics.Color.DKGRAY
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.color = android.graphics.Color.BLACK
        paint.alpha = 180
        canvas.drawRoundRect(100f, 200f, 500f, 600f, 30f, 30f, paint)
        return bitmap
    }

    val scanTransition = rememberInfiniteTransition(label = "scanner")
    val scanProgress by scanTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanProgress"
    )
    val cornerAlpha by scanTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cornerAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF08040F), Color(0xFF030207), Color(0xFF090414))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-170).dp)
                .size(420.dp)
                .background(
                    Brush.radialGradient(
                        listOf(NeonPurpleBright.copy(alpha = 0.19f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 190.dp)
                .size(400.dp)
                .background(
                    Brush.radialGradient(
                        listOf(NeonViolet.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC140D20))
                        .border(1.dp, NeonViolet.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.tint_scanner),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NeonVioletLight, NeonPurpleBright)
                                )
                            )
                    )
                }

                IconButton(
                    onClick = { isFlashOn = !isFlashOn },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC140D20))
                        .border(
                            1.dp,
                            if (isFlashOn) NeonVioletLight else NeonViolet.copy(alpha = 0.65f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = stringResource(R.string.flash),
                        tint = if (isFlashOn) NeonVioletLight else Color.White
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(NeonVioletLight, CircleShape)
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = stringResource(R.string.position_window_in_frame),
                    color = Color(0xFFD8CDE8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(12.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val frameShape = RoundedCornerShape(30.dp)
                val frameHeight = maxHeight
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(24.dp, frameShape)
                        .clip(frameShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF160D24), Color(0xFF08050F), Color(0xFF12091E))
                            )
                        )
                        .border(
                            1.5.dp,
                            Brush.linearGradient(
                                listOf(
                                    NeonVioletLight.copy(alpha = 0.95f),
                                    NeonPurpleBright.copy(alpha = 0.65f),
                                    NeonViolet.copy(alpha = 0.9f)
                                )
                            ),
                            frameShape
                        )
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val gridColor = NeonVioletLight.copy(alpha = 0.075f)
                        val stepX = size.width / 3f
                        val stepY = size.height / 4f
                        for (index in 1..2) {
                            drawLine(
                                gridColor,
                                androidx.compose.ui.geometry.Offset(stepX * index, 0f),
                                androidx.compose.ui.geometry.Offset(stepX * index, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        for (index in 1..3) {
                            drawLine(
                                gridColor,
                                androidx.compose.ui.geometry.Offset(0f, stepY * index),
                                androidx.compose.ui.geometry.Offset(size.width, stepY * index),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterCenterFocus,
                            contentDescription = stringResource(R.string.target_window),
                            tint = NeonVioletLight,
                            modifier = Modifier.size(66.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.position_window_in_frame),
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    ScanningCorners(
                        modifier = Modifier.fillMaxSize(),
                        alpha = cornerAlpha
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = frameHeight * scanProgress)
                            .fillMaxWidth(0.82f)
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        NeonViolet.copy(alpha = 0.75f),
                                        NeonVioletLight,
                                        Color.White.copy(alpha = 0.8f),
                                        NeonVioletLight,
                                        NeonViolet.copy(alpha = 0.75f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 30.dp)
                    .padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScannerSideButton(
                    icon = Icons.Default.PhotoLibrary,
                    description = stringResource(R.string.gallery),
                    onClick = { galleryLauncher.launch("image/*") }
                )

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .shadow(20.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(NeonVioletLight, NeonPurpleBright, NeonViolet)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .clickable {
                            val sample = captureSampleBitmap()
                            viewModel.setCapturedImage(sample)
                            onImageCaptured()
                        }
                        .padding(7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF0A0611))
                            .border(2.dp, NeonVioletLight.copy(alpha = 0.9f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFF32114D), Color(0xFF13091E))
                                )
                            )
                    )
                }

                ScannerSideButton(
                    icon = Icons.Default.Cameraswitch,
                    description = stringResource(R.string.switch_camera),
                    onClick = {
                        val sample = captureSampleBitmap()
                        viewModel.setCapturedImage(sample)
                        onImageCaptured()
                    }
                )
            }
        }
    }
}

@Composable
private fun ScannerSideButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(56.dp)
            .shadow(12.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xE8150C24))
            .border(1.2.dp, NeonViolet.copy(alpha = 0.75f), CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = NeonVioletLight,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ScanningCorners(
    modifier: Modifier = Modifier,
    alpha: Float
) {
    Canvas(modifier = modifier.padding(15.dp)) {
        val color = NeonVioletLight.copy(alpha = alpha)
        val cornerLength = 28.dp.toPx()
        val strokeWidth = 3.dp.toPx()
        val inset = strokeWidth / 2f

        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(inset, inset + cornerLength),
            androidx.compose.ui.geometry.Offset(inset, inset),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(inset, inset),
            androidx.compose.ui.geometry.Offset(inset + cornerLength, inset),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width - inset - cornerLength, inset),
            androidx.compose.ui.geometry.Offset(size.width - inset, inset),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width - inset, inset),
            androidx.compose.ui.geometry.Offset(size.width - inset, inset + cornerLength),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(inset, size.height - inset - cornerLength),
            androidx.compose.ui.geometry.Offset(inset, size.height - inset),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(inset, size.height - inset),
            androidx.compose.ui.geometry.Offset(inset + cornerLength, size.height - inset),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(
                size.width - inset - cornerLength,
                size.height - inset
            ),
            androidx.compose.ui.geometry.Offset(size.width - inset, size.height - inset),
            strokeWidth
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width - inset, size.height - inset),
            androidx.compose.ui.geometry.Offset(
                size.width - inset,
                size.height - inset - cornerLength
            ),
            strokeWidth
        )
    }
}
