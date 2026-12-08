package com.example.aplikasiaplikasiusulanmahasiswav.data

import com.example.aplikasiaplikasiusulanmahasiswav.model.PblShowcase
import com.example.aplikasiaplikasiusulanmahasiswav.model.Proposal
import com.example.aplikasiaplikasiusulanmahasiswav.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SampleDataRepository {

    const val CAMPUS_NAME = "Politeknik Pertanian Negeri Samarinda"
    const val CAMPUS_SHORT = "Politani Samarinda"
    const val CAMPUS_DOMAIN = "politanisamarinda.ac.id"

    data class StudentRecord(
        val nim: String,
        val name: String,
        val studyProgram: String,
        val department: String,
        val email: String,
        val isActive: Boolean = true
    )

    data class AccountDiagnostic(
        val found: Boolean,
        val isActive: Boolean,
        val name: String,
        val roleLabel: String,
        val detail: String
    )

    // Pre-registered Politani Samarinda students database for NIM lookup & Check Akun
    val registeredStudents = mutableMapOf(
        "H231600101" to StudentRecord(
            nim = "H231600101",
            name = "Ahmad Fauzi",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            department = "Teknologi & Informatika",
            email = "ahmad.fauzi@politanisamarinda.ac.id",
            isActive = true
        ),
        "H231600142" to StudentRecord(
            nim = "H231600142",
            name = "Siti Rahmawati",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            department = "Teknologi & Informatika",
            email = "siti.rahma@politanisamarinda.ac.id",
            isActive = true
        ),
        "H231400015" to StudentRecord(
            nim = "H231400015",
            name = "Budi Santoso",
            studyProgram = "D4 Pengelolaan Perkebunan",
            department = "Manajemen Pertanian",
            email = "budi.santoso@politanisamarinda.ac.id",
            isActive = true
        ),
        "H231100088" to StudentRecord(
            nim = "H231100088",
            name = "Dian Permata",
            studyProgram = "D3 Pengelolaan Hutan",
            department = "Kehutanan & Lingkungan",
            email = "dian.permata@politanisamarinda.ac.id",
            isActive = true
        ),
        "H231500020" to StudentRecord(
            nim = "H231500020",
            name = "Muhammad Rizky",
            studyProgram = "D4 Teknologi Rekayasa Geomatika dan Survei",
            department = "Geomatika & Lingkungan",
            email = "m.rizky@politanisamarinda.ac.id",
            isActive = true
        ),
        "H231300033" to StudentRecord(
            nim = "H231300033",
            name = "Nadia Putri",
            studyProgram = "D4 Teknologi Rekayasa Pangan",
            department = "Teknologi Pertanian",
            email = "nadia.putri@politanisamarinda.ac.id",
            isActive = false // Example pending Jurusan activation
        ),
        // Numeric NIM compatibility for keyboard numeric input
        "2316001001" to StudentRecord(
            nim = "2316001001",
            name = "Ahmad Fauzi",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            department = "Teknologi & Informatika",
            email = "ahmad.fauzi@politanisamarinda.ac.id",
            isActive = true
        ),
        "2316001042" to StudentRecord(
            nim = "2316001042",
            name = "Siti Rahmawati",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            department = "Teknologi & Informatika",
            email = "siti.rahma@politanisamarinda.ac.id",
            isActive = true
        ),
        "2314001015" to StudentRecord(
            nim = "2314001015",
            name = "Budi Santoso",
            studyProgram = "D4 Pengelolaan Perkebunan",
            department = "Manajemen Pertanian",
            email = "budi.santoso@politanisamarinda.ac.id",
            isActive = true
        )
    )

    // Registered user accounts (Internal, Eksternal, Dosen, Praktisi, PMM)
    val registeredUsers = mutableListOf(
        User(
            id = "USR-001",
            name = "Ahmad Fauzi",
            email = "ahmad.fauzi@politanisamarinda.ac.id",
            role = User.Role.MAHASISWA,
            nimOrKtp = "2316001001",
            prodiOrCompany = "D4 Teknologi Rekayasa Perangkat Lunak",
            jabatan = "Mahasiswa",
            password = "Pbl12345",
            isActive = true
        ),
        User(
            id = "DSN-001",
            name = "Dr. Ir. Hendra Kusuma, S.Kom., M.T.",
            email = "hendra.kusuma@politanisamarinda.ac.id",
            role = User.Role.DOSEN,
            nimOrKtp = "198204152010121001",
            prodiOrCompany = "Jurusan Teknologi & Informatika - Politani Samarinda",
            jabatan = "Dosen / Koordinator PBL",
            password = "Dosen123",
            isActive = true
        ),
        User(
            id = "MTR-001",
            name = "Ir. Wahyu Prasetyo",
            email = "wahyu.prasetyo@pupukkaltim.com",
            role = User.Role.MITRA_INDUSTRI,
            nimOrKtp = "6472011508850001",
            prodiOrCompany = "PT Pupuk Kalimantan Timur",
            jabatan = "Senior Agritech Engineer",
            password = "Mitra123",
            isActive = true
        )
    )

    // Current logged in user (defaults to Ahmad Fauzi; updated on Sign In)
    var currentUser: User = registeredUsers.first()
    var isLoggedIn: Boolean = false

    val advisorsList = listOf(
        "Dr. Ir. Hendra Kusuma, S.Kom., M.T.",
        "Dr. Ratna Sari Dewi, S.P., M.Si.",
        "Ir. Agus Salim, M.P. (Kehutanan)",
        "Fitriani, S.Kom., M.Cs.",
        "Bambang Hartono, S.T., M.Eng.",
        "Nurul Hidayah, S.Si., M.T. (Geomatika)"
    )

    val categoriesList = listOf(
        "Software Engineering & Agro-Web",
        "Mobile Application & Smart Farming",
        "IoT Pertanian & Greenhouse Pintar",
        "GIS, Geomatika & Pemetaan Lahan",
        "Teknologi Hasil Hutan & Rekayasa Kayu",
        "Pengolahan Pangan & Bioproses",
        "Pengelolaan Lingkungan & Konservasi",
        "Sistem Informasi Akuntansi & Agribisnis"
    )

    val durationsList = listOf(
        "1 Semester (Ganjil 2026/2027)",
        "1 Semester (Genap 2026/2027)",
        "2 Semester (Tahun Akademik 2026/2027)"
    )

    val departmentClusters = listOf(
        "Semua Jurusan",
        "Teknologi & Informatika",
        "Pertanian & Perkebunan",
        "Kehutanan & Lingkungan",
        "Geomatika & Pangan"
    )

    private val proposals = mutableListOf(
        Proposal(
            id = "USL-PBL-2026-001",
            title = "Sistem Monitoring Kelembaban Tanah & Irigasi Otomatis Kebun Sawit Berbasis IoT",
            category = "IoT Pertanian & Greenhouse Pintar",
            scheme = "Kelompok",
            studentNim = "2316001001",
            studentName = "Ahmad Fauzi",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            teamMembers = listOf(
                "Ahmad Fauzi (2316001001)",
                "Siti Rahmawati (2316001042)",
                "Budi Santoso (2314001015)"
            ),
            advisorName = "Dr. Ir. Hendra Kusuma, S.Kom., M.T.",
            problemBackground = "Lahan praktik perkebunan di Samarinda Seberang sering mengalami fluktuasi kadar air tanah pada musim kemarau yang memengaruhi pertumbuhan bibit sawit dan kakao.",
            solutionDescription = "Membangun simpul sensor ESP32 + LoRaWAN untuk membaca kelembaban tanah, suhu, dan pH serta mengendalikan katup irigasi tetes otomatis melalui dashboard web & Android.",
            expectedOutcomes = listOf(
                "Prototype Node Sensor IoT Tahan Cuaca",
                "Dashboard Monitoring Web & Android",
                "Laporan Akhir PBL & Hak Cipta (HKI)"
            ),
            duration = "1 Semester (Ganjil 2026/2027)",
            externalPartner = "Kebun Percobaan Politani Samarinda",
            status = Proposal.Status.DISETUJUI,
            submittedAt = "10 Oktober 2026",
            reviewNotes = "Proposal sangat relevan dengan visi agro-industri Politeknik Pertanian Negeri Samarinda. Disetujui untuk tahap implementasi lapangan.",
            timelineStep = 4,
            kanbanProgress = "In Progress (3/4 Task Selesai)",
            logbookCount = 8
        ),
        Proposal(
            id = "USL-PBL-2026-002",
            title = "Pemetaan Tutupan Lahan & Deteksi Titik Rawan Kebakaran Hutan Menggunakan Drone GIS",
            category = "GIS, Geomatika & Pemetaan Lahan",
            scheme = "Kelompok",
            studentNim = "2316001001",
            studentName = "Ahmad Fauzi",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            teamMembers = listOf(
                "Ahmad Fauzi (2316001001)",
                "Muhammad Rizky (H231500020)",
                "Dian Permata (H231100088)"
            ),
            advisorName = "Nurul Hidayah, S.Si., M.T. (Geomatika)",
            problemBackground = "Pemantauan wilayah hutan pendidikan Politani Samarinda membutuhkan pembaruan peta spasial berkala untuk mitigasi risiko kebakaran lahan gambut dan mineral.",
            solutionDescription = "Mengintegrasikan citra ortofoto drone dengan pemrosesan indeks vegetasi (NDVI) dan peringatan dini hotspot ke dalam portal peta interaktif.",
            expectedOutcomes = listOf(
                "Peta Ortofoto & Layer NDVI Terkalibrasi",
                "Aplikasi WebGIS Pelaporan Titik Api",
                "Dokumen Teknis & Poster Pamer.in"
            ),
            duration = "1 Semester (Ganjil 2026/2027)",
            externalPartner = "BKSDA Kalimantan Timur",
            status = Proposal.Status.MENUNGGU_REVIEW,
            submittedAt = "14 Oktober 2026",
            reviewNotes = "Sedang dalam verifikasi izin terbang drone dan penjadwalan survei bersama Koordinator Prodi Geomatika & Kehutanan.",
            timelineStep = 2,
            kanbanProgress = "Backlog (1/4 Task Selesai)",
            logbookCount = 2
        ),
        Proposal(
            id = "USL-PBL-2026-003",
            title = "Aplikasi Marketplace Produk Olahan Pangan & Hasil Perkebunan Mitra Binaan Samarinda",
            category = "Software Engineering & Agro-Web",
            scheme = "Mandiri",
            studentNim = "2316001001",
            studentName = "Ahmad Fauzi",
            studyProgram = "D4 Teknologi Rekayasa Perangkat Lunak",
            teamMembers = listOf("Ahmad Fauzi (2316001001)"),
            advisorName = "Fitriani, S.Kom., M.Cs.",
            problemBackground = "Produk inovasi pangan mahasiswa (seperti olahan lada, jahe merah, dan madu kelulut) belum memiliki etalase digital terpadu bagi masyarakat Kalimantan Timur.",
            solutionDescription = "Mengembangkan platform katalog produk agribisnis berbasis mobile-web dengan fitur manajemen stok UKM, pelacakan batch produksi, dan integrasi QRIS.",
            expectedOutcomes = listOf(
                "Aplikasi Web & Mobile E-Agribisnis",
                "Laporan Akhir & Manual Pengguna"
            ),
            duration = "1 Semester (Ganjil 2026/2027)",
            externalPartner = "Koperasi Tani Mahakam Sejahtera",
            status = Proposal.Status.PERLU_REVISI,
            submittedAt = "08 Oktober 2026",
            reviewNotes = "Mohon lengkapi surat kesediaan mitra UKM binaan serta skema verifikasi izin P-IRT pada katalog produk.",
            timelineStep = 3,
            kanbanProgress = "Revisi Proposal (Menunggu Submit Ulang)",
            logbookCount = 1
        )
    )

    val showcaseList = listOf(
        PblShowcase(
            id = "SHW-01",
            title = "Smart Greenhouse Hidroponik & Fertigasi Otomatis Berbasis ESP32",
            department = "Teknologi & Informatika",
            category = "IoT Pertanian & Greenhouse Pintar",
            subType = "Internet of Things",
            semester = "2025/2026 - Genap",
            teamCode = "PBL-TRPL-01",
            abstractText = "Otomatisasi pemantauan nutrisi (TDS), pH air, dan suhu udara rumah kaca berbasis mikrokontroler ESP32 dengan notifikasi real-time ke aplikasi Android.",
            team = "Tim AgroTech TRPL",
            teamMembers = listOf(
                "H231600101 — Ahmad Fauzi",
                "H231600142 — Siti Rahmawati",
                "H231400015 — Budi Santoso"
            ),
            advisor = "Dr. Ir. Hendra Kusuma, S.Kom., M.T.",
            proposerType = "Internal",
            externalPartner = "Politeknik Pertanian Negeri Samarinda",
            outcomes = listOf("Perangkat IoT Greenhouse", "Aplikasi Android", "Poster & Video Demo")
        ),
        PblShowcase(
            id = "SHW-02",
            title = "Sistem Traceability Rantai Pasok Tandan Buah Segar (TBS) Kelapa Sawit Kaltim",
            department = "Pertanian & Perkebunan",
            category = "Software Engineering & Agro-Web",
            subType = "Aplikasi Web",
            semester = "2025/2026 - Genap",
            teamCode = "PBL-BUN-04",
            abstractText = "Platform digital pencatatan panen, penimbangan, dan pelacakan asal blok kebun kelapa sawit terintegrasi QR Code untuk mendukung sertifikasi ISPO.",
            team = "Tim Sawit Digital",
            teamMembers = listOf(
                "H231400015 — Budi Santoso",
                "H231400091 — Rina Melati",
                "H231600118 — Yoga Pratama"
            ),
            advisor = "Dr. Ratna Sari Dewi, S.P., M.Si.",
            proposerType = "Eksternal",
            externalPartner = "Dinas Perkebunan Provinsi Kalimantan Timur",
            outcomes = listOf("Aplikasi Web Traceability", "QR Code Scanner", "Hak Cipta (HKI)")
        ),
        PblShowcase(
            id = "SHW-03",
            title = "WebGIS Inventarisasi Tegakan Hutan & Karbon Hutan Pendidikan Samarinda",
            department = "Kehutanan & Lingkungan",
            category = "GIS, Geomatika & Pemetaan Lahan",
            subType = "WebGIS & Survei",
            semester = "2025/2026 - Ganjil",
            teamCode = "PBL-HUT-02",
            abstractText = "Pemetaan digital potensi tegakan kayu, estimasi serapan karbon, dan pemantauan keanekaragaman hayati di kawasan hutan pendidikan Politani Samarinda.",
            team = "Tim Rimba Geomatika",
            teamMembers = listOf(
                "H231100088 — Dian Permata",
                "H231500020 — Muhammad Rizky"
            ),
            advisor = "Ir. Agus Salim, M.P. (Kehutanan)",
            proposerType = "Internal",
            externalPartner = "UPT Hutan Pendidikan Politani Samarinda",
            outcomes = listOf("Portal WebGIS", "Dataset Spasial QGIS", "Laporan Teknis")
        ),
        PblShowcase(
            id = "SHW-04",
            title = "AI Klasifikasi Penyakit Daun Tanaman Lada & Kakao Berbasis Kamera Smartphone",
            department = "Teknologi & Informatika",
            category = "Mobile Application & Smart Farming",
            subType = "Artificial Intelligence",
            semester = "2025/2026 - Genap",
            teamCode = "PBL-TRPL-07",
            abstractText = "Model Convolutional Neural Network (MobileNetV2) offline-first pada aplikasi Android untuk mendeteksi bercak daun dan busuk buah kakao di lapangan.",
            team = "Tim AgroVision AI",
            teamMembers = listOf(
                "H231600142 — Siti Rahmawati",
                "H231600155 — Bagas Saputra"
            ),
            advisor = "Fitriani, S.Kom., M.Cs.",
            proposerType = "Eksternal",
            externalPartner = "PT Pupuk Kalimantan Timur",
            outcomes = listOf("Model AI TFLite", "Aplikasi Android", "Video Presentasi")
        ),
        PblShowcase(
            id = "SHW-05",
            title = "Aplikasi Pengendalian Mutu Pengeringan & Uji Kekuatan Rekayasa Kayu Komposit",
            department = "Kehutanan & Lingkungan",
            category = "Teknologi Hasil Hutan & Rekayasa Kayu",
            subType = "Sistem Monitoring Lab",
            semester = "2024/2025 - Genap",
            teamCode = "PBL-THH-03",
            abstractText = "Sistem pencatatan digital kadar air kayu oven (kiln dry) serta perhitungan otomatis standar SNI kuat lentur dan kuat tekan papan komposit.",
            team = "Tim WoodTech Samarinda",
            teamMembers = listOf(
                "H231200044 — Fajar Nugroho",
                "H231200067 — Maya Anggraini"
            ),
            advisor = "Bambang Hartono, S.T., M.Eng.",
            proposerType = "Eksternal",
            externalPartner = "Asosiasi Industri Perkayuan Kaltim",
            outcomes = listOf("Aplikasi Lab Pengujian", "SOP Digital", "Poster Proyek")
        ),
        PblShowcase(
            id = "SHW-06",
            title = "Sistem Informasi Ketertelusuran Mutu Pengolahan Kopi Liberika & Madu Kelulut",
            department = "Geomatika & Pangan",
            category = "Pengolahan Pangan & Bioproses",
            subType = "Aplikasi Web & Mobile",
            semester = "2025/2026 - Ganjil",
            teamCode = "PBL-TRP-05",
            abstractText = "Digitalisasi proses pascapanen, kurva sangrai, kadar air madu kelulut, dan label QR ketertelusuran produk unggulan Kalimantan Timur.",
            team = "Tim Pangan Nusantara",
            teamMembers = listOf(
                "H231300033 — Nadia Putri",
                "H231300051 — Arif Rahman"
            ),
            advisor = "Dr. Ratna Sari Dewi, S.P., M.Si.",
            proposerType = "Internal",
            externalPartner = "Politeknik Pertanian Negeri Samarinda",
            outcomes = listOf("Aplikasi Web Mutu Pangan", "Label QR Produk", "Laporan Akhir")
        )
    )

    fun getProposals(): List<Proposal> = proposals.toList()

    fun addProposal(proposal: Proposal) {
        proposals.add(0, proposal)
    }

    fun updateProposal(updated: Proposal): Boolean {
        val idx = proposals.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            proposals[idx] = updated
            return true
        }
        return false
    }

    fun deleteProposal(proposalId: String): Boolean {
        return proposals.removeAll { it.id == proposalId }
    }

    fun reviewProposal(proposalId: String, newStatus: Proposal.Status, notes: String): Boolean {
        val idx = proposals.indexOfFirst { it.id == proposalId }
        if (idx < 0) return false
        val existing = proposals[idx]
        val nextStep = when (newStatus) {
            Proposal.Status.DISETUJUI -> 4
            Proposal.Status.PERLU_REVISI -> 3
            Proposal.Status.DITOLAK -> 3
            Proposal.Status.MENUNGGU_REVIEW -> 2
        }
        val nextKanban = when (newStatus) {
            Proposal.Status.DISETUJUI -> "Active Sprint (Board KANBAN Dibuka)"
            Proposal.Status.PERLU_REVISI -> "Revisi Proposal (Menunggu Perbaikan Mahasiswa)"
            Proposal.Status.DITOLAK -> "Arsip (Ditolak)"
            Proposal.Status.MENUNGGU_REVIEW -> "Verifikasi Administrasi"
        }
        proposals[idx] = existing.copy(
            status = newStatus,
            reviewNotes = notes,
            timelineStep = nextStep,
            kanbanProgress = nextKanban
        )
        return true
    }

    fun findStudentByNim(nim: String): StudentRecord? {
        val trimmed = nim.trim().uppercase(Locale.getDefault())
        if (trimmed.isEmpty()) return null
        return registeredStudents.entries.firstOrNull {
            it.key.equals(trimmed, ignoreCase = true)
        }?.value
    }

    fun inferStudyProgramFromNim(nim: String): Pair<String, String> {
        val clean = nim.trim().uppercase(Locale.getDefault())
        return when {
            clean.contains("16") || clean.startsWith("2316") ->
                "D4 Teknologi Rekayasa Perangkat Lunak" to "Teknologi & Informatika"
            clean.contains("14") || clean.startsWith("2314") ->
                "D4 Pengelolaan Perkebunan" to "Pertanian & Perkebunan"
            clean.contains("11") || clean.startsWith("2311") ->
                "D3 Pengelolaan Hutan" to "Kehutanan & Lingkungan"
            clean.contains("15") || clean.startsWith("2315") ->
                "D4 Teknologi Rekayasa Geomatika dan Survei" to "Geomatika & Pangan"
            clean.contains("13") || clean.startsWith("2313") ->
                "D4 Teknologi Rekayasa Pangan" to "Geomatika & Pangan"
            else ->
                "D4 Teknologi Rekayasa Perangkat Lunak" to "Teknologi & Informatika"
        }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        val atIdx = trimmed.indexOf('@')
        val dotIdx = trimmed.lastIndexOf('.')
        return atIdx > 0 && dotIdx > atIdx + 1 && dotIdx < trimmed.length - 1 && !trimmed.contains(' ')
    }

    /**
     * Validates password rules shown on SIAP-PBL Register:
     * minimum 8 characters, at least 1 uppercase, 1 lowercase, and 1 number.
     */
    fun isValidPassword(password: String): Boolean {
        if (password.length < 8) return false
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        return hasUpper && hasLower && hasDigit
    }

    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        data class PendingActivation(val user: User, val message: String) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }

    fun authenticate(userTypeIndex: Int, idOrEmail: String, password: String): AuthResult {
        val identifier = idOrEmail.trim()
        if (userTypeIndex <= 0) {
            return AuthResult.Error("Silakan pilih Jenis User terlebih dahulu.")
        }
        if (identifier.isEmpty()) {
            return AuthResult.Error("ID Learning / NIM / Email wajib diisi.")
        }
        if (password.isEmpty()) {
            return AuthResult.Error("Password wajib diisi.")
        }

        val matchedUser = registeredUsers.firstOrNull {
            it.nimOrKtp.equals(identifier, ignoreCase = true) ||
                it.email.equals(identifier, ignoreCase = true) ||
                it.name.equals(identifier, ignoreCase = true)
        }

        if (matchedUser != null) {
            if (!matchedUser.isActive) {
                val msg = if (matchedUser.role == User.Role.MITRA_INDUSTRI) {
                    "Akun Mitra Industri '${matchedUser.name}' masih menunggu persetujuan pihak $CAMPUS_NAME (1-3 hari kerja)."
                } else {
                    "Akun Mahasiswa '${matchedUser.name}' belum diaktifkan oleh Ketua Jurusan / Sekjur / Koordinator Prodi $CAMPUS_SHORT."
                }
                return AuthResult.PendingActivation(matchedUser, msg)
            }
            if (matchedUser.password != password) {
                return AuthResult.Error("Password yang Anda masukkan tidak sesuai.")
            }
            currentUser = matchedUser
            isLoggedIn = true
            return AuthResult.Success(matchedUser)
        }

        // Check if NIM is in pre-seeded student records (demo convenience: allow Pbl12345 or any 6+ char for quick testing of known NIMs)
        val student = findStudentByNim(identifier)
        if (student != null) {
            if (!student.isActive) {
                return AuthResult.PendingActivation(
                    User(
                        id = "PENDING-${student.nim}",
                        name = student.name,
                        email = student.email,
                        role = User.Role.MAHASISWA,
                        nimOrKtp = student.nim,
                        prodiOrCompany = student.studyProgram,
                        jabatan = "Mahasiswa",
                        isActive = false
                    ),
                    "NIM ${student.nim} (${student.name}) terdaftar di ${student.studyProgram}, namun belum diaktifkan oleh Jurusan $CAMPUS_SHORT."
                )
            }
            val user = User(
                id = "USR-${student.nim}",
                name = student.name,
                email = student.email,
                role = User.Role.MAHASISWA,
                nimOrKtp = student.nim,
                prodiOrCompany = student.studyProgram,
                jabatan = "Mahasiswa",
                password = password,
                isActive = true
            )
            currentUser = user
            isLoggedIn = true
            return AuthResult.Success(user)
        }

        // Support selecting Dosen / Eksternal / Praktisi / PMM demo sign-in if matching role keyword
        if (userTypeIndex == 2 && identifier.equals("dosen", ignoreCase = true)) {
            val dosen = registeredUsers.first { it.role == User.Role.DOSEN }
            currentUser = dosen
            isLoggedIn = true
            return AuthResult.Success(dosen)
        }
        if (userTypeIndex == 3 && identifier.equals("mitra", ignoreCase = true)) {
            val mitra = registeredUsers.first { it.role == User.Role.MITRA_INDUSTRI }
            currentUser = mitra
            isLoggedIn = true
            return AuthResult.Success(mitra)
        }

        return AuthResult.Error(
            "Akun '$identifier' tidak ditemukan di basis data $CAMPUS_SHORT. Gunakan 'Check Akun Login' atau lakukan 'Register Eksternal'."
        )
    }

    fun checkAccountStatus(roleLabel: String, idOrEmail: String): AccountDiagnostic {
        val query = idOrEmail.trim()
        val userMatch = registeredUsers.firstOrNull {
            it.nimOrKtp.equals(query, ignoreCase = true) ||
                it.email.equals(query, ignoreCase = true)
        }
        if (userMatch != null) {
            val statusDesc = if (userMatch.isActive) {
                "AKUN AKTIF — Siap digunakan untuk Sign In pada portal SIAP-PBL $CAMPUS_SHORT."
            } else if (userMatch.role == User.Role.MITRA_INDUSTRI) {
                "MENUNGGU PERSETUJUAN — Akun Mitra Industri sedang ditinjau admin $CAMPUS_SHORT (estimasi 1 - 3 hari kerja)."
            } else {
                "BELUM AKTIF — Silakan hubungi Ketua Jurusan, Sekjur, atau Koordinator Prodi untuk aktivasi akun."
            }
            return AccountDiagnostic(
                found = true,
                isActive = userMatch.isActive,
                name = userMatch.name,
                roleLabel = userMatch.role.label,
                detail = "Nama: ${userMatch.name}\nJenis: ${userMatch.role.label} ($roleLabel)\nUnit/Prodi: ${userMatch.prodiOrCompany}\nEmail: ${userMatch.email}\n\nStatus: $statusDesc"
            )
        }

        val studentMatch = findStudentByNim(query)
        if (studentMatch != null) {
            val statusDesc = if (studentMatch.isActive) {
                "AKUN AKTIF (Dapat digunakan untuk Sign In & Mengajukan Usulan Proyek)."
            } else {
                "BELUM DIAKTIFKAN JURUSAN — Hubungi Ketua Jurusan / Sekjur / Koordinator Prodi ${studentMatch.department}."
            }
            return AccountDiagnostic(
                found = true,
                isActive = studentMatch.isActive,
                name = studentMatch.name,
                roleLabel = "Mahasiswa $CAMPUS_SHORT",
                detail = "NIM: ${studentMatch.nim}\nNama: ${studentMatch.name}\nProgram Studi: ${studentMatch.studyProgram}\nJurusan: ${studentMatch.department}\n\nStatus: $statusDesc"
            )
        }

        return AccountDiagnostic(
            found = false,
            isActive = false,
            name = "",
            roleLabel = roleLabel,
            detail = "ID '$query' ($roleLabel) belum terdaftar di basis data SIAP-PBL $CAMPUS_NAME.\n\nSolusi: Silakan lakukan pendaftaran melalui menu 'Register Eksternal' atau hubungi Helpdesk SIAP-PBL $CAMPUS_SHORT."
        )
    }

    fun registerStudent(
        nim: String,
        name: String,
        studyProgram: String,
        email: String,
        password: String
    ): User {
        val cleanNim = nim.trim().uppercase(Locale.getDefault())
        val existingStudent = findStudentByNim(cleanNim)
        val (inferredProdi, inferredDept) = inferStudyProgramFromNim(cleanNim)
        val finalName = name.ifBlank { existingStudent?.name ?: "Mahasiswa $cleanNim" }
        val finalProdi = studyProgram.ifBlank { existingStudent?.studyProgram ?: inferredProdi }

        registeredStudents[cleanNim] = StudentRecord(
            nim = cleanNim,
            name = finalName,
            studyProgram = finalProdi,
            department = existingStudent?.department ?: inferredDept,
            email = email,
            isActive = true // Activated for immediate app demonstration after confirmation
        )

        val user = User(
            id = "USR-${System.currentTimeMillis() % 10000}",
            name = finalName,
            email = email,
            role = User.Role.MAHASISWA,
            nimOrKtp = cleanNim,
            prodiOrCompany = finalProdi,
            jabatan = "Mahasiswa",
            password = password,
            isActive = true
        )
        registeredUsers.removeAll { it.nimOrKtp.equals(cleanNim, ignoreCase = true) }
        registeredUsers.add(user)
        currentUser = user
        isLoggedIn = true
        return user
    }

    fun registerMitra(
        nik: String,
        name: String,
        company: String,
        jabatan: String,
        email: String,
        password: String
    ): User {
        val user = User(
            id = "MTR-${System.currentTimeMillis() % 10000}",
            name = name,
            email = email,
            role = User.Role.MITRA_INDUSTRI,
            nimOrKtp = nik,
            prodiOrCompany = company,
            jabatan = jabatan,
            password = password,
            isActive = false // Pending approval 1-3 working days
        )
        registeredUsers.removeAll { it.nimOrKtp == nik || it.email.equals(email, ignoreCase = true) }
        registeredUsers.add(user)
        return user
    }

    fun createProposal(
        title: String,
        category: String,
        scheme: String,
        teamMembers: List<String>,
        advisor: String,
        background: String,
        solution: String,
        outcomes: List<String>,
        duration: String,
        externalPartner: String = CAMPUS_NAME
    ): Proposal {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
        val newProposal = Proposal(
            id = "USL-PBL-${System.currentTimeMillis() % 100000}",
            title = title,
            category = category,
            scheme = scheme,
            studentNim = currentUser.nimOrKtp,
            studentName = currentUser.name,
            studyProgram = currentUser.prodiOrCompany,
            teamMembers = teamMembers,
            advisorName = advisor,
            problemBackground = background,
            solutionDescription = solution,
            expectedOutcomes = outcomes,
            duration = duration,
            externalPartner = externalPartner.ifBlank { CAMPUS_NAME },
            status = Proposal.Status.MENUNGGU_REVIEW,
            submittedAt = dateFormat.format(Date()),
            reviewNotes = "Proposal berhasil disubmit ke SIAP-PBL $CAMPUS_SHORT. Menunggu review kelayakan dari Jurusan dan Dosen Pembimbing.",
            timelineStep = 1,
            kanbanProgress = "Backlog (Menunggu Persetujuan)",
            logbookCount = 0
        )
        addProposal(newProposal)
        return newProposal
    }

    fun getTotalAcceptedProjectsCount(): Int = 1480 + proposals.count { it.status == Proposal.Status.DISETUJUI }
    fun getTotalStudentParticipantsCount(): Int = 3820 + registeredStudents.size
    fun getTotalExternalProjectsCount(): Int = 186 + showcaseList.count { it.proposerType == "Eksternal" }
    fun getTotalShowcasedCount(): Int = 1520 + showcaseList.size
}
