package com.example.medaiassistant

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class EasternMedicineActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var etSymptom: EditText
    private lateinit var btnSearchRemedy: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var tvResultTitle: TextView
    private lateinit var tvSymptomName: TextView
    private lateinit var tvRecommendedRemedy: TextView
    private lateinit var tvHowToUse: TextView
    private lateinit var tvWarning: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_eastern_medicine)

        bindViews()
        setupClicks()
    }

    private fun bindViews() {
        btnBack = findViewById(R.id.btnBack)
        etSymptom = findViewById(R.id.etSymptom)
        btnSearchRemedy = findViewById(R.id.btnSearchRemedy)
        progressBar = findViewById(R.id.progressBar)

        tvResultTitle = findViewById(R.id.tvResultTitle)
        tvSymptomName = findViewById(R.id.tvSymptomName)
        tvRecommendedRemedy = findViewById(R.id.tvRecommendedRemedy)
        tvHowToUse = findViewById(R.id.tvHowToUse)
        tvWarning = findViewById(R.id.tvWarning)
    }

    private fun setupClicks() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSearchRemedy.setOnClickListener {
            val symptom = etSymptom.text.toString().trim()

            if (symptom.isEmpty()) {
                etSymptom.error = "Simptom yozing: masalan, bosh og‘rig‘i"
                etSymptom.requestFocus()
                return@setOnClickListener
            }

            searchEasternMedicine(symptom)
        }
    }

    private fun searchEasternMedicine(symptom: String) {
        showLoading(true)

        Thread {
            val result = getLocalRemedy(symptom)

            runOnUiThread {
                showLoading(false)
                showResult(result)
            }
        }.start()
    }

    private fun getLocalRemedy(symptom: String): RemedyResult {
        val text = normalizeText(symptom)

        return when {
            text.contains("bosh") -> {
                RemedyResult(
                    symptomName = "Bosh og‘rig‘i",
                    recommended = "Yalpiz choyi, dam olish, yetarli suv ichish va tinch muhit.",
                    howToUse = "Yalpiz choyini iliq holatda ichish mumkin. Agar bosh og‘rig‘i charchoq, uyqusizlik yoki stress bilan bog‘liq bo‘lsa, tinch muhitda dam olish foydali bo‘lishi mumkin.",
                    warning = "Agar bosh og‘rig‘i kuchli bo‘lsa, tez-tez takrorlansa, ko‘ngil aynishi, ko‘rish xiralashishi yoki qon bosimi bilan birga bo‘lsa, shifokorga murojaat qiling."
                )
            }

            text.contains("oshqozon") || text.contains("qorin") -> {
                RemedyResult(
                    symptomName = "Oshqozon yoki qorin bezovtaligi",
                    recommended = "Yalpiz choyi, yengil ovqatlanish, iliq suv va dam olish.",
                    howToUse = "Yalpiz choyi ayrim hollarda hazm jarayonini yengillashtirishga yordam berishi mumkin. Yog‘li, achchiq va og‘ir ovqatlardan vaqtincha cheklanish tavsiya etiladi.",
                    warning = "Kuchli qorin og‘rig‘i, qayt qilish, isitma, qonli ich ketish yoki uzoq davom etgan og‘riqda darhol shifokorga murojaat qilish kerak."
                )
            }

            text.contains("tomoq") -> {
                RemedyResult(
                    symptomName = "Tomoq og‘rig‘i",
                    recommended = "Asal qo‘shilgan iliq choy, na’matak damlamasi va tomoqni iliq tutish.",
                    howToUse = "Iliq choyga oz miqdorda asal qo‘shib ichish tomoqni yumshatishi mumkin. Juda qaynoq ichimlik ichmaslik kerak.",
                    warning = "Agar tomoq og‘rig‘i 2–3 kundan ko‘p davom etsa, yuqori isitma yoki yutishda qiyinchilik bo‘lsa, shifokorga murojaat qiling."
                )
            }

            text.contains("shamollash") || text.contains("gripp") || text.contains("tumov") -> {
                RemedyResult(
                    symptomName = "Shamollash alomatlari",
                    recommended = "Na’matak damlamasi, zanjabil choyi, asal qo‘shilgan iliq ichimlik.",
                    howToUse = "Iliq suyuqlik ichish, dam olish va organizmni sovuqdan himoya qilish foydali. Na’matak damlamasi vitaminli ichimlik sifatida ishlatiladi.",
                    warning = "Yuqori isitma, nafas qisishi, kuchli holsizlik yoki uzoq davom etgan shamollashda shifokor ko‘rigidan o‘tish zarur."
                )
            }

            text.contains("yotal") || text.contains("yo‘tal") || text.contains("yo'tal") -> {
                RemedyResult(
                    symptomName = "Yo‘tal",
                    recommended = "Asal qo‘shilgan iliq choy, zanjabil choyi va tomoqni iliq tutish.",
                    howToUse = "Iliq ichimliklar tomoqni yumshatishga yordam berishi mumkin. Xonani nam va toza tutish ham foydali.",
                    warning = "Quruq yo‘tal uzoq davom etsa, balg‘amda qon bo‘lsa, ko‘krak og‘rig‘i yoki nafas qisishi bo‘lsa, shifokorga murojaat qiling."
                )
            }

            text.contains("kongil") || text.contains("ko‘ngil") || text.contains("ko'ngil") || text.contains("aynishi") -> {
                RemedyResult(
                    symptomName = "Ko‘ngil aynishi",
                    recommended = "Zanjabil choyi, oz-ozdan iliq suv ichish va og‘ir ovqatdan saqlanish.",
                    howToUse = "Zanjabil choyi xalq tabobatida ko‘ngil aynishida ishlatiladi. Ovqatni oz-ozdan, yengil shaklda iste’mol qilish tavsiya etiladi.",
                    warning = "Agar ko‘ngil aynishi homiladorlik, zaharlanish, kuchli qorin og‘rig‘i yoki qayt qilish bilan birga bo‘lsa, shifokorga murojaat qiling."
                )
            }

            text.contains("bel") -> {
                RemedyResult(
                    symptomName = "Bel og‘rig‘i",
                    recommended = "Iliq kompress, yengil dam olish va mushaklarni zo‘riqtirmaslik.",
                    howToUse = "Bel sohasiga iliq kompress qo‘yish ayrim hollarda mushak tarangligini kamaytirishga yordam berishi mumkin. Og‘ir yuk ko‘tarmaslik tavsiya etiladi.",
                    warning = "Bel og‘rig‘i oyoqqa tarqasa, uvishish, harakat cheklanishi yoki kuchli og‘riq bo‘lsa, shifokorga murojaat qiling."
                )
            }

            text.contains("tish") -> {
                RemedyResult(
                    symptomName = "Tish og‘rig‘i",
                    recommended = "Iliq suv bilan og‘izni chayish va tish shifokoriga murojaat qilish.",
                    howToUse = "Og‘iz gigiyenasiga e’tibor berish va juda sovuq yoki juda issiq mahsulotlardan saqlanish mumkin.",
                    warning = "Tish og‘rig‘i infektsiya belgisi bo‘lishi mumkin. Xalq tabobati vaqtinchalik yengillik berishi mumkin, lekin stomatolog ko‘rigi zarur."
                )
            }

            else -> {
                RemedyResult(
                    symptomName = symptom,
                    recommended = "Yalpiz choyi, na’matak damlamasi, asal qo‘shilgan iliq choy kabi umumiy xalq tabobati vositalari.",
                    howToUse = "Simptom aniq bo‘lmagani uchun umumiy yengil tavsiyalar ko‘rsatilmoqda. Ko‘proq dam olish, suv ichish va holatni kuzatish mumkin.",
                    warning = "Aniq simptom yoki kuchli og‘riq bo‘lsa, o‘zboshimchalik bilan davolanmang. Shifokor maslahatini oling."
                )
            }
        }
    }

    private fun normalizeText(input: String): String {
        return input
            .lowercase(Locale.getDefault())
            .replace("ʻ", "‘")
            .replace("'", "‘")
            .trim()
    }

    private fun showResult(result: RemedyResult) {
        tvResultTitle.visibility = View.VISIBLE

        tvSymptomName.text = "Simptom: ${result.symptomName}"
        tvRecommendedRemedy.text = "Tavsiya etiladigan tabiiy vosita:\n${result.recommended}"
        tvHowToUse.text = "Qo‘llash bo‘yicha umumiy izoh:\n${result.howToUse}"
        tvWarning.text = "Ehtiyot chorasi:\n${result.warning}"

        tvSymptomName.visibility = View.VISIBLE
        tvRecommendedRemedy.visibility = View.VISIBLE
        tvHowToUse.visibility = View.VISIBLE
        tvWarning.visibility = View.VISIBLE
    }

    private fun showLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnSearchRemedy.isEnabled = !isLoading
        btnSearchRemedy.text = if (isLoading) "Qidirilmoqda..." else "Tavsiya topish"
    }

    data class RemedyResult(
        val symptomName: String,
        val recommended: String,
        val howToUse: String,
        val warning: String
    )
}