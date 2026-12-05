package com.example.tintvision.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tintvision.R
import com.example.tintvision.ui.theme.DarkBackground
import com.example.tintvision.ui.theme.NeonPurpleBright
import com.example.tintvision.ui.theme.NeonViolet
import com.example.tintvision.ui.theme.NeonVioletLight
import com.example.tintvision.ui.viewmodel.TintAnalysisViewModel

private val HomeCard = Color(0xD9140924)
private val SoftText = Color(0xFFC9BEDD)

@Composable
fun HomeScreen(
    viewModel: TintAnalysisViewModel,
    onStartAnalysis: () -> Unit,
    onImageSelectedFromGallery: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToCompare: () -> Unit,
    onNavigateToAssistant: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToLastResult: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val lastScan by viewModel.lastScan.collectAsState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap?.let { image ->
                    viewModel.setCapturedImage(image)
                    onImageSelectedFromGallery()
                }
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF090414), Color(0xFF05020C), Color(0xFF080312))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 120.dp, y = (-90).dp)
                .size(330.dp)
                .background(
                    Brush.radialGradient(
                        listOf(NeonPurpleBright.copy(alpha = 0.2f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-150).dp, y = 110.dp)
                .size(340.dp)
                .background(
                    Brush.radialGradient(
                        listOf(NeonViolet.copy(alpha = 0.15f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { index ->
                        selectedTab = index
                        when (index) {
                            0 -> Unit
                            1 -> onStartAnalysis()
                            2 -> onNavigateToAssistant()
                            3 -> onNavigateToSettings()
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }

                item {
                    HomeHeader(
                        onOpenLastResult = onNavigateToLastResult
                    )
                }

                item { WelcomeSection() }

                item {
                    AnalysisCard(
                        onStartAnalysis = onStartAnalysis,
                        onUploadFromGallery = { galleryLauncher.launch("image/*") }
                    )
                }

                item {
                    QuickActionsSection(
                        onNavigateToHistory = onNavigateToHistory,
                        onStartAnalysis = onStartAnalysis,
                        onNavigateToStatistics = onNavigateToStatistics,
                        onNavigateToCompare = onNavigateToCompare
                    )
                }

                item {
                    LastAnalysisCard(
                        status = when {
                            lastScan == null -> stringResource(R.string.last_analysis)
                            lastScan!!.isLegal -> stringResource(R.string.passed_status)
                            else -> stringResource(R.string.warning_status)
                        },
                        date = lastScan?.formattedDate
                            ?: stringResource(R.string.no_scans_tap_to_scan),
                        vlt = lastScan?.vltPercentage,
                        onClick = {
                            if (lastScan != null) {
                                onNavigateToLastResult()
                            } else {
                                onStartAnalysis()
                            }
                        }
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onOpenLastResult: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenLastResult)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tint",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Check",
                    color = NeonViolet,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                color = SoftText,
                fontSize = 11.sp,
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
private fun WelcomeSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.tintcheck_car_detail),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .align(Alignment.BottomCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFF090414),
                        0.42f to Color(0xDD090414),
                        0.72f to Color(0x66090414),
                        1f to Color.Transparent
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.78f)
        ) {
            Text(
                text = stringResource(R.string.welcome_back) + " 👋",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.home_welcome_message),
                color = SoftText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun AnalysisCard(
    onStartAnalysis: () -> Unit,
    onUploadFromGallery: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xE8170A2A), Color(0xD40B061B), Color(0xE8130828))
                )
            )
            .border(
                1.2.dp,
                Brush.linearGradient(
                    listOf(NeonVioletLight, NeonPurpleBright.copy(alpha = 0.6f), NeonViolet)
                ),
                shape
            )
            .padding(17.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(listOf(NeonViolet, NeonPurpleBright))
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(R.string.ai_analysis),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(Modifier.height(15.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Color(0xA61B0A35))
                    .border(1.4.dp, NeonViolet.copy(alpha = 0.95f), RoundedCornerShape(19.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = NeonVioletLight,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.analyze_car_windows),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.ai_vlt_description),
                    color = SoftText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(Modifier.height(17.dp))

        Button(
            onClick = onStartAnalysis,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(horizontal = 18.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFD52CFF), Color(0xFF8A20FF), Color(0xFFB32CFF))
                        ),
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color(0xFF160421),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = stringResource(R.string.start_new_analysis),
                        color = Color(0xFF12031E),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color(0xFF160421),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = onUploadFromGallery,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(26.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                NeonViolet.copy(alpha = 0.8f)
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0x66130A25),
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(9.dp))
            Text(
                stringResource(R.string.upload_from_gallery),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickActionsSection(
    onNavigateToHistory: () -> Unit,
    onStartAnalysis: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToCompare: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(27.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.verticalGradient(listOf(NeonVioletLight, NeonPurpleBright))
                        )
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.quick_actions),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = stringResource(R.string.see_all),
                color = NeonVioletLight,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onNavigateToHistory)
                    .padding(horizontal = 3.dp, vertical = 5.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard(
                    title = stringResource(R.string.analyze),
                    subtitle = stringResource(R.string.start_analysis),
                    icon = Icons.Default.GraphicEq,
                    modifier = Modifier.weight(1f),
                    onClick = onStartAnalysis
                )
                QuickActionCard(
                    title = stringResource(R.string.history),
                    subtitle = stringResource(R.string.view_past_results),
                    icon = Icons.Default.History,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToHistory
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard(
                    title = stringResource(R.string.statistics),
                    subtitle = stringResource(R.string.your_insights),
                    icon = Icons.Default.BarChart,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToStatistics
                )
                QuickActionCard(
                    title = stringResource(R.string.compare_results),
                    subtitle = stringResource(R.string.compare_analyses),
                    icon = Icons.Default.Balance,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToCompare
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .height(82.dp)
            .shadow(10.dp, shape)
            .clip(shape)
            .background(HomeCard)
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(NeonViolet.copy(alpha = 0.95f), NeonPurpleBright.copy(alpha = 0.45f))
                ),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0x991B0B37))
                .border(1.dp, NeonViolet.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = NeonVioletLight,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(Modifier.width(9.dp))
        Column {
            Text(
                title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                color = SoftText,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LastAnalysisCard(
    status: String,
    date: String,
    vlt: Double?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HomeCard)
            .border(1.dp, NeonViolet.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeonViolet.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = NeonVioletLight,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    status,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    date,
                    color = SoftText,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val badgeShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = badgeShape,
                        ambientColor = NeonViolet.copy(alpha = 0.35f),
                        spotColor = NeonPurpleBright.copy(alpha = 0.3f)
                    )
                    .clip(badgeShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(NeonVioletLight, NeonViolet, Color(0xFF47117D))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.22f), badgeShape)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = vlt?.let {
                            "${it.toString().removeSuffix(".0")}%"
                        } ?: "—",
                        color = Color.White,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = "VLT",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = NeonVioletLight,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun BottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .shadow(18.dp, shape)
            .clip(shape)
            .background(Color(0xEF0C0619))
            .border(
                1.2.dp,
                Brush.horizontalGradient(
                    listOf(NeonVioletLight, NeonPurpleBright, NeonViolet)
                ),
                shape
            )
            .padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavBarItem(
            label = stringResource(R.string.home),
            icon = Icons.Default.Home,
            isSelected = selectedTab == 0,
            modifier = Modifier.weight(1f),
            onClick = { onTabSelected(0) }
        )
        NavBarItem(
            label = stringResource(R.string.analyze),
            icon = Icons.Default.CropFree,
            isSelected = selectedTab == 1,
            modifier = Modifier.weight(1f),
            onClick = { onTabSelected(1) }
        )
        NavBarItem(
            label = stringResource(R.string.ai_assistant),
            icon = Icons.Default.SmartToy,
            isSelected = selectedTab == 2,
            modifier = Modifier.weight(1f),
            onClick = { onTabSelected(2) }
        )
        NavBarItem(
            label = stringResource(R.string.settings),
            icon = Icons.Default.Settings,
            isSelected = selectedTab == 3,
            modifier = Modifier.weight(1f),
            onClick = { onTabSelected(3) }
        )
    }
}

@Composable
private fun NavBarItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val itemShape = RoundedCornerShape(23.dp)
    Column(
        modifier = modifier
            .height(66.dp)
            .clip(itemShape)
            .then(
                if (isSelected) {
                    Modifier.background(
                        Brush.verticalGradient(
                            listOf(NeonPurpleBright.copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) NeonVioletLight else SoftText,
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = if (isSelected) Color.White else SoftText,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
        if (isSelected) {
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(NeonVioletLight)
            )
        }
    }
}
