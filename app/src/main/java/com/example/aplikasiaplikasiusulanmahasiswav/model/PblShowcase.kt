package com.example.aplikasiaplikasiusulanmahasiswav.model

data class PblShowcase(
    val id: String,
    val title: String,
    val category: String,
    val year: String,
    val abstractText: String,
    val team: String,
    val advisor: String,
    val externalPartner: String = "Politeknik Negeri Batam"
)
