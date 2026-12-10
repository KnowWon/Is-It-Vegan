package com.bluntsolutions.isitvegan

import android.widget.Button
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.DecoratedBarcodeView

class CustomCaptureActivity : CaptureActivity() {
    private lateinit var barcodeScannerView: DecoratedBarcodeView
    private lateinit var torchButton: Button
    private var isTorchOn = false

    override fun initializeContent(): DecoratedBarcodeView {
        setContentView(R.layout.custom_capture)
        barcodeScannerView = findViewById(R.id.zxing_barcode_scanner)
        torchButton = findViewById(R.id.btn_torch)

        // Ensure torch is off by default
        barcodeScannerView.setTorchOff()
        torchButton.text = getString(R.string.torch_on)

        barcodeScannerView.setTorchListener(object : DecoratedBarcodeView.TorchListener {
            override fun onTorchOn() {
                isTorchOn = true
                torchButton.text = getString(R.string.torch_off)
            }

            override fun onTorchOff() {
                isTorchOn = false
                torchButton.text = getString(R.string.torch_on)
            }
        })

        torchButton.setOnClickListener {
            if (isTorchOn) {
                barcodeScannerView.setTorchOff()
            } else {
                barcodeScannerView.setTorchOn()
            }
        }

        return barcodeScannerView
    }
}
