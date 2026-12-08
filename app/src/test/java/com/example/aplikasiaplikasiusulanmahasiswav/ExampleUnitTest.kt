package com.example.aplikasiaplikasiusulanmahasiswav

import com.example.aplikasiaplikasiusulanmahasiswav.data.SampleDataRepository
import com.example.aplikasiaplikasiusulanmahasiswav.model.Proposal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun campusBranding_isPolitaniSamarinda() {
        assertEquals("Politeknik Pertanian Negeri Samarinda", SampleDataRepository.CAMPUS_NAME)
        assertTrue(SampleDataRepository.showcaseList.isNotEmpty())
        assertTrue(
            SampleDataRepository.registeredStudents.values.all {
                it.email.endsWith("@politanisamarinda.ac.id")
            }
        )
    }

    @Test
    fun passwordValidation_enforcesUpperLowerDigitAndLength() {
        assertFalse(SampleDataRepository.isValidPassword("Ab1"))
        assertFalse(SampleDataRepository.isValidPassword("abcdefgh"))
        assertFalse(SampleDataRepository.isValidPassword("ABCDEFG1"))
        assertFalse(SampleDataRepository.isValidPassword("Abcdefgh"))
        assertTrue(SampleDataRepository.isValidPassword("Politani2026"))
    }

    @Test
    fun emailValidation_checksFormat() {
        assertTrue(SampleDataRepository.isValidEmail("mhs@politanisamarinda.ac.id"))
        assertFalse(SampleDataRepository.isValidEmail("invalid-email"))
        assertFalse(SampleDataRepository.isValidEmail("a b@domain.com"))
    }

    @Test
    fun authenticate_handlesInvalidRoleAndValidCredentials() {
        val noRole = SampleDataRepository.authenticate(0, "2316001001", "Pbl12345")
        assertTrue(noRole is SampleDataRepository.AuthResult.Error)

        val validStudent = SampleDataRepository.authenticate(1, "2316001001", "Pbl12345")
        assertTrue(validStudent is SampleDataRepository.AuthResult.Success)
        assertEquals("Ahmad Fauzi", (validStudent as SampleDataRepository.AuthResult.Success).user.name)

        val wrongPass = SampleDataRepository.authenticate(1, "2316001001", "wrong")
        assertTrue(wrongPass is SampleDataRepository.AuthResult.Error)
    }

    @Test
    fun checkAccountStatus_detectsPendingAndMissingAccounts() {
        val pendingStudent = SampleDataRepository.checkAccountStatus("Internal", "H231300033")
        assertTrue(pendingStudent.found)
        assertFalse(pendingStudent.isActive)

        val unknownUser = SampleDataRepository.checkAccountStatus("Eksternal", "9999999999")
        assertFalse(unknownUser.found)
    }

    @Test
    fun proposalLifecycle_createReviewAndUpdateWorks() {
        val initialCount = SampleDataRepository.getProposals().size
        val created = SampleDataRepository.createProposal(
            title = "Sistem Pemantauan Lahan Gambut",
            category = "GIS, Geomatika & Pemetaan Lahan",
            scheme = "Kelompok",
            teamMembers = listOf("Ahmad Fauzi (2316001001)"),
            advisor = SampleDataRepository.advisorsList.first(),
            background = "Risiko kekeringan lahan gambut.",
            solution = "Sensor kelembaban + WebGIS.",
            outcomes = listOf("WebGIS"),
            duration = SampleDataRepository.durationsList.first()
        )
        assertEquals(initialCount + 1, SampleDataRepository.getProposals().size)
        assertEquals(Proposal.Status.MENUNGGU_REVIEW, created.status)

        val reviewed = SampleDataRepository.reviewProposal(
            created.id,
            Proposal.Status.PERLU_REVISI,
            "Tambahkan peta lokasi"
        )
        assertTrue(reviewed)
        val afterReview = SampleDataRepository.getProposals().firstOrNull { it.id == created.id }
        assertNotNull(afterReview)
        assertEquals(Proposal.Status.PERLU_REVISI, afterReview?.status)

        SampleDataRepository.deleteProposal(created.id)
        assertEquals(initialCount, SampleDataRepository.getProposals().size)
    }
}
