package com.example.aplikasiaplikasiusulanmahasiswav.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: Role,
    val nimOrKtp: String,
    val prodiOrCompany: String,
    val jabatan: String,
    val isActive: Boolean = true
) {
    enum class Role {
        MAHASISWA,
        MITRA_INDUSTRI,
        DOSEN
    }
}
