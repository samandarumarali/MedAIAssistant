package com.example.medaiassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MedicineScannerActivity : AppCompatActivity() {

    private lateinit var btnBack: TextView
    private lateinit var btnTakePhoto: Button
    private lateinit var btnUploadImage: Button
    private lateinit var btnCheckMedicine: Button
    private lateinit var btnRestartCamera: Button

    private lateinit var previewView: PreviewView
    private lateinit var imgMedicine: ImageView
    private lateinit var tvCameraPlaceholder: TextView
    private lateinit var tvOcrText: TextView
    private lateinit var etMedicineName: EditText

    private lateinit var tvResultTitle: TextView
    private lateinit var tvOriginalLabel: TextView
    private lateinit var tvFakeLabel: TextView
    private lateinit var tvManufacturer: TextView
    private lateinit var tvSerialNumber: TextView
    private lateinit var tvUseInfo: TextView
    private lateinit var tvSideEffects: TextView

    private lateinit var progressOriginal: ProgressBar
    private lateinit var progressFake: ProgressBar

    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    private val medicineRepository = MedicineRepository()
    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                showCapturedImage(uri)
                recognizeTextFromUri(uri)
            } else {
                Toast.makeText(this, "Rasm tanlanmadi", Toast.LENGTH_SHORT).show()
            }
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(this, "Kamera uchun ruxsat berilmadi", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medicine_scanner)

        cameraExecutor = Executors.newSingleThreadExecutor()

        bindViews()
        setupClicks()
        checkCameraPermissionAndStart()
    }

    private fun bindViews() {
        btnBack = findViewById(R.id.btnBack)
        btnTakePhoto = findViewById(R.id.btnTakePhoto)
        btnUploadImage = findViewById(R.id.btnUploadImage)
        btnCheckMedicine = findViewById(R.id.btnCheckMedicine)
        btnRestartCamera = findViewById(R.id.btnRestartCamera)

        previewView = findViewById(R.id.previewView)
        imgMedicine = findViewById(R.id.imgMedicine)
        tvCameraPlaceholder = findViewById(R.id.tvCameraPlaceholder)
        tvOcrText = findViewById(R.id.tvOcrText)
        etMedicineName = findViewById(R.id.etMedicineName)

        tvResultTitle = findViewById(R.id.tvResultTitle)
        tvOriginalLabel = findViewById(R.id.tvOriginalLabel)
        tvFakeLabel = findViewById(R.id.tvFakeLabel)
        tvManufacturer = findViewById(R.id.tvManufacturer)
        tvSerialNumber = findViewById(R.id.tvSerialNumber)
        tvUseInfo = findViewById(R.id.tvUseInfo)
        tvSideEffects = findViewById(R.id.tvSideEffects)

        progressOriginal = findViewById(R.id.progressOriginal)
        progressFake = findViewById(R.id.progressFake)
    }

    private fun setupClicks() {
        btnBack.setOnClickListener {
            finish()
        }

        btnTakePhoto.setOnClickListener {
            takePhoto()
        }

        btnUploadImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnRestartCamera.setOnClickListener {
            imgMedicine.visibility = View.GONE
            previewView.visibility = View.VISIBLE
            tvCameraPlaceholder.text = ""
            startCamera()
        }

        btnCheckMedicine.setOnClickListener {
            val medicineName = etMedicineName.text.toString().trim()

            if (medicineName.isEmpty()) {
                Toast.makeText(this, "Dori nomini kiriting yoki rasm yuklang", Toast.LENGTH_SHORT).show()
            } else {
                searchMedicineInFirebaseOrGoogleAI(
                    searchText = medicineName,
                    aiSearchName = medicineName
                )
            }
        }
    }

    private fun checkCameraPermissionAndStart() {
        val permission = Manifest.permission.CAMERA

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            permissionLauncher.launch(permission)
        }
    }

    private fun startCamera() {
        tvCameraPlaceholder.text = "Orqa kamera ochilmoqda..."

        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder()
                    .build()
                    .also { previewUseCase ->
                        previewUseCase.setSurfaceProvider(previewView.surfaceProvider)
                    }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                tvCameraPlaceholder.text = ""

            } catch (e: Exception) {
                tvCameraPlaceholder.text = "Kamera ochilmadi"
                Toast.makeText(
                    this,
                    "Kamerani ishga tushirishda xatolik: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val capture = imageCapture

        if (capture == null) {
            Toast.makeText(this, "Kamera hali tayyor emas", Toast.LENGTH_SHORT).show()
            return
        }

        val photoFile = File(
            externalCacheDir ?: cacheDir,
            "medicine_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    showCapturedImage(savedUri)
                    recognizeTextFromUri(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(
                        this@MedicineScannerActivity,
                        "Rasm olishda xatolik: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun showCapturedImage(uri: Uri) {
        imgMedicine.setImageURI(uri)
        imgMedicine.visibility = View.VISIBLE
        previewView.visibility = View.GONE
        tvCameraPlaceholder.text = ""
    }

    private fun recognizeTextFromUri(uri: Uri) {
        try {
            val image = InputImage.fromFilePath(this, uri)

            textRecognizer.process(image)
                .addOnSuccessListener { visionText ->
                    handleRecognizedText(visionText.text)
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(
                        this,
                        "Rasmdagi yozuv o‘qilmadi: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Rasmni o‘qishda xatolik: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun handleRecognizedText(text: String) {
        if (text.isBlank()) {
            tvOcrText.text =
                "Rasmdan yozuv topilmadi. Dori nomini pastdagi qidiruvga yozib tekshiring."

            clearResultForExternalSearch()
            Toast.makeText(this, "Rasmda yozuv topilmadi", Toast.LENGTH_SHORT).show()
            return
        }

        tvOcrText.text = "Rasmdan o‘qilgan yozuv:\n$text"

        showLoading()

        /*
            Muhim:
            Bu yerda OCR’dan chiqqan birinchi qatorni dori nomi deb olmaymiz.
            Avval butun OCR matn Firebase bazadagi keywords bilan tekshiriladi.
            Shunda rasmda ishlab chiqaruvchi, mg, batch, exp kabi yozuvlar ko‘p bo‘lsa ham,
            agar Firebase keywords ichida mos so‘z bo‘lsa, dori topiladi.
        */
        medicineRepository.findMedicineByText(
            text = text,
            onSuccess = { medicine ->
                if (medicine != null) {
                    etMedicineName.setText(medicine.name)

                    val serial = extractSerial(text, "Rasmda aniqlanmadi")

                    showResult(
                        title = medicine.name,
                        original = medicine.originalPercent,
                        fake = medicine.fakePercent,
                        manufacturer = medicine.manufacturer,
                        serial = serial,
                        useInfo = "Turi: ${medicine.type}\n\n" +
                                "Qo‘llanishi: ${medicine.useInfo}\n\n" +
                                "Ogohlantirish: ${medicine.warning}",
                        sideEffects = "Yon ta’siri: ${medicine.sideEffects}"
                    )
                } else {
                    val probableName = extractProbableMedicineName(text)
                    etMedicineName.setText(probableName)

                    clearResultForExternalSearch()

                    Toast.makeText(
                        this,
                        "Dori Firebase bazada topilmadi. Google AI Studio ochilmoqda...",
                        Toast.LENGTH_LONG
                    ).show()

                    openGoogleAIForMedicine(probableName)
                }
            },
            onError = { errorMessage ->
                clearResultForExternalSearch()
                tvResultTitle.text = "Firebase xatolik"
                tvUseInfo.text = "Firebase bilan bog‘lanishda muammo yuz berdi."
                tvSideEffects.text = errorMessage

                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun searchMedicineInFirebaseOrGoogleAI(
        searchText: String,
        aiSearchName: String
    ) {
        showLoading()

        medicineRepository.findMedicineByText(
            text = searchText,
            onSuccess = { medicine ->
                if (medicine != null) {
                    val serial = extractSerial(searchText, "Rasmda aniqlanmadi")

                    showResult(
                        title = medicine.name,
                        original = medicine.originalPercent,
                        fake = medicine.fakePercent,
                        manufacturer = medicine.manufacturer,
                        serial = serial,
                        useInfo = "Turi: ${medicine.type}\n\n" +
                                "Qo‘llanishi: ${medicine.useInfo}\n\n" +
                                "Ogohlantirish: ${medicine.warning}",
                        sideEffects = "Yon ta’siri: ${medicine.sideEffects}"
                    )
                } else {
                    val probableName = if (aiSearchName.isNotBlank()) {
                        aiSearchName
                    } else {
                        extractProbableMedicineName(searchText)
                    }

                    clearResultForExternalSearch()

                    Toast.makeText(
                        this,
                        "Dori Firebase bazada topilmadi. Google AI Studio ochilmoqda...",
                        Toast.LENGTH_LONG
                    ).show()

                    openGoogleAIForMedicine(probableName)
                }
            },
            onError = { errorMessage ->
                clearResultForExternalSearch()

                tvResultTitle.text = "Firebase xatolik"
                tvUseInfo.text =
                    "Firebase bilan bog‘lanishda muammo yuz berdi. Internet, google-services.json, Gradle sozlamalari yoki Firestore Rules qismini tekshiring."
                tvSideEffects.text = errorMessage

                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun extractProbableMedicineName(text: String): String {
        val blockedWords = listOf(
            "mg", "ml", "g", "kg",
            "tablet", "tablets", "tab", "tabs",
            "caps", "capsule", "capsules",
            "date", "exp", "expiry", "mfg",
            "serial", "series", "batch", "lot",
            "use", "before", "after", "storage",
            "temperature", "manufactured", "manufacturer",
            "composition", "dosage", "uzbekistan",
            "india", "pvt", "ltd", "pharma",
            "healthcare", "for", "oral", "only",
            "keep", "children", "warning", "sodium",
            "paracetamol", "diclofenac", "tabletkalari",
            "film", "coated", "coating", "blister"
        )

        val cleanedLines = text.lines()
            .map { it.trim() }
            .filter { line ->
                val lower = line.lowercase()

                line.length in 3..35 &&
                        line.any { it.isLetter() } &&
                        blockedWords.none { blocked -> lower.contains(blocked) }
            }

        val bestLine = cleanedLines
            .maxByOrNull { line ->
                var score = 0
                val lower = line.lowercase()

                if (line.any { it.isLetter() }) score += 2
                if (line.length in 4..18) score += 3
                if (!line.contains(" ")) score += 2
                if (line.firstOrNull()?.isUpperCase() == true) score += 1
                if (lower.count { it.isDigit() } == 0) score += 1
                if (lower.contains("®") || lower.contains("™")) score += 2

                score
            }

        if (!bestLine.isNullOrBlank()) {
            return cleanMedicineName(bestLine)
        }

        val fallback = text.lines()
            .map { it.trim() }
            .firstOrNull { it.length >= 3 }

        return fallback?.let { cleanMedicineName(it) } ?: "Noma’lum dori"
    }

    private fun cleanMedicineName(rawName: String): String {
        return rawName
            .replace("®", "")
            .replace("™", "")
            .replace("©", "")
            .replace(Regex("[^A-Za-zА-Яа-яЁёЎўҚқҒғҲҳІі0-9\\s-]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun openGoogleAIForMedicine(medicineName: String) {
        val cleanName = medicineName.trim()

        if (cleanName.isEmpty() || cleanName == "Noma’lum dori") {
            Toast.makeText(
                this,
                "Dori nomi aniqlanmadi. Nomini qo‘lda yozib qidiring.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val prompt = """
            $cleanName dori haqida ishonchli va oddiy tilda ma’lumot ber.

            Quyidagilarni alohida tushuntir:
            1. Bu dori nima uchun ishlatiladi?
            2. Tarkibi qanday bo‘lishi mumkin?
            3. Yon ta’sirlari qanday?
            4. Kimlar ehtiyot bo‘lishi kerak?
            5. Shifokor yoki farmatsevtga qachon murojaat qilish kerak?

            Muhim:
            - Yakuniy tashxis yoki davolash ko‘rsatmasi bermagin.
            - Ma’lumot maslahat xarakterida bo‘lsin.
            - Dori qabul qilishdan oldin shifokor yoki farmatsevt bilan maslahatlashish kerakligini eslat.
        """.trimIndent()

        val encodedPrompt = URLEncoder.encode(prompt, "UTF-8")
        val url = "https://aistudio.google.com/prompts/new_chat?prompt=$encodedPrompt"

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    private fun showLoading() {
        tvResultTitle.text = "Firebase bazadan qidirilmoqda..."
        tvOriginalLabel.text = ""
        tvFakeLabel.text = ""
        tvManufacturer.text = ""
        tvSerialNumber.text = ""
        tvUseInfo.text = "Iltimos, kuting. Dori Firebase bazadan tekshirilmoqda..."
        tvSideEffects.text = ""

        progressOriginal.progress = 0
        progressFake.progress = 0
    }

    private fun clearResultForExternalSearch() {
        tvResultTitle.text = "Dori Firebase bazada topilmadi"
        tvOriginalLabel.text = ""
        tvFakeLabel.text = ""
        tvManufacturer.text = ""
        tvSerialNumber.text = ""
        tvUseInfo.text = "Ilova ushbu dori nomi bo‘yicha Google AI Studio’da savol ochadi."
        tvSideEffects.text =
            "Google AI bergan ma’lumotni ham shifokor yoki farmatsevt maslahati bilan tekshiring."

        progressOriginal.progress = 0
        progressFake.progress = 0
    }

    private fun extractSerial(text: String, defaultValue: String): String {
        val regex = Regex("""\b[A-Z]{1,5}\d{2,6}[A-Z0-9]{0,5}\b""")
        val match = regex.find(text.uppercase())
        return match?.value ?: defaultValue
    }

    private fun showResult(
        title: String,
        original: Int,
        fake: Int,
        manufacturer: String,
        serial: String,
        useInfo: String,
        sideEffects: String
    ) {
        tvResultTitle.text = title
        tvOriginalLabel.text = "Original ehtimoli: $original%"
        tvFakeLabel.text = "Fake ehtimoli: $fake%"
        tvManufacturer.text = "Ishlab chiqaruvchi: $manufacturer"
        tvSerialNumber.text = "Seriya raqami: $serial"
        tvUseInfo.text = useInfo
        tvSideEffects.text = sideEffects

        progressOriginal.progress = original
        progressFake.progress = fake
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}