package com.bluntsolutions.isitvegan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.bluntsolutions.isitvegan.ui.screen.HomeScreen
import com.bluntsolutions.isitvegan.ui.screen.ProductDetailScreen
import com.bluntsolutions.isitvegan.ui.theme.IsItVeganTheme
import com.bluntsolutions.isitvegan.viewmodel.MainViewModel
import com.bluntsolutions.isitvegan.viewmodel.UiState
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            viewModel.fetchProduct(result.contents, result.formatName)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startScan()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IsItVeganTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val state = viewModel.uiState) {
                        is UiState.Success -> {
                            ProductDetailScreen(
                                product = state.product,
                                barcode = state.barcode,
                                onBack = { viewModel.resetState() }
                            )
                        }
                        else -> {
                            HomeScreen(
                                manualBarcode = viewModel.manualBarcode,
                                onManualBarcodeChange = { viewModel.manualBarcode = it },
                                onStartScan = { checkAndStartScan() },
                                onSearchManual = { barcode -> viewModel.fetchProduct(barcode) },
                                isLoading = state is UiState.Loading,
                                errorMessage = (state as? UiState.Error)?.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkAndStartScan() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startScan()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun startScan() {
        val options = ScanOptions().apply {
            setPrompt("Scan a food product barcode")
            setBeepEnabled(true)
            setOrientationLocked(false)
            setBarcodeImageEnabled(true)
            setTorchEnabled(false)
            setCaptureActivity(CustomCaptureActivity::class.java)
        }
        scanLauncher.launch(options)
    }
}
