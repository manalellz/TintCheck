package com.example.tintvision.data.model

import android.graphics.Bitmap
import java.util.UUID

data class ScanRecord(
    val id: String = UUID.randomUUID().toString(),
    val status: String = "Passed",
    val formattedDate: String = "",
    val vltPercentage: Double = 35.0,
    val uvProtection: Double = 99.0,
    val irrPercentage: Double = 80.0,
    val isLegal: Boolean = true,
    val capturedImage: Bitmap? = null,
    val notes: String = ""
)
