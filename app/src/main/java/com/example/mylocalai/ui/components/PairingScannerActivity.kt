package com.example.mylocalai.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import com.example.mylocalai.BuildConfig
import com.example.mylocalai.R
import com.example.mylocalai.data.remote.RetrofitClient
import com.example.mylocalai.util.PairingInfo
import com.example.mylocalai.util.PairingQrParser
import com.example.mylocalai.ui.theme.AppTokens
import com.example.mylocalai.util.QrFrameDecoder
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Scans the bridge-hosted pairing QR (or accepts a manual code) and returns the verified endpoints. */
class PairingScannerActivity : ComponentActivity() {

    companion object {
        const val EXTRA_BRIDGE = "pair_bridge"
        const val EXTRA_PORTAL = "pair_portal"
        const val EXTRA_PURE_CHAT = "pair_pure_chat"
        const val EXTRA_CODE = "pair_code"
        const val EXTRA_INITIAL_BRIDGE = "pair_initial_bridge"
    }

    private lateinit var previewView: PreviewView
    private lateinit var codeInput: EditText
    private var cameraExecutor: ExecutorService? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var handled = false
    private val client = OkHttpClient()

    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else Toast.makeText(this, R.string.pair_camera_denied, Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val minTarget = (48 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(AppTokens.BgDeep.toArgb())
            setPadding(pad, pad, pad, pad)
        }
        val title = TextView(this).apply {
            text = getString(R.string.pair_title)
            textSize = 20f
            setTextColor(AppTokens.TextBase.toArgb())
            setPadding(0, 0, 0, pad / 2)
        }
        val hint = TextView(this).apply {
            text = getString(R.string.pair_hint)
            textSize = 13f
            setTextColor(AppTokens.TextMuted.toArgb())
            setPadding(0, 0, 0, pad / 2)
        }
        previewView = PreviewView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
        val manualLabel = TextView(this).apply {
            text = getString(R.string.pair_manual_label)
            textSize = 13f
            setTextColor(AppTokens.TextMuted.toArgb())
            setPadding(0, pad / 2, 0, pad / 4)
        }
        val manualRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        codeInput = EditText(this).apply {
            setHint(getString(R.string.pair_code_hint))
            contentDescription = getString(R.string.pair_cd_code)
            isSingleLine = true
            minHeight = minTarget
            setTextColor(AppTokens.TextBase.toArgb())
            setHintTextColor(AppTokens.TextDisabled.toArgb())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val verifyBtn = Button(this).apply {
            text = getString(R.string.pair_connect)
            minHeight = minTarget
        }
        manualRow.addView(codeInput)
        manualRow.addView(verifyBtn)
        verifyBtn.setOnClickListener {
            val code = codeInput.text.toString().trim().uppercase()
            if (code.length != 8) {
                Toast.makeText(this, R.string.pair_code_error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            verifyCode(initialBridge(), code)
        }
        root.addView(title); root.addView(hint); root.addView(previewView)
        root.addView(manualLabel); root.addView(manualRow)
        setContentView(root)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun initialBridge(): String {
        val extra = intent?.getStringExtra(EXTRA_INITIAL_BRIDGE)?.trim().orEmpty()
        val raw = extra.ifBlank { BuildConfig.REMOTE_API_BASE_URL.trim() }
        return raw.trimEnd('/').takeIf { PairingQrParser.isAllowedUrl(it) }
            ?: BuildConfig.REMOTE_API_BASE_URL.trim().trimEnd('/')
    }

    @androidx.camera.core.ExperimentalGetImage
    private fun startCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) return
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val executor = Executors.newSingleThreadExecutor().also { cameraExecutor = it }
                val analyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(executor) { image -> analyzeFrame(image) }
                    }
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analyzer)
            } catch (e: Exception) {
                Toast.makeText(this, R.string.pair_camera_unavailable, Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @androidx.camera.core.ExperimentalGetImage
    private fun analyzeFrame(image: ImageProxy) {
        try {
            if (handled) return
            val media = image.image ?: return
            val plane = media.planes.firstOrNull() ?: return
            val decoded = QrFrameDecoder.decodeYPlane(
                plane.buffer,
                media.width,
                media.height,
                plane.rowStride,
                plane.pixelStride,
            ) ?: return
            val info = PairingQrParser.parseQr(decoded) ?: return
            handled = true
            runOnUiThread {
                cameraProvider?.unbindAll()
                confirmAndVerify(info)
            }
        } finally {
            image.close()
        }
    }

    private fun restartCamera() {
        handled = false
        startCamera()
    }

    private fun confirmAndVerify(info: PairingInfo) {
        android.app.AlertDialog.Builder(this)
            .setTitle(R.string.pair_confirm_title)
            .setMessage(getString(R.string.pair_confirm_message, info.bridge, info.portal))
            .setPositiveButton(R.string.pair_connect) { _, _ -> verifyCode(info.bridge, info.code) }
            .setNegativeButton(R.string.dialog_cancel) { _, _ ->
                Toast.makeText(this, R.string.pair_scan_cancelled, Toast.LENGTH_SHORT).show()
                restartCamera()
            }
            .setOnCancelListener { restartCamera() }
            .show()
    }

    private fun verifyCode(bridge: String, code: String) {
        CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val payload = JSONObject().put("code", code).toString()
                        .toRequestBody("application/json".toMediaType())
                    val request = Request.Builder().url("$bridge/api/pair/verify").post(payload).apply {
                        RetrofitClient.tokenFor(bridge)?.let { header("X-Bridge-Token", it) }
                    }.build()
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string().orEmpty()
                        if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}: ${body.take(120)}")
                        PairingQrParser.parseVerifyResponse(body, code)
                            ?: throw IllegalStateException("Invalid pairing response")
                    }
                }
            }
            result.onSuccess { info ->
                setResult(Activity.RESULT_OK, Intent().apply {
                    putExtra(EXTRA_BRIDGE, info.bridge)
                    putExtra(EXTRA_PORTAL, info.portal)
                    putExtra(EXTRA_PURE_CHAT, info.pureChat)
                    putExtra(EXTRA_CODE, info.code)
                })
                finish()
            }.onFailure { e ->
                Toast.makeText(this@PairingScannerActivity, getString(R.string.pair_failed, e.message), Toast.LENGTH_LONG).show()
                restartCamera()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor?.shutdownNow()
    }
}
