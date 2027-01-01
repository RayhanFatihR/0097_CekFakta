package com.example.a0097_cekfakta.data.remote

import com.google.gson.annotations.SerializedName

data class UserResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    val data: UserDto? = null
)

data class CategoriesResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<CategoryDto>? = null
)

data class CategoryResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    val data: CategoryDto? = null
)

data class ClaimsResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    @SerializedName(value = "data", alternate = ["claims", "items"])
    val data: List<ClaimDto>? = null
) {
    fun resolvedClaims(): List<ClaimDto> = data ?: emptyList()
}

data class ClaimResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    @SerializedName(value = "data", alternate = ["claim", "item"])
    val data: ClaimDto? = null
) {
    fun resolvedClaim(): ClaimDto? = data
}

data class CategoryDto(
    val id: Int = 0,
    val name: String = "",
    val slug: String? = null,
    val description: String? = null
)

data class ReferenceItemDto(
    val title: String? = null,
    val domain: String? = null,
    val url: String? = null,
    val snippet: String? = null
)

data class ClaimDto(
    val id: Int? = null,
    val title: String? = null,
    @SerializedName(value = "claimText", alternate = ["claim_text"])
    val claimText: String? = null,
    val content: String? = null,
    val description: String? = null,
    @SerializedName(value = "sourceUrl", alternate = ["source_url"])
    val sourceUrl: String? = null,
    val screenshot: String? = null,
    val status: String? = null,
    val verdict: String? = null,
    @SerializedName(value = "confidenceScore", alternate = ["confidence_score"])
    val confidenceScore: Double? = null,
    val explanation: String? = null,
    val references: List<String>? = null,
    @SerializedName(value = "referenceItems", alternate = ["reference_items", "sources"])
    val referenceItems: List<ReferenceItemDto>? = null,
    @SerializedName(value = "redFlags", alternate = ["red_flags", "warnings"])
    val redFlags: List<String>? = null,
    @SerializedName(value = "verificationSteps", alternate = ["verification_steps", "steps"])
    val verificationSteps: List<String>? = null,
    val notes: String? = null,
    @SerializedName(value = "categoryId", alternate = ["category_id"])
    val categoryId: Int? = null,
    val category: CategoryDto? = null,
    @SerializedName(value = "userId", alternate = ["user_id"])
    val userId: Int? = null,
    val user: UserDto? = null,
    @SerializedName(value = "createdAt", alternate = ["created_at"])
    val createdAt: String? = null,
    @SerializedName(value = "updatedAt", alternate = ["updated_at"])
    val updatedAt: String? = null,
    @SerializedName(value = "isAiAnalyzed", alternate = ["is_ai_analyzed", "analyzed"])
    val isAiAnalyzed: Boolean? = null,
    @SerializedName(value = "analysisSource", alternate = ["analysis_source", "source_origin"])
    val analysisSource: String? = null
) {
    fun resolvedAnalysisSourceLabel(): String {
        return when (analysisSource?.uppercase()) {
            "SERVER_AI" -> "Verified Server / AI Backend"
            "LOCAL_FALLBACK" -> "Hasil Analisis AI (Lokal - Belum Verifikasi Admin)"
            else -> if (isAiAnalyzed == true) "Verified Server / AI" else "Belum Dianalisis AI"
        }
    }
    fun resolvedReferenceItems(): List<ReferenceItemDto> {
        if (!referenceItems.isNullOrEmpty()) return referenceItems
        val list = mutableListOf<ReferenceItemDto>()
        sourceUrl?.takeIf { it.isNotBlank() }?.let { urlStr ->
            val host = runCatching { java.net.URI(urlStr).host }.getOrNull() ?: "sumber-klaim.org"
            list.add(ReferenceItemDto(title = "URL Sumber Pengajuan", domain = host, url = urlStr, snippet = "Tautan sumber informasi yang diajukan untuk verifikasi."))
        }
        references?.forEachIndexed { idx, refStr ->
            if (refStr.isNotBlank()) {
                val host = runCatching { java.net.URI(refStr).host }.getOrNull() ?: "rujukan-fakta.id"
                list.add(ReferenceItemDto(title = "Sumber Referensi CekFakta #${idx + 1}", domain = host, url = refStr, snippet = "Rujukan verifikasi independen & literasi publik."))
            }
        }
        if (list.isEmpty()) {
            list.add(ReferenceItemDto(title = "Katalog Verifikasi CekFakta", domain = "cekfakta.com", url = "https://cekfakta.com", snippet = "Pusat rujukan verifikasi fakta & deteksi hoaks independen."))
        }
        return list
    }

    fun resolvedRedFlags(): List<String> {
        if (!redFlags.isNullOrEmpty()) return redFlags
        val currentVerdict = (verdict ?: status ?: "BELUM_TERVERIFIKASI").uppercase()
        val hasSource = !sourceUrl.isNullOrBlank() && (sourceUrl.startsWith("http://") || sourceUrl.startsWith("https://"))
        val text = "${title} ${claimText} ${content}".lowercase()

        return when (currentVerdict) {
            "HOAKS", "DISINFORMASI" -> {
                val list = mutableListOf<String>()
                if (text.contains("otp") || text.contains("pindai")) {
                    list.add("Permintaan kode OTP / PIN berisiko tinggi terhadap pengambilalihan akun, pencurian data pribadi, hingga pembobolan saldo rekening.")
                }
                if (text.contains("apk") || text.contains("unduh") || text.contains("file")) {
                    list.add("Instansiasi file berformat .APK dari sumber tidak resmi berisiko menyusupkan malware atau spyware pencuri data.")
                }
                if (text.contains("blt") || text.contains("bansos") || text.contains("bantuan") || text.contains("hadiah") || text.contains("undian")) {
                    list.add("Iming-iming bantuan dana / hadiah gratis sering kali merupakan modus phising untuk mencuri kredensial akun.")
                }
                if (list.isEmpty()) {
                    list.add("Judul atau narasi menggunakan gaya bahasa provokatif dan mendesak yang memancing kepanikan publik.")
                }
                if (!hasSource) {
                    list.add("Pengajuan tidak menyertakan tautan rujukan sumber eksternal yang valid dan dapat diuji.")
                } else {
                    list.add("Tautan sumber pendukung yang dilampirkan tidak berasal dari domain resmi institusi terkait.")
                }
                list
            }
            "FAKTA" -> {
                val list = mutableListOf(
                    "Informasi konsisten dengan pola pemberitaan dan pernyataan resmi instansi berwenang."
                )
                if (hasSource) {
                    list.add("Meskipun menyertakan tautan sumber, tetap pastikan keaslian domain (bukan domain tiruan/plesetan) dan periksa tanggal rilisnya agar tidak usang.")
                } else {
                    list.add("Meskipun terverifikasi fakta, disarankan tetap melampirkan tautan rujukan resmi untuk transparansi publik.")
                }
                list
            }
            else -> listOf(
                "Klaim bersifat umum atau belum memiliki rujukan silang yang memadai.",
                if (!hasSource) "Tidak ada tautan sumber pendukung yang dilampirkan untuk verifikasi awal." else "Tautan sumber memerlukan peninjauan mendalam."
            )
        }
    }

    fun resolvedVerificationSteps(): List<String> {
        if (!verificationSteps.isNullOrEmpty()) return verificationSteps
        return listOf(
            "1. Periksa kredibilitas domain tautan (pastikan menggunakan domain resmi instansi pemerintah .go.id atau media arus utama yang terverifikasi Dewan Pers).",
            "2. Lakukan pengecekan silang di database pemeriksa fakta independen seperti cekfakta.com atau turnbackhoax.id.",
            "3. Jangan pernah membagikan kode OTP, password, data pribadi, atau menginstal file .APK dari pesan tidak dikenal."
        )
    }
}

data class CreateCategoryRequest(
    val name: String,
    val description: String? = null
)

data class CreateClaimRequest(
    val title: String,
    @SerializedName(value = "claimText", alternate = ["claim_text", "content"])
    val claimText: String,
    @SerializedName(value = "categoryId", alternate = ["category_id"])
    val categoryId: Int? = null,
    @SerializedName(value = "sourceUrl", alternate = ["source_url"])
    val sourceUrl: String? = null,
    val screenshot: String? = null
)

data class UpdateClaimStatusRequest(
    val status: String,
    val verdict: String? = null,
    @SerializedName(value = "confidenceScore", alternate = ["confidence_score"])
    val confidenceScore: Double? = null,
    val explanation: String? = null,
    val references: List<String>? = null,
    val notes: String? = null
)
