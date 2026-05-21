package com.example.medaiassistant

import com.google.firebase.firestore.FirebaseFirestore

class MedicineRepository {

    private val db = FirebaseFirestore.getInstance()

    fun findMedicineByText(
        text: String,
        onSuccess: (MedicineInfo?) -> Unit,
        onError: (String) -> Unit
    ) {
        val normalizedInput = normalizeText(text)

        db.collection("medicines")
            .get()
            .addOnSuccessListener { result ->
                var foundMedicine: MedicineInfo? = null

                for (document in result.documents) {
                    val medicine = document.toObject(MedicineInfo::class.java)

                    if (medicine != null) {
                        val medicineName = normalizeText(medicine.name)

                        val nameMatched =
                            medicineName.isNotEmpty() && normalizedInput.contains(medicineName)

                        val keywordMatched = medicine.keywords.any { keyword ->
                            val normalizedKeyword = normalizeText(keyword)

                            normalizedKeyword.isNotEmpty() &&
                                    (
                                            normalizedInput.contains(normalizedKeyword) ||
                                                    normalizedKeyword.contains(normalizedInput)
                                            )
                        }

                        if (nameMatched || keywordMatched) {
                            foundMedicine = medicine
                            break
                        }
                    }
                }

                onSuccess(foundMedicine)
            }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Firebase bazadan ma’lumot olishda xatolik yuz berdi")
            }
    }

    private fun normalizeText(text: String): String {
        return text.lowercase()
            .replace("0", "o")
            .replace("1", "i")
            .replace("3", "e")
            .replace("5", "s")
            .replace("7", "t")
            .replace("ё", "е")
            .replace("і", "i")
            .replace("ı", "i")
            .replace("|", "i")
            .replace("!", "i")
            .replace("\n", " ")
            .replace("\t", " ")
            .replace(",", " ")
            .replace(".", " ")
            .replace("-", " ")
            .replace("_", " ")
            .replace(":", " ")
            .replace(";", " ")
            .replace("/", " ")
            .replace("\\", " ")
            .replace("(", " ")
            .replace(")", " ")
            .replace("[", " ")
            .replace("]", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}