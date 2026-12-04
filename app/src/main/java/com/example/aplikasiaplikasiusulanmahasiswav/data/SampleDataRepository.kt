package com.example.aplikasiaplikasiusulanmahasiswav.data

import com.example.aplikasiaplikasiusulanmahasiswav.model.PblShowcase
import com.example.aplikasiaplikasiusulanmahasiswav.model.Proposal
import com.example.aplikasiaplikasiusulanmahasiswav.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SampleDataRepository {

    data class StudentRecord(
        val nim: String,
        val name: String,
        val studyProgram: String,
        val email: String
    )

    // Pre-registered students database for NIM auto-complete
    val registeredStudents = mutableMapOf(
        "3312301001" to StudentRecord("3312301001", "Ahmad Fauzi", "D4 Rekayasa Perangkat Lunak", "ahmad.fauzi@polibatam.ac.id"),
        "3312301042" to StudentRecord("3312301042", "Siti Rahmawati", "D4 Rekayasa Perangkat Lunak", "siti.rahma@polibatam.ac.id"),
        "4342301015" to StudentRecord("4342301015", "Budi Santoso", "D3 Teknik Informatika", "budi.santoso@polibatam.ac.id"),
        "3322201088" to StudentRecord("3322201088", "Dian Permata", "D4 Teknik Multimedia Jaringan", "dian.permata@polibatam.ac.id"),
        "3312201020" to StudentRecord("3312201020", "Muhammad Rizky", "D4 Rekayasa Keamanan Siber", "m.rizky@polibatam.ac.id"),
        "4332101033" to StudentRecord("4332101033", "Nadia Putri", "D3 Teknik Geomatika", "nadia.putri@polibatam.ac.id")
    )

    // Current logged in user (default student Ahmad Fauzi)
    var currentUser: User = User(
        id = "USR-001",
        name = "Ahmad Fauzi",
        email = "ahmad.fauzi@polibatam.ac.id",
        role = User.Role.MAHASISWA,
        nimOrKtp = "3312301001",
        prodiOrCompany = "D4 Rekayasa Perangkat Lunak",
        jabatan = "Mahasiswa",
        isActive = true
    )

    val advisorsList = listOf(
        "Dr. Supardianto, S.ST., M.Eng.",
        "Dr. Eko Purwanto, S.T., M.Kom.",
        "Ir. Ahmad Dahlan, M.T.",
        "Fitri Handayani, S.Kom., M.Cs.",
        "Bambang Hendrawan, S.T., M.S.M.",
        "Nurul Aini, S.Kom., M.Kom."
    )

    val categoriesList = listOf(
        "Rekayasa Web & Cloud",
        "Mobile Application (Android/iOS)",
        "Internet of Things (IoT) & Smart Devices",
        "Artificial Intelligence & Machine Learning",
        "Multimedia, Game & VR/AR",
        "Keamanan Siber & Jaringan"
    )

    // In-memory proposal storage
    private val proposals = mutableListOf(
        Proposal(
            id = "USL-PBL-2026-001",
            title = "Sistem Deteksi Anomali Jaringan Kampus Berbasis Deep Learning",
            category = "Keamanan Siber & Jaringan",
            scheme = "Kelompok",
            studentNim = "3312301001",
            studentName = "Ahmad Fauzi",
            studyProgram = "D4 Rekayasa Perangkat Lunak",
            teamMembers = listOf("Ahmad Fauzi (3312301001)", "Muhammad Rizky (3312201020)"),
            advisorName = "Dr. Supardianto, S.ST., M.Eng.",
            problemBackground = "Peningkatan trafik jaringan WiFi kampus sering mengalami serangan botnet dan DDoS kecil yang sulit dideteksi sistem firewall statis.",
            solutionDescription = "Mengembangkan IDS cerdas berbasis algoritma LSTM untuk memantau paket data secara real-time dan memberikan peringatan otomatis kepada sysadmin.",
            expectedOutcomes = listOf("Aplikasi Monitoring Dashboard Web", "Model Deep Learning Akurasi 96%", "Laporan Akhir PBL & HKI"),
            duration = "1 Semester (Ganjil 2026/2027)",
            status = Proposal.Status.DISETUJUI,
            submittedAt = "10 Oktober 2026",
            reviewNotes = "Proposal sangat komprehensif dan relevan dengan roadmap riset Jurusan Teknik Informatika. Pembimbing resmi ditetapkan.",
            timelineStep = 4
        ),
        Proposal(
            id = "USL-PBL-2026-002",
            title = "Smart Agriculture Monitoring IoT Dashboard untuk Petani Hidroponik Batam",
            category = "Internet of Things (IoT) & Smart Devices",
            scheme = "Kelompok",
            studentNim = "3312301001",
            studentName = "Ahmad Fauzi",
            studyProgram = "D4 Rekayasa Perangkat Lunak",
            teamMembers = listOf("Ahmad Fauzi (3312301001)", "Siti Rahmawati (3312301042)", "Budi Santoso (4342301015)"),
            advisorName = "Ir. Ahmad Dahlan, M.T.",
            problemBackground = "Petani sayuran hidroponik di pulau Batam kesulitan mengontrol kadar pH dan nutrisi secara berkala ketika cuaca ekstrem panas.",
            solutionDescription = "Sistem perangkat keras ESP32 terhubung sensor pH, TDS, dan suhu dengan aplikasi mobile Android untuk automasi pompa nutrisi.",
            expectedOutcomes = listOf("Perangkat Prototype IoT", "Aplikasi Android Mobile", "Dokumentasi & HKI"),
            duration = "1 Semester (Ganjil 2026/2027)",
            status = Proposal.Status.MENUNGGU_REVIEW,
            submittedAt = "12 Oktober 2026",
            reviewNotes = "Sedang dalam tahap verifikasi kesesuaian laboratorium dan ketersediaan komponen hardware oleh koordinator PBL.",
            timelineStep = 2
        ),
        Proposal(
            id = "USL-PBL-2026-003",
            title = "Aplikasi Marketplace Usaha Kreatif Mahasiswa Polibatam (PBL Hub)",
            category = "Rekayasa Web & Cloud",
            scheme = "Mandiri",
            studentNim = "3312301001",
            studentName = "Ahmad Fauzi",
            studyProgram = "D4 Rekayasa Perangkat Lunak",
            teamMembers = listOf("Ahmad Fauzi (3312301001)"),
            advisorName = "Fitri Handayani, S.Kom., M.Cs.",
            problemBackground = "Hasil karya dan produk fisik mahasiswa belum memiliki kanal terpadu untuk dipasarkan ke civitas akademika dan alumni.",
            solutionDescription = "Membangun platform e-commerce katalog berbasis progressive web app dengan integrasi payment gateway QRIS.",
            expectedOutcomes = listOf("Sistem Web E-Commerce Siap Pakai", "Laporan Akhir"),
            duration = "1 Semester (Ganjil 2026/2027)",
            status = Proposal.Status.PERLU_REVISI,
            submittedAt = "08 Oktober 2026",
            reviewNotes = "Harap tambahkan analisis keamanan data transaksi dan konfirmasi apakah ada mitra tenant yang bersedia menjadi pilot project.",
            timelineStep = 3
        )
    )

    val showcaseList = listOf(
        PblShowcase(
            id = "SHW-01",
            title = "Sistem Manajemen Inventaris Logistik Pelabuhan Batam",
            category = "Rekayasa Web & Cloud",
            year = "2025/2026",
            abstractText = "Solusi digital pelacakan kontainer dan audit logistik pelabuhan terintegrasi RFID dan sistem web modern.",
            team = "Tim Alpha TRPL",
            advisor = "Dr. Supardianto, S.ST., M.Eng.",
            externalPartner = "PT Pelabuhan Batam Persero"
        ),
        PblShowcase(
            id = "SHW-02",
            title = "Autonomous Underwater Robot (AUV) Navigasi Sensor Sonar",
            category = "Otomasi & Hardware",
            year = "2025/2026",
            abstractText = "Robot bawah air nirawak untuk inspeksi pipa minyak bawah laut di perairan Kepulauan Riau.",
            team = "Tim Robotika Polibatam",
            advisor = "Dr. Eko Purwanto, S.T., M.Kom.",
            externalPartner = "Ditjen Dikti & Industri Maritim"
        ),
        PblShowcase(
            id = "SHW-03",
            title = "Platform AI Pengenal Bahasa Isyarat BISINDO Real-Time",
            category = "Artificial Intelligence",
            year = "2025/2026",
            abstractText = "Aplikasi komputer vision berbasis MediaPipe untuk menerjemahkan bahasa isyarat Indonesia secara real-time ke suara.",
            team = "Tim Inovasi Mahasiswa Informatika",
            advisor = "Fitri Handayani, S.Kom., M.Cs."
        )
    )

    fun getProposals(): List<Proposal> {
        return proposals.toList()
    }

    fun addProposal(proposal: Proposal) {
        proposals.add(0, proposal)
    }

    fun findStudentByNim(nim: String): StudentRecord? {
        val trimmed = nim.trim()
        if (registeredStudents.containsKey(trimmed)) {
            return registeredStudents[trimmed]
        }
        // If 10 digits and not in map, generate realistic default
        if (trimmed.length >= 8) {
            val generated = StudentRecord(
                nim = trimmed,
                name = "Mahasiswa Polibatam ($trimmed)",
                studyProgram = "D4 Rekayasa Perangkat Lunak",
                email = "mhs.$trimmed@polibatam.ac.id"
            )
            registeredStudents[trimmed] = generated
            return generated
        }
        return null
    }

    fun registerStudent(
        nim: String,
        name: String,
        studyProgram: String,
        email: String,
        password: String
    ): User {
        val user = User(
            id = "USR-${System.currentTimeMillis() % 10000}",
            name = name.ifBlank { "Mahasiswa $nim" },
            email = email,
            role = User.Role.MAHASISWA,
            nimOrKtp = nim,
            prodiOrCompany = studyProgram.ifBlank { "Politeknik Negeri Batam" },
            jabatan = "Mahasiswa",
            isActive = true
        )
        currentUser = user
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
            isActive = false // Pending approval
        )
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
        duration: String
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
            status = Proposal.Status.MENUNGGU_REVIEW,
            submittedAt = dateFormat.format(Date()),
            reviewNotes = "Proposal berhasil disubmit ke SIAP-PBL. Menunggu review kelayakan dari Jurusan dan Dosen Pembimbing.",
            timelineStep = 1
        )
        addProposal(newProposal)
        return newProposal
    }
}
