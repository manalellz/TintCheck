package com.example.tintvision.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tintvision.data.model.ScanRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TintAnalysisViewModel : ViewModel() {

    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _lastScan = MutableStateFlow<ScanRecord?>(null)
    val lastScan: StateFlow<ScanRecord?> = _lastScan.asStateFlow()

    private val _scanHistory = MutableStateFlow<List<ScanRecord>>(emptyList())
    val scanHistory: StateFlow<List<ScanRecord>> = _scanHistory.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _currentAnalysisResult = MutableStateFlow<ScanRecord?>(null)
    val currentAnalysisResult: StateFlow<ScanRecord?> = _currentAnalysisResult.asStateFlow()

    private val _legalThreshold = MutableStateFlow(30.0f)
    val legalThreshold: StateFlow<Float> = _legalThreshold.asStateFlow()

    fun setCapturedImage(bitmap: Bitmap) {
        _capturedBitmap.value = bitmap
    }

    fun setLegalThreshold(threshold: Float) {
        _legalThreshold.value = threshold
    }

    fun analyzeImage(bitmap: Bitmap? = _capturedBitmap.value, onComplete: () -> Unit = {}) {
        _isAnalyzing.value = true
        viewModelScope.launch {
            delay(2000L) // Simulate AI analysis computation
            val targetBitmap = bitmap ?: _capturedBitmap.value
            val vlt = (20..75).random() + (0..9).random() / 10.0
            val isLegal = vlt >= _legalThreshold.value
            val status = if (isLegal) "Legal Tint (Passed)" else "Dark Tint (Warning)"
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            val record = ScanRecord(
                status = status,
                formattedDate = currentDate,
                vltPercentage = Math.round(vlt * 10.0) / 10.0,
                uvProtection = (95..99).random().toDouble(),
                irrPercentage = (70..90).random().toDouble(),
                isLegal = isLegal,
                capturedImage = targetBitmap
            )

            _currentAnalysisResult.value = record
            _lastScan.value = record
            _scanHistory.value = listOf(record) + _scanHistory.value
            _isAnalyzing.value = false
            onComplete()
        }
    }
}
