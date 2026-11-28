package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class RmePrinciple(
    val number: String,
    val title: String,
    val description: String
)

data class DataTableRow(
    val label: String,
    val value: String
)

data class FormalFormula(
    val title: String,
    val symbol: String,
    val formulaText: String,
    val explanation: String
)

data class GuidedCheckQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val rmeFeedback: String
)

enum class InteractiveExplorationType {
    BALANCE_AND_SORT_KB1,
    QUARTILE_DIVIDER_KB2,
    OUTLIER_IMPACT_KB3
}

data class LessonModule(
    val id: String,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    @DrawableRes val illustrationRes: Int,
    val illustrationContentDesc: String,
    val learningObjectives: List<String>,
    // Tahap 1: Masalah Kontekstual
    val contextTitle: String,
    val contextStory: String,
    val contextTableTitle: String,
    val contextTableHeaders: Pair<String, String>,
    val contextTableRows: List<DataTableRow>,
    val contextGuidingQuestion: String,
    // Tahap 2: Eksplorasi & Model Informal (Model of)
    val explorationTitle: String,
    val explorationPrompt: String,
    val explorationType: InteractiveExplorationType,
    val explorationData: List<Double>,
    val explorationUnit: String,
    // Tahap 3: Pemodelan Formal & Konsep (Model for)
    val formalIntro: String,
    val formulas: List<FormalFormula>,
    val workedExampleTitle: String,
    val workedExampleSteps: List<String>,
    // Tahap 4: Ayo Cek Pemahaman
    val guidedQuestions: List<GuidedCheckQuestion>
)

data class LabPreset(
    val id: String,
    val title: String,
    val unit: String,
    val contextDescription: String,
    val values: List<Double>
)

data class QuizQuestion(
    val id: Int,
    val topicTag: String,
    val questionText: String,
    val dataContext: String?,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GlossaryItem(
    val term: String,
    val category: String,
    val definition: String,
    val example: String
)

data class DeveloperInfo(
    val name: String,
    val nimLabel: String,
    val institution: String,
    val role: String,
    val focus: String
)

data class AppInfo(
    val appName: String,
    val subtitle: String,
    val curriculum: String,
    val approach: String,
    val description: String,
    val features: List<String>
)

object ModuleContentRepository {

    val capaianPembelajaran = "Pada akhir Fase D (Kelas VIII), peserta didik dapat merumuskan pertanyaan, mengumpulkan, menyajikan, dan menganalisis data untuk menjawab pertanyaan. Mereka dapat menggunakan ukuran pemusatan (mean, median, modus) dan ukuran penyebaran (jangkauan, kuartil, simpangan kuartil) untuk membandingkan dua kelompok data serta menafsirkan pengaruh perubahan data terhadap ukuran tersebut."

    val tujuanPembelajaranUmum = listOf(
        "Menjelaskan dan menentukan ukuran pemusatan data (mean, median, modus) dari masalah kontekstual sehari-hari.",
        "Menafsirkan rata-rata (mean) sebagai titik kesetimbangan dan pemerataan data melalui model visual.",
        "Menentukan ukuran penyebaran data (jangkauan, kuartil Q₁, Q₂, Q₃, jangkauan interkuartil, dan simpangan kuartil).",
        "Mengidentifikasi data pencilan (outlier) serta menganalisis pengaruhnya terhadap mean, median, dan jangkauan.",
        "Membandingkan dua kelompok data menggunakan ukuran pemusatan dan penyebaran untuk mengambil keputusan secara rasional."
    )

    val developerInfo = DeveloperInfo(
        name = "Ratna Nurjanah, S.Pd.",
        nimLabel = "NIM: A418260013 (Mahasiswa UMS)",
        institution = "Universitas Muhammadiyah Surakarta (UMS)",
        role = "Pengembang E-Modul Statistika Berorientasi RME",
        focus = "Pengembangan bahan ajar digital interaktif Matematika SMP Kelas VIII berbasis pendekatan Realistic Mathematics Education (RME)."
    )

    val appInfo = AppInfo(
        appName = "Statistika RME",
        subtitle = "E-Modul Matematika SMP/MTs Kelas VIII",
        curriculum = "Kurikulum Merdeka • Fase D (Elemen Analisis Data & Peluang)",
        approach = "Realistic Mathematics Education (RME / PMRI)",
        description = "E-Modul interaktif yang membimbing siswa memahami konsep pemusatan dan penyebaran data dari fenomena nyata di lingkungan sekitar menuju pemodelan matematika formal.",
        features = listOf(
            "3 Kegiatan Belajar berurutan dengan alur 4 tahap RME (Masalah Kontekstual, Eksplorasi Model Informal, Pemodelan Formal, dan Cek Pemahaman).",
            "Laboratorium Data Interaktif dengan grafik batang, titik kesetimbangan (fulcrum), serta diagram kotak-garis (box plot) secara real-time.",
            "Evaluasi Kompetensi 10 soal kontekstual lengkap dengan skor otomatis dan pembahasan langkah demi langkah.",
            "Glosarium istilah statistika, rangkuman rumus cepat, serta penyimpanan progres belajar di perangkat."
        )
    )

    val rmePrinciples = listOf(
        RmePrinciple("1", "Masalah Kontekstual", "Pembelajaran dimulai dari situasi nyata yang dekat dengan keseharian siswa SMP."),
        RmePrinciple("2", "Model Matematis", "Dari model situasi nyata (model of) menuju rumus formal matematika (model for)."),
        RmePrinciple("3", "Kontribusi Siswa", "Siswa aktif menyusun, menggeser, dan menguji data secara langsung di lab interaktif."),
        RmePrinciple("4", "Interaktivitas", "Diskusi ide, perbandingan strategi, dan umpan balik langsung di setiap tahap."),
        RmePrinciple("5", "Keterkaitan Konsep", "Mean, median, modus, dan kuartil saling terhubung untuk membaca cerita di balik data.")
    )

    val lessons = listOf(
        LessonModule(
            id = "kb1",
            numberLabel = "Kegiatan Belajar 1",
            title = "Pemusatan Data: Mean, Median & Modus",
            subtitle = "Menemukan titik keseimbangan, nilai tengah, dan nilai paling populer dari data kantin sekolah.",
            estimatedMinutes = 15,
            illustrationRes = R.drawable.img_rme_kantin,
            illustrationContentDesc = "Ilustrasi konteks kantin sekolah untuk pemusatan data",
            learningObjectives = listOf(
                "Menafsirkan rata-rata (mean) sebagai titik keseimbangan dan pemerataan data.",
                "Menentukan median setelah mengurutkan data dari nilai terkecil ke terbesar.",
                "Mengidentifikasi modus dari data tunggal maupun tabel frekuensi sederhana."
            ),
            contextTitle = "Kantin Kejujuran & Penjualan Risoles Kelas 8A",
            contextStory = "Selama 7 hari sekolah terakhir, pengurus koperasi siswa kelas 8A mencatat jumlah kotak risoles yang terjual setiap hari. Ibu Koperasi ingin menyiapkan bahan baku yang pas untuk minggu depan agar tidak kekurangan atau terlalu banyak sisa.",
            contextTableTitle = "Catatan Penjualan Risoles (7 Hari)",
            contextTableHeaders = "Hari ke-" to "Terjual (kotak)",
            contextTableRows = listOf(
                DataTableRow("Senin", "12 kotak"),
                DataTableRow("Selasa", "15 kotak"),
                DataTableRow("Rabu", "12 kotak"),
                DataTableRow("Kamis", "18 kotak"),
                DataTableRow("Jumat", "20 kotak"),
                DataTableRow("Sabtu", "14 kotak"),
                DataTableRow("Minggu (Bazar)", "21 kotak")
            ),
            contextGuidingQuestion = "Jika seluruh risoles selama 7 hari dibagi rata setiap harinya, berapa banyak kotak per hari? Lalu berapa nilai yang berada tepat di tengah jika diurutkan?",
            explorationTitle = "Eksplorasi: Pemerataan & Pengurutan Data",
            explorationPrompt = "Coba ubah atau geser jumlah penjualan di bawah ini, lalu tekan tombol 'Urutkan Data' untuk melihat posisi Median (tengah) dan bagaimana Mean bekerja sebagai titik kesetimbangan!",
            explorationType = InteractiveExplorationType.BALANCE_AND_SORT_KB1,
            explorationData = listOf(12.0, 15.0, 12.0, 18.0, 20.0, 14.0, 21.0),
            explorationUnit = "kotak",
            formalIntro = "Dari proses meratakan tumpukan kotak risoles dan mengurutkannya, kita menemukan tiga ukuran pemusatan data:",
            formulas = listOf(
                FormalFormula(
                    title = "Rata-rata (Mean)",
                    symbol = "x̄",
                    formulaText = "x̄ = (Jumlah seluruh nilai data) / (Banyak data) = Σx / n",
                    explanation = "Menggambarkan pemerataan atau titik tumpu keseimbangan seluruh data."
                ),
                FormalFormula(
                    title = "Median",
                    symbol = "Me",
                    formulaText = "Data ganjil: nilai ke-(n+1)/2  |  Data genap: rata-rata dua nilai tengah",
                    explanation = "Syarat mutlak: data HARUS diurutkan terlebih dahulu dari terkecil ke terbesar."
                ),
                FormalFormula(
                    title = "Modus",
                    symbol = "Mo",
                    formulaText = "Nilai data dengan frekuensi kemunculan paling banyak",
                    explanation = "Cocok untuk melihat ukuran/pilihan yang paling diminati. Satu kumpulan data bisa memiliki lebih dari satu modus atau tidak memiliki modus."
                )
            ),
            workedExampleTitle = "Penyelesaian Masalah Kantin",
            workedExampleSteps = listOf(
                "1. Hitung Mean: (12 + 15 + 12 + 18 + 20 + 14 + 21) / 7 = 112 / 7 = 16 kotak.",
                "2. Urutkan data untuk Median: 12, 12, 14, [15], 18, 20, 21. Karena n = 7 (ganjil), posisi tengah adalah data ke-4, yaitu 15 kotak.",
                "3. Amati Modus: angka 12 muncul 2 kali (paling sering), sehingga Modusnya adalah 12 kotak."
            ),
            guidedQuestions = listOf(
                GuidedCheckQuestion(
                    id = "kb1_q1",
                    prompt = "Uang saku 5 siswa (dalam ribuan rupiah) adalah: 10, 15, 10, 20, 15. Jika ada 1 siswa lagi bergabung dengan uang saku 20 ribu, berapakah rata-rata (mean) uang saku keenam siswa tersebut?",
                    options = listOf("Rp14.000", "Rp15.000", "Rp16.000", "Rp17.500"),
                    correctIndex = 1,
                    rmeFeedback = "Jumlah uang saku 6 siswa = 10 + 15 + 10 + 20 + 15 + 20 = 90 ribu. Dibagi rata kepada 6 siswa: 90 / 6 = Rp15.000."
                ),
                GuidedCheckQuestion(
                    id = "kb1_q2",
                    prompt = "Data tinggi kecambah (cm) selama 6 hari: 4, 7, 5, 9, 6, 11. Berapakah median data tersebut?",
                    options = listOf("6,0 cm", "6,5 cm", "7,0 cm", "7,5 cm"),
                    correctIndex = 1,
                    rmeFeedback = "Urutkan dulu: 4, 5, [6, 7], 9, 11. Dua nilai tengah adalah 6 dan 7, sehingga Median = (6 + 7) / 2 = 6,5 cm."
                )
            )
        ),
        LessonModule(
            id = "kb2",
            numberLabel = "Kegiatan Belajar 2",
            title = "Penyebaran Data: Jangkauan & Kuartil",
            subtitle = "Mengukur seberapa beragam waktu tempuh siswa menuju sekolah menggunakan Jangkauan dan Kuartil.",
            estimatedMinutes = 18,
            illustrationRes = R.drawable.img_rme_perjalanan,
            illustrationContentDesc = "Ilustrasi konteks waktu perjalanan siswa ke sekolah",
            learningObjectives = listOf(
                "Menentukan jangkauan (range) sebagai selisih nilai terbesar dan terkecil.",
                "Membagi data terurut menjadi 4 bagian sama banyak untuk menemukan Q1, Q2, dan Q3.",
                "Menghitung jangkauan interkuartil (IQR) dan simpangan kuartil (Qd)."
            ),
            contextTitle = "Waktu Tempuh Berangkat ke SMP Merdeka",
            contextStory = "Wali kelas 8B mendata lama waktu perjalanan (dalam menit) 9 siswa dari rumah ke sekolah pada pagi hari. Dua kelas bisa saja memiliki rata-rata sama, tetapi keragaman waktu tempuhnya berbeda jauh!",
            contextTableTitle = "Data Waktu Tempuh 9 Siswa (menit)",
            contextTableHeaders = "Siswa" to "Waktu Tempuh",
            contextTableRows = listOf(
                DataTableRow("Alya", "8 menit"),
                DataTableRow("Bagas", "15 menit"),
                DataTableRow("Citra", "10 menit"),
                DataTableRow("Dani", "22 menit"),
                DataTableRow("Eka", "12 menit"),
                DataTableRow("Fajar", "25 menit"),
                DataTableRow("Gita", "18 menit"),
                DataTableRow("Hadi", "30 menit"),
                DataTableRow("Intan", "14 menit")
            ),
            contextGuidingQuestion = "Berapa selisih waktu antara siswa yang rumahnya paling dekat dan paling jauh? Bagaimana cara membagi barisan 9 siswa ini menjadi 4 kelompok kuartal?",
            explorationTitle = "Eksplorasi: Membelah Barisan Data Jadi 4 Bagian",
            explorationPrompt = "Amati bagaimana data terurut dibelah di Median (Q2), lalu paruh kiri dibelah lagi untuk Q1 dan paruh kanan dibelah untuk Q3. Coba ubah data untuk melihat perubahan kotak Q1–Q3!",
            explorationType = InteractiveExplorationType.QUARTILE_DIVIDER_KB2,
            explorationData = listOf(8.0, 10.0, 12.0, 14.0, 15.0, 18.0, 22.0, 25.0, 30.0),
            explorationUnit = "menit",
            formalIntro = "Jika Median membagi data menjadi 2 bagian, maka Kuartil membagi data terurut menjadi 4 bagian yang sama banyak:",
            formulas = listOf(
                FormalFormula(
                    title = "Jangkauan (Range)",
                    symbol = "R",
                    formulaText = "R = x_maks − x_min",
                    explanation = "Menunjukkan jarak keseluruhan dari data paling kecil ke paling besar."
                ),
                FormalFormula(
                    title = "Kuartil Bawah, Tengah, Atas",
                    symbol = "Q₁, Q₂, Q₃",
                    formulaText = "Q₂ = Median seluruh data  |  Q₁ = Median paruh bawah  |  Q₃ = Median paruh atas",
                    explanation = "Membagi data menjadi 4 kelompok masing-masing 25%."
                ),
                FormalFormula(
                    title = "Jangkauan Interkuartil & Simpangan Kuartil",
                    symbol = "IQR & Qd",
                    formulaText = "IQR (H) = Q₃ − Q₁   |   Qd = ½ × (Q₃ − Q₁)",
                    explanation = "Mengukur sebaran 50% data bagian tengah agar tidak mudah terkecoh oleh nilai ekstrem di ujung."
                )
            ),
            workedExampleTitle = "Langkah Menentukan Kuartil Waktu Tempuh",
            workedExampleSteps = listOf(
                "1. Urutkan data: 8, 10, 12, 14, [15], 18, 22, 25, 30.",
                "2. Jangkauan (R) = 30 − 8 = 22 menit.",
                "3. Q₂ (Median) adalah data ke-5 = 15 menit.",
                "4. Paruh bawah (di kiri 15): 8, [10, 12], 14 → Q₁ = (10 + 12)/2 = 11 menit.",
                "5. Paruh atas (di kanan 15): 18, [22, 25], 30 → Q₃ = (22 + 25)/2 = 23,5 menit.",
                "6. Jangkauan Interkuartil (IQR) = 23,5 − 11 = 12,5 menit. Simpangan Kuartil (Qd) = ½ × 12,5 = 6,25 menit."
            ),
            guidedQuestions = listOf(
                GuidedCheckQuestion(
                    id = "kb2_q1",
                    prompt = "Diketahui data terurut: 4, 5, 6, 7, 8, 9, 11. Nilai Q₁ dan Q₃ berturut-turut adalah...",
                    options = listOf("5 dan 9", "5,5 dan 8,5", "6 dan 9", "4,5 dan 10"),
                    correctIndex = 0,
                    rmeFeedback = "Median (Q₂) = 7. Paruh bawah adalah (4, 5, 6) sehingga Q₁ = 5. Paruh atas adalah (8, 9, 11) sehingga Q₃ = 9."
                ),
                GuidedCheckQuestion(
                    id = "kb2_q2",
                    prompt = "Jika Q₁ = 62 dan Q₃ = 84 pada nilai ulangan IPA, berapakah Simpangan Kuartil (Qd)?",
                    options = listOf("22", "11", "42", "73"),
                    correctIndex = 1,
                    rmeFeedback = "Simpangan Kuartil Qd = ½ × (Q₃ − Q₁) = ½ × (84 − 62) = ½ × 22 = 11."
                )
            )
        ),
        LessonModule(
            id = "kb3",
            numberLabel = "Kegiatan Belajar 3",
            title = "Analisis Data Kontekstual & Pencilan",
            subtitle = "Memilih ukuran yang tepat saat ada data ekstrem (outlier) dan membandingkan dua kelompok data.",
            estimatedMinutes = 15,
            illustrationRes = R.drawable.img_rme_ekskul,
            illustrationContentDesc = "Ilustrasi konteks kegiatan ekstrakurikuler olahraga sekolah",
            learningObjectives = listOf(
                "Mengidentifikasi pencilan (outlier) dalam suatu kumpulan data nyata.",
                "Menganalisis pengaruh pencilan terhadap Mean, Median, dan Jangkauan.",
                "Mengambil keputusan yang adil saat membandingkan dua kelompok data."
            ),
            contextTitle = "Seleksi Tim Futsal & Skor Lemparan Bebas",
            contextStory = "Pelatih ekskul basket mencatat skor latihan 6 anggota tim inti: 6, 7, 7, 8, 8, 9. Pada sesi terakhir, datang 1 pemain tamu dari kelas 9 yang mencetak skor jauh lebih tinggi yaitu 24 poin. Pelatih bingung: apakah skor rata-rata masih adil menggambarkan kemampuan tim?",
            contextTableTitle = "Skor Latihan Tim Ekskul",
            contextTableHeaders = "Pemain" to "Skor Poin",
            contextTableRows = listOf(
                DataTableRow("Pemain 1", "6 poin"),
                DataTableRow("Pemain 2", "7 poin"),
                DataTableRow("Pemain 3", "7 poin"),
                DataTableRow("Pemain 4", "8 poin"),
                DataTableRow("Pemain 5", "8 poin"),
                DataTableRow("Pemain 6", "9 poin"),
                DataTableRow("Tamu (Pencilan)", "24 poin")
            ),
            contextGuidingQuestion = "Coba bandingkan Mean dan Median sebelum dan sesudah skor tamu (24) masuk! Ukuran manakah yang paling tidak mudah terpengaruh oleh skor ekstrem?",
            explorationTitle = "Eksplorasi: Uji Ketahanan Mean vs Median",
            explorationPrompt = "Nyalakan atau matikan data pencilan (24 poin) di bawah ini dan amati bagaimana Mean bergeser drastis, sedangkan Median dan IQR tetap kokoh!",
            explorationType = InteractiveExplorationType.OUTLIER_IMPACT_KB3,
            explorationData = listOf(6.0, 7.0, 7.0, 8.0, 8.0, 9.0),
            explorationUnit = "poin",
            formalIntro = "Dalam kehidupan nyata, sering muncul nilai yang sangat berbeda jauh dari kelompoknya (disebut pencilan/outlier). Kita harus bijak memilih ukuran statistika:",
            formulas = listOf(
                FormalFormula(
                    title = "Pengaruh Pencilan pada Mean vs Median",
                    symbol = "x̄ vs Me",
                    formulaText = "Pencilan besar menarik x̄ ke atas, sedangkan Me tetap stabil di tengah.",
                    explanation = "Jika terdapat pencilan ekstrem, gunakan Median untuk pusat data dan IQR untuk sebaran data."
                ),
                FormalFormula(
                    title = "Deteksi Pencilan (Aturan Tukey)",
                    symbol = "Outlier",
                    formulaText = "Pencilan jika x < Q₁ − 1,5·IQR  atau  x > Q₃ + 1,5·IQR",
                    explanation = "Membantu mengecek apakah ada data salah ketik atau kasus khusus yang perlu dianalisis terpisah."
                ),
                FormalFormula(
                    title = "Membandingkan 2 Kelompok Data",
                    symbol = "Konsistensi",
                    formulaText = "Rata-rata tinggi = performa baik  |  IQR/Qd kecil = performa konsisten",
                    explanation = "Dua tim dengan rata-rata sama dipilih berdasarkan tim yang sebarannya (Qd/R) lebih kecil karena lebih stabil."
                )
            ),
            workedExampleTitle = "Analisis Kasus Tim Ekskul",
            workedExampleSteps = listOf(
                "1. Sebelum skor 24 masuk (6 data): Mean = 45/6 = 7,5 poin; Median = 7,5 poin.",
                "2. Setelah skor 24 masuk (7 data): Mean melonjak menjadi 69/7 ≈ 9,86 poin (padahal 6 dari 7 pemain nilainya ≤ 9!).",
                "3. Sementara Median hanya bergeser sedikit dari 7,5 ke 8 poin.",
                "4. Kesimpulan: Median (8 poin) jauh lebih jujur menggambarkan kemampuan mayoritas tim."
            ),
            guidedQuestions = listOf(
                GuidedCheckQuestion(
                    id = "kb3_q1",
                    prompt = "Dua tim panahan A dan B memiliki rata-rata skor sama yaitu 82. Simpangan kuartil Tim A = 3 dan Tim B = 9. Tim mana yang lebih konsisten dikirim ke lomba?",
                    options = listOf(
                        "Tim A, karena simpangan kuartil lebih kecil (skor lebih merata)",
                        "Tim B, karena simpangan kuartil lebih besar",
                        "Sama saja karena rata-ratanya sama",
                        "Tim B, karena nilai tertingginya pasti lebih tinggi"
                    ),
                    correctIndex = 0,
                    rmeFeedback = "Semakin kecil ukuran penyebaran (Range, IQR, atau Qd), semakin konsisten dan seragam kemampuan anggota tim tersebut."
                ),
                GuidedCheckQuestion(
                    id = "kb3_q2",
                    prompt = "Gaji 5 karyawan toko (dalam juta): 3, 3, 4, 4, 26. Ukuran pemusatan manakah yang paling tepat mewakili gaji umum karyawan?",
                    options = listOf("Mean (8 juta)", "Median (4 juta)", "Jangkauan (23 juta)", "Semua sama tepatnya"),
                    correctIndex = 1,
                    rmeFeedback = "Angka 26 juta adalah pencilan yang menarik Mean ke 8 juta, padahal 4 dari 5 karyawan bergaji 3–4 juta. Median (4 juta) lebih tepat."
                )
            )
        )
    )

    val labPresets = listOf(
        LabPreset(
            id = "uang_saku",
            title = "Uang Saku 8A (rb)",
            unit = "rb",
            contextDescription = "Data uang saku harian 8 siswa kelas 8A (dalam ribuan rupiah).",
            values = listOf(10.0, 12.0, 15.0, 12.0, 18.0, 20.0, 15.0, 14.0)
        ),
        LabPreset(
            id = "nilai_ulangan",
            title = "Nilai Ulangan MTK",
            unit = "poin",
            contextDescription = "Nilai ulangan harian Statistika 10 siswa dengan variasi skor.",
            values = listOf(65.0, 70.0, 75.0, 80.0, 80.0, 82.0, 85.0, 88.0, 90.0, 95.0)
        ),
        LabPreset(
            id = "waktu_sekolah",
            title = "Waktu ke Sekolah (mnt)",
            unit = "mnt",
            contextDescription = "Lama perjalanan 9 siswa dari rumah ke sekolah (dalam menit).",
            values = listOf(8.0, 10.0, 12.0, 14.0, 15.0, 18.0, 22.0, 25.0, 30.0)
        ),
        LabPreset(
            id = "data_pencilan",
            title = "Uji Pencilan (Outlier)",
            unit = "skor",
            contextDescription = "Kelompok skor normal dengan satu data pencilan ekstrem di ujung kanan.",
            values = listOf(6.0, 7.0, 7.0, 8.0, 8.0, 9.0, 24.0)
        )
    )

    val quizQuestions = listOf(
        QuizQuestion(
            id = 1,
            topicTag = "Mean Kontekstual",
            questionText = "Sebanyak 6 siswa kelas VIII menyumbangkan buku bacaan untuk pojok baca dengan jumlah: 4, 6, 5, 8, 7, 6 buku. Rata-rata buku yang disumbangkan tiap siswa adalah...",
            dataContext = "Data: 4, 6, 5, 8, 7, 6",
            options = listOf("5 buku", "6 buku", "6,5 buku", "7 buku"),
            correctIndex = 1,
            explanation = "Total buku = 4 + 6 + 5 + 8 + 7 + 6 = 36 buku. Rata-rata = 36 / 6 = 6 buku per siswa."
        ),
        QuizQuestion(
            id = 2,
            topicTag = "Median Data Genap",
            questionText = "Catatan waktu lari 100 meter (dalam detik) dari 8 pelari adalah: 15, 13, 16, 14, 18, 15, 17, 14. Median dari data waktu lari tersebut adalah...",
            dataContext = "Data: 15, 13, 16, 14, 18, 15, 17, 14",
            options = listOf("14,5 detik", "15,0 detik", "15,5 detik", "16,0 detik"),
            correctIndex = 1,
            explanation = "Urutkan dulu: 13, 14, 14, [15, 15], 16, 17, 18. Dua data tengah adalah 15 dan 15, maka Median = (15 + 15) / 2 = 15,0 detik."
        ),
        QuizQuestion(
            id = 3,
            topicTag = "Modus & Keputusan",
            questionText = "Sebuah toko seragam sekolah mencatat ukuran kemeja yang terjual hari ini: S (5 buah), M (14 buah), L (19 buah), XL (8 buah). Ukuran berapakah yang menjadi modus dan sebaiknya distok paling banyak?",
            dataContext = "Frekuensi: S=5, M=14, L=19, XL=8",
            options = listOf("Ukuran S", "Ukuran M", "Ukuran L", "Ukuran XL"),
            correctIndex = 2,
            explanation = "Ukuran L terjual paling banyak yaitu 19 buah, sehingga Modus data penjualan adalah ukuran L."
        ),
        QuizQuestion(
            id = 4,
            topicTag = "Mean Gabungan",
            questionText = "Rata-rata nilai ulangan 4 siswa adalah 75. Ketika Rina ikut susulan, rata-rata nilai kelima siswa menjadi 78. Berapakah nilai ulangan Rina?",
            dataContext = "n₁ = 4 (x̄₁ = 75), n_total = 5 (x̄_total = 78)",
            options = listOf("80", "85", "90", "92"),
            correctIndex = 2,
            explanation = "Jumlah nilai 4 siswa = 4 × 75 = 300. Jumlah nilai 5 siswa = 5 × 78 = 390. Nilai Rina = 390 − 300 = 90."
        ),
        QuizQuestion(
            id = 5,
            topicTag = "Jangkauan (Range)",
            questionText = "Suhu udara di kota pegunungan selama seminggu (°C) tercatat: 19, 22, 18, 25, 21, 27, 20. Jangkauan (range) suhu selama seminggu tersebut adalah...",
            dataContext = "Suhu (°C): 19, 22, 18, 25, 21, 27, 20",
            options = listOf("7 °C", "8 °C", "9 °C", "10 °C"),
            correctIndex = 2,
            explanation = "Suhu maksimum = 27 °C dan suhu minimum = 18 °C. Jangkauan R = 27 − 18 = 9 °C."
        ),
        QuizQuestion(
            id = 6,
            topicTag = "Kuartil Bawah (Q₁)",
            questionText = "Perhatikan data terurut berikut: 12, 14, 15, 17, 19, 21, 24, 26, 28. Nilai kuartil bawah (Q₁) adalah...",
            dataContext = "n = 9 data terurut",
            options = listOf("14", "14,5", "15", "16"),
            correctIndex = 1,
            explanation = "Q₂ (data ke-5) = 19. Paruh bawah adalah (12, 14, 15, 17), sehingga Q₁ = (14 + 15) / 2 = 14,5."
        ),
        QuizQuestion(
            id = 7,
            topicTag = "Kuartil Atas (Q₃)",
            questionText = "Dari kumpulan data berat tas siswa (kg): 3, 4, 4, 5, 6, 7, 8, 9. Nilai kuartil atas (Q₃) adalah...",
            dataContext = "Data terurut (n = 8)",
            options = listOf("6,5 kg", "7,0 kg", "7,5 kg", "8,0 kg"),
            correctIndex = 2,
            explanation = "Karena n = 8 (genap), paruh atas adalah (6, 7, 8, 9). Median paruh atas: Q₃ = (7 + 8) / 2 = 7,5 kg."
        ),
        QuizQuestion(
            id = 8,
            topicTag = "Simpangan Kuartil",
            questionText = "Jika nilai ulangan kelas 8C memiliki kuartil bawah Q₁ = 66 dan kuartil atas Q₃ = 86, berapakah simpangan kuartil (Qd) nilai kelas tersebut?",
            dataContext = "Q₁ = 66, Q₃ = 86",
            options = listOf("10", "15", "20", "76"),
            correctIndex = 0,
            explanation = "Jangkauan interkuartil IQR = Q₃ − Q₁ = 86 − 66 = 20. Simpangan kuartil Qd = ½ × 20 = 10."
        ),
        QuizQuestion(
            id = 9,
            topicTag = "Pengaruh Pencilan",
            questionText = "Data pengunjung perpustakaan selama 5 hari: 24, 26, 25, 27, 98. Mengapa Median lebih tepat digunakan untuk melaporkan jumlah pengunjung harian dibanding Mean?",
            dataContext = "Data: 24, 26, 25, 27, 98",
            options = listOf(
                "Karena Median selalu lebih besar daripada Mean",
                "Karena nilai 98 adalah pencilan ekstrem yang menarik Mean jauh ke atas",
                "Karena Mean tidak bisa dihitung jika datanya ganjil",
                "Karena tidak ada modus pada data tersebut"
            ),
            correctIndex = 1,
            explanation = "Nilai 98 merupakan pencilan (mungkin ada acara khusus). Mean menjadi 40 (tidak mencerminkan 4 hari normal sekitar 24–27), sedangkan Median tetap 26."
        ),
        QuizQuestion(
            id = 10,
            topicTag = "Perbandingan Kelompok",
            questionText = "Rata-rata nilai kuis Regu Melati = 80 (Jangkauan = 12) dan Regu Mawar = 80 (Jangkauan = 34). Pernyataan yang tepat mengenai kedua regu adalah...",
            dataContext = "Melati: x̄=80, R=12 | Mawar: x̄=80, R=34",
            options = listOf(
                "Regu Mawar lebih konsisten nilainya",
                "Nilai anggota Regu Melati lebih seragam dan merata",
                "Semua siswa Regu Mawar nilainya lebih tinggi dari Melati",
                "Rata-rata keduanya tidak bisa dibandingkan"
            ),
            correctIndex = 1,
            explanation = "Kedua regu memiliki rata-rata sama (80), tetapi Regu Melati memiliki jangkauan jauh lebih kecil (12 vs 34) yang berarti nilainya lebih merata dan konsisten."
        )
    )

    val glossaryItems = listOf(
        GlossaryItem("Statistika", "Dasar", "Ilmu yang mempelajari cara mengumpulkan, mengolah, menyajikan, menganalisis, dan menarik kesimpulan dari data.", "Mencatat uang saku kelas 8A untuk melihat pola belanja."),
        GlossaryItem("Mean (Rata-rata)", "Pemusatan", "Jumlah seluruh nilai data dibagi banyaknya data. Dalam RME, mean dipandang sebagai titik kesetimbangan atau pemerataan.", "Data 4, 6, 8 memiliki mean (4+6+8)/3 = 6."),
        GlossaryItem("Median (Me)", "Pemusatan", "Nilai yang terletak tepat di tengah setelah seluruh data diurutkan dari yang terkecil hingga terbesar.", "Dari data 3, 5, 8, 9, 12, mediannya adalah 8."),
        GlossaryItem("Modus (Mo)", "Pemusatan", "Nilai atau kategori yang paling sering muncul (memiliki frekuensi tertinggi) dalam suatu kumpulan data.", "Jika ukuran sepatu paling banyak muncul 39, modusnya 39."),
        GlossaryItem("Jangkauan (Range)", "Penyebaran", "Selisih antara nilai data terbesar dan nilai data terkecil.", "Nilai max 95 dan min 60 menghasilkan jangkauan 35."),
        GlossaryItem("Kuartil (Q₁, Q₂, Q₃)", "Penyebaran", "Tiga nilai yang membagi kumpulan data terurut menjadi empat bagian sama banyak (masing-masing 25%).", "Q₁ kuartil bawah, Q₂ median, Q₃ kuartil atas."),
        GlossaryItem("Jangkauan Interkuartil (IQR)", "Penyebaran", "Selisih antara kuartil atas dan kuartil bawah (Q₃ − Q₁) yang menggambarkan sebaran 50% data bagian tengah.", "Q₁=11, Q₃=23,5 maka IQR = 12,5."),
        GlossaryItem("Simpangan Kuartil (Qd)", "Penyebaran", "Setengah dari jangkauan interkuartil: Qd = ½ × (Q₃ − Q₁).", "Jika IQR = 20, maka Qd = 10."),
        GlossaryItem("Pencilan (Outlier)", "Analisis", "Nilai data yang sangat jauh berbeda (terlalu kecil atau terlalu besar) dibandingkan sebagian besar data lainnya.", "Skor 24 di tengah kumpulan skor 6–9."),
        GlossaryItem("Diagram Kotak-Garis (Box Plot)", "Visualisasi", "Grafik yang meringkas lima angka penting: nilai minimum, Q₁, median (Q₂), Q₃, dan nilai maksimum.", "Digunakan di Lab Data untuk melihat sebaran kuartil."),
        GlossaryItem("Matematisasi Horizontal", "Pendekatan RME", "Proses menerjemahkan masalah dunia nyata sehari-hari ke dalam representasi atau model matematika.", "Mengubah catatan jualan risoles di kantin menjadi daftar angka."),
        GlossaryItem("Matematisasi Vertikal", "Pendekatan RME", "Proses menyusun rumus, aturan formal, dan generalisasi di dalam dunia matematika itu sendiri.", "Menemukan rumus umum x̄ = Σx / n setelah bereksplorasi.")
    )

    val realWorldProblems = listOf(
        RealWorldRmeProblem(
            id = "rme_koperasi",
            topicTag = "Mean & Modus",
            title = "Stok Donat Koperasi Sekolah",
            contextStory = "Pengurus koperasi SMP Nusantara mencatat jumlah donat cokelat yang terjual selama 8 hari sekolah: 18, 22, 20, 18, 25, 18, 24, dan 23 buah. Untuk minggu depan, koperasi hanya boleh memesan satu jumlah stok tetap per hari agar tidak merugi.",
            dataSummary = "18, 22, 20, 18, 25, 18, 24, 23 (buah/hari)",
            unit = "buah",
            values = listOf(18.0, 22.0, 20.0, 18.0, 25.0, 18.0, 24.0, 23.0),
            guidingQuestion = "Jika kamu menjadi bendahara koperasi, ukuran mana yang lebih bijak dipakai untuk menentukan stok harian: Mean atau Modus? Jelaskan alasanmu!",
            starterPrompt = "Bantu saya memecahkan masalah Stok Donat Koperasi Sekolah (data: 18, 22, 20, 18, 25, 18, 24, 23). Lebih baik memakai Mean atau Modus untuk menentukan stok harian?"
        ),
        RealWorldRmeProblem(
            id = "rme_uang_saku",
            topicTag = "Median vs Pencilan",
            title = "Survei Uang Saku Kelompok Belajar",
            contextStory = "Dalam satu kelompok belajar berisi 7 siswa kelas VIII, uang saku harian mereka (dalam ribuan rupiah) adalah: 10, 12, 12, 15, 14, 13, dan 50 (karena satu siswa membawa uang lebih untuk membayar iuran acara kelas).",
            dataSummary = "10, 12, 12, 15, 14, 13, 50 (ribu rupiah)",
            unit = "rb",
            values = listOf(10.0, 12.0, 12.0, 15.0, 14.0, 13.0, 50.0),
            guidingQuestion = "Temanmu berkata rata-rata uang saku kelompok ini hampir Rp18.000. Apakah pernyataan itu adil menggambarkan uang saku mayoritas siswa? Mengapa?",
            starterPrompt = "Saya sedang menganalisis Survei Uang Saku (10, 12, 12, 15, 14, 13, 50 ribu). Mengapa rata-ratanya melonjak dan ukuran mana yang paling adil mewakili kelompok?"
        ),
        RealWorldRmeProblem(
            id = "rme_estafet",
            topicTag = "Kuartil & Konsistensi",
            title = "Memilih Tim Lari Estafet Kelas 8",
            contextStory = "Guru PJOK menguji dua regu estafet dengan 7 kali percobaan waktu tempuh (detik). Regu A mencatat: 52, 54, 55, 55, 56, 57, 56. Regu B mencatat: 48, 50, 54, 55, 58, 60, 60.",
            dataSummary = "Regu A: 52..57 dtk | Regu B: 48..60 dtk",
            unit = "dtk",
            values = listOf(48.0, 50.0, 54.0, 55.0, 58.0, 60.0, 60.0),
            guidingQuestion = "Kedua regu memiliki Mean dan Median sama persis yaitu 55 detik! Bagaimana cara menggunakan Jangkauan atau Kuartil (IQR) untuk memilih regu yang lebih konsisten?",
            starterPrompt = "Kedua regu estafet punya rata-rata dan median sama (55 detik), tetapi Regu A (52,54,55,55,56,57,56) dan Regu B (48,50,54,55,58,60,60). Bagaimana cara membandingkannya pakai jangkauan dan kuartil?"
        ),
        RealWorldRmeProblem(
            id = "rme_layar",
            topicTag = "Analisis Data Nyata",
            title = "Durasi Layar Ponsel Siswa Selama Seminggu",
            contextStory = "Dina mencatat durasi penggunaan ponselnya (jam/hari) selama 7 hari: 2, 2.5, 2, 3, 2.5, 5.5 (Sabtu), dan 6 (Minggu). Ia ingin membuat target pembatasan layar yang realistis.",
            dataSummary = "2, 2.5, 2, 3, 2.5, 5.5, 6 (jam/hari)",
            unit = "jam",
            values = listOf(2.0, 2.5, 2.0, 3.0, 2.5, 5.5, 6.0),
            guidingQuestion = "Bagaimana perbedaan pola pemakaian hari sekolah (Senin–Jumat) dibanding akhir pekan memengaruhi Mean, Median, dan Q₃ data Dina?",
            starterPrompt = "Bantu saya menganalisis data durasi layar ponsel Dina (2, 2.5, 2, 3, 2.5, 5.5, 6 jam). Bagaimana cara menafsirkan Q1, Median, dan Q3 dari kebiasaan harian Dina?"
        )
    )
}

data class RealWorldRmeProblem(
    val id: String,
    val topicTag: String,
    val title: String,
    val contextStory: String,
    val dataSummary: String,
    val unit: String,
    val values: List<Double>,
    val guidingQuestion: String,
    val starterPrompt: String
)
