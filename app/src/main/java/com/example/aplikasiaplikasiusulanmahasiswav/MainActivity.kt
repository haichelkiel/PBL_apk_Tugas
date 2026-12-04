package com.example.aplikasiaplikasiusulanmahasiswav

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplikasiaplikasiusulanmahasiswav.data.SampleDataRepository
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.ActivityMainBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogCheckAkunBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogCreateProposalBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogPanduanBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogProposalDetailBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogResetPasswordBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogShowcaseBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.ItemProposalBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.ItemShowcaseBinding
import com.example.aplikasiaplikasiusulanmahasiswav.model.Proposal

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentFilter: Proposal.Status? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupNavigation()
        setupHomeView()
        setupLoginView()
        setupRegisterView()
        setupUsulanView()

        // Default screen is Home before login (matching user's request)
        showView(R.id.menu_home)
    }

    private var isNavigating = false

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (isNavigating) return@setOnItemSelectedListener true
            showView(item.itemId, updateBottomNav = false)
            true
        }
    }

    private fun showView(menuId: Int, updateBottomNav: Boolean = true) {
        binding.viewHome.root.visibility = if (menuId == R.id.menu_home) View.VISIBLE else View.GONE
        binding.viewLogin.root.visibility = if (menuId == R.id.menu_login) View.VISIBLE else View.GONE
        binding.viewRegister.root.visibility = if (menuId == R.id.menu_register) View.VISIBLE else View.GONE
        binding.viewUsulan.root.visibility = if (menuId == R.id.menu_usulan) View.VISIBLE else View.GONE

        if (updateBottomNav && binding.bottomNavigation.selectedItemId != menuId) {
            isNavigating = true
            binding.bottomNavigation.selectedItemId = menuId
            isNavigating = false
        }

        if (menuId == R.id.menu_usulan) {
            refreshUsulanDashboard()
        }
    }

    // ==========================================
    // 1. HOME VIEW (Image 1)
    // ==========================================
    private fun setupHomeView() {
        val home = binding.viewHome

        home.btnNavHome.setOnClickListener {
            showView(R.id.menu_home)
        }

        home.btnNavTentang.setOnClickListener {
            showPanduanDialog()
        }

        home.btnNavRegister.setOnClickListener {
            showView(R.id.menu_register)
        }

        home.btnNavLogin.setOnClickListener {
            showView(R.id.menu_login)
        }

        home.btnHeroShowcase.setOnClickListener {
            showShowcaseDialog()
        }
    }

    // ==========================================
    // 2. LOGIN VIEW (Image 2)
    // ==========================================
    private fun setupLoginView() {
        val login = binding.viewLogin

        // Spinner Jenis User with "Pilih Jenis User" as first option matching screenshot
        val userTypes = arrayOf(
            "Pilih Jenis User",
            "Mahasiswa",
            "Mitra Industri",
            "Dosen / Reviewer",
            "Pengelola Jurusan"
        )
        val adapter = ArrayAdapter(this, R.layout.item_spinner_login, userTypes)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        login.spUserType.adapter = adapter
        login.spUserType.setSelection(0)

        // Clear input text so exact hints "ID Learning" and "Password" are displayed
        login.etLoginId.setText("")
        login.etLoginPassword.setText("")

        login.btnSignIn.setOnClickListener {
            val enteredId = login.etLoginId.text.toString().trim()
            val enteredPass = login.etLoginPassword.text.toString().trim()

            if (enteredId.isEmpty()) {
                login.etLoginId.error = "Masukkan ID Learning / NIM"
                return@setOnClickListener
            }
            if (enteredPass.isEmpty()) {
                login.etLoginPassword.error = "Masukkan Password"
                return@setOnClickListener
            }

            // Student lookup if entered
            val foundStudent = SampleDataRepository.findStudentByNim(enteredId)
            if (foundStudent != null) {
                SampleDataRepository.currentUser = SampleDataRepository.currentUser.copy(
                    nimOrKtp = foundStudent.nim,
                    name = foundStudent.name,
                    prodiOrCompany = foundStudent.studyProgram,
                    email = foundStudent.email
                )
            }

            Toast.makeText(this, "Login Berhasil sebagai ${SampleDataRepository.currentUser.name}", Toast.LENGTH_SHORT).show()
            showView(R.id.menu_usulan)
        }

        // Red links (Image 2)
        login.tvResetPassword.setOnClickListener {
            showResetPasswordDialog()
        }

        login.tvCheckAkun.setOnClickListener {
            showCheckAkunDialog()
        }

        login.tvPanduan.setOnClickListener {
            showPanduanDialog()
        }
    }

    // ==========================================
    // 3. REGISTER VIEW (Images 3, 4, 5)
    // ==========================================
    private fun setupRegisterView() {
        val reg = binding.viewRegister

        // Top navigation tabs
        reg.btnHeaderLogin.setOnClickListener {
            showView(R.id.menu_login)
        }

        reg.ivHeaderExit.setOnClickListener {
            showView(R.id.menu_home)
        }

        // Dropdown Registrasi Sebagai
        val roleOptions = arrayOf(
            getString(R.string.opt_pilih_tipe),
            getString(R.string.opt_mitra_industri),
            getString(R.string.opt_mahasiswa_polibatam)
        )
        val roleAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roleOptions)
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        reg.spRegRole.adapter = roleAdapter

        reg.spRegRole.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> { // -- Pilih Tipe Registrasi -- (Image 1)
                        reg.containerMitra.visibility = View.GONE
                        reg.containerMahasiswa.visibility = View.GONE
                    }
                    1 -> { // Mitra Industri (Image 2)
                        reg.containerMitra.visibility = View.VISIBLE
                        reg.containerMahasiswa.visibility = View.GONE
                    }
                    2 -> { // Mahasiswa Polibatam (Image 3)
                        reg.containerMitra.visibility = View.GONE
                        reg.containerMahasiswa.visibility = View.VISIBLE
                    }
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        // Mahasiswa Form: NIM Auto-completion
        reg.etMhsNim.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val nim = s?.toString()?.trim() ?: ""
                val student = SampleDataRepository.findStudentByNim(nim)
                if (student != null) {
                    reg.etMhsNama.setText(student.name)
                    reg.etMhsProdi.setText(student.studyProgram)
                    if (reg.etMhsEmail.text.isNullOrEmpty()) {
                        reg.etMhsEmail.setText(student.email)
                    }
                } else if (nim.length < 8) {
                    reg.etMhsNama.setText("")
                    reg.etMhsProdi.setText("")
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Mahasiswa Form: Registrasi Submission
        reg.btnSubmitMahasiswa.setOnClickListener {
            val nim = reg.etMhsNim.text.toString().trim()
            val nama = reg.etMhsNama.text.toString().trim()
            val prodi = reg.etMhsProdi.text.toString().trim()
            val email = reg.etMhsEmail.text.toString().trim()
            val pass1 = reg.etMhsPassword.text.toString()
            val pass2 = reg.etMhsPasswordRepeat.text.toString()

            if (nim.isEmpty()) {
                reg.etMhsNim.error = "NIM wajib diisi"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                reg.etMhsEmail.error = "Email wajib diisi"
                return@setOnClickListener
            }
            if (pass1.length < 8) {
                reg.etMhsPassword.error = "Password minimal 8 karakter"
                return@setOnClickListener
            }
            if (pass1 != pass2) {
                reg.etMhsPasswordRepeat.error = "Konfirmasi password tidak sesuai"
                return@setOnClickListener
            }

            val newUser = SampleDataRepository.registerStudent(nim, nama, prodi, email, pass1)

            AlertDialog.Builder(this)
                .setTitle("Registrasi Berhasil!")
                .setMessage("Akun Pengusul Mahasiswa atas nama $nama ($nim) berhasil terdaftar.\n\nSesuai petunjuk sistem:\nMahasiswa selanjutnya harus menghubungi pihak Jurusan (Ketua Jurusan/Sekjur/KPS) untuk mengaktifkan akun tersebut.")
                .setPositiveButton("Buka Aplikasi Usulan") { _, _ ->
                    showView(R.id.menu_usulan)
                }
                .setCancelable(false)
                .show()
        }

        // Mitra Industri Form: Registrasi Submission
        reg.btnSubmitMitra.setOnClickListener {
            val nik = reg.etMitraNik.text.toString().trim()
            val nama = reg.etMitraNama.text.toString().trim()
            val instansi = reg.etMitraInstansi.text.toString().trim()
            val jabatan = reg.etMitraJabatan.text.toString().trim()
            val email = reg.etMitraEmail.text.toString().trim()
            val pass1 = reg.etMitraPassword.text.toString()
            val pass2 = reg.etMitraPasswordRepeat.text.toString()

            if (nik.length < 16) {
                reg.etMitraNik.error = "Masukkan 16 digit NIK yang valid"
                return@setOnClickListener
            }
            if (nama.isEmpty()) {
                reg.etMitraNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (instansi.isEmpty()) {
                reg.etMitraInstansi.error = "Instansi wajib diisi"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                reg.etMitraEmail.error = "Email wajib diisi"
                return@setOnClickListener
            }
            if (pass1 != pass2) {
                reg.etMitraPasswordRepeat.error = "Password tidak sama"
                return@setOnClickListener
            }

            SampleDataRepository.registerMitra(nik, nama, instansi, jabatan, email, pass1)

            AlertDialog.Builder(this)
                .setTitle("Registrasi Mitra Diterima")
                .setMessage("Data registrasi Anda telah disimpan.\n\nSesuai catatan sistem:\nData akan menunggu persetujuan dari pihak Polibatam, Bapak/Ibu dapat menunggu 1 - 3 hari kerja untuk pengaktifan data Pengguna.")
                .setPositiveButton("OK") { _, _ ->
                    showView(R.id.menu_login)
                }
                .show()
        }
    }

    // ==========================================
    // 4. USULAN MAHASISWA VIEW (Core Feature)
    // ==========================================
    private fun setupUsulanView() {
        val usulan = binding.viewUsulan

        usulan.ivLogoutUsulan.setOnClickListener {
            Toast.makeText(this, "Keluar dari sesi mahasiswa", Toast.LENGTH_SHORT).show()
            showView(R.id.menu_login)
        }

        usulan.btnOpenCreateProposal.setOnClickListener {
            showCreateProposalDialog()
        }

        // Filter chips setup
        usulan.chipFilterAll.setOnClickListener {
            currentFilter = null
            updateFilterChipsUI(usulan.chipFilterAll)
            renderProposalsList()
        }

        usulan.chipFilterPending.setOnClickListener {
            currentFilter = Proposal.Status.MENUNGGU_REVIEW
            updateFilterChipsUI(usulan.chipFilterPending)
            renderProposalsList()
        }

        usulan.chipFilterApproved.setOnClickListener {
            currentFilter = Proposal.Status.DISETUJUI
            updateFilterChipsUI(usulan.chipFilterApproved)
            renderProposalsList()
        }

        usulan.chipFilterRevision.setOnClickListener {
            currentFilter = Proposal.Status.PERLU_REVISI
            updateFilterChipsUI(usulan.chipFilterRevision)
            renderProposalsList()
        }

        refreshUsulanDashboard()
    }

    private fun updateFilterChipsUI(selectedView: View) {
        val usulan = binding.viewUsulan
        val chips = listOf(
            usulan.chipFilterAll,
            usulan.chipFilterPending,
            usulan.chipFilterApproved,
            usulan.chipFilterRevision
        )

        for (chip in chips) {
            if (chip == selectedView) {
                chip.setBackgroundResource(R.drawable.btn_primary)
                chip.setTextColor(ContextCompat.getColor(this, R.color.white))
            } else {
                chip.setBackgroundResource(R.drawable.bg_notice_box)
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_main))
            }
        }
    }

    private fun refreshUsulanDashboard() {
        val usulan = binding.viewUsulan
        val user = SampleDataRepository.currentUser

        usulan.tvStudentName.text = user.name
        usulan.tvStudentNimProdi.text = "NIM: ${user.nimOrKtp} • ${user.prodiOrCompany}"

        val allProposals = SampleDataRepository.getProposals()
        val approvedCount = allProposals.count { it.status == Proposal.Status.DISETUJUI }
        val pendingCount = allProposals.count { it.status == Proposal.Status.MENUNGGU_REVIEW }
        val revisionCount = allProposals.count { it.status == Proposal.Status.PERLU_REVISI || it.status == Proposal.Status.DITOLAK }

        usulan.tvCountTotal.text = allProposals.size.toString()
        usulan.tvCountApproved.text = approvedCount.toString()
        usulan.tvCountPending.text = pendingCount.toString()
        usulan.tvCountRevision.text = revisionCount.toString()

        renderProposalsList()
    }

    private fun renderProposalsList() {
        val usulan = binding.viewUsulan
        usulan.containerProposalsList.removeAllViews()

        val allProposals = SampleDataRepository.getProposals()
        val filtered = if (currentFilter == null) {
            allProposals
        } else {
            allProposals.filter { it.status == currentFilter }
        }

        if (filtered.isEmpty()) {
            usulan.emptyStateProposals.visibility = View.VISIBLE
        } else {
            usulan.emptyStateProposals.visibility = View.GONE
            for (proposal in filtered) {
                val itemBinding = ItemProposalBinding.inflate(layoutInflater, usulan.containerProposalsList, false)

                itemBinding.tvProposalCategory.text = proposal.category
                itemBinding.tvProposalTitle.text = proposal.title
                itemBinding.tvProposalStudent.text = "Pengusul: ${proposal.studentName} (${proposal.studentNim})"
                itemBinding.tvProposalAdvisor.text = "Pembimbing: ${proposal.advisorName}"
                itemBinding.tvProposalSnippet.text = proposal.solutionDescription
                itemBinding.tvProposalDate.text = "Diajukan: ${proposal.submittedAt}"

                // Status chip color
                when (proposal.status) {
                    Proposal.Status.DISETUJUI -> {
                        itemBinding.tvProposalStatus.text = "Disetujui"
                        itemBinding.tvProposalStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.status_approved))
                    }
                    Proposal.Status.MENUNGGU_REVIEW -> {
                        itemBinding.tvProposalStatus.text = "Menunggu Review"
                        itemBinding.tvProposalStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.status_pending))
                    }
                    Proposal.Status.PERLU_REVISI -> {
                        itemBinding.tvProposalStatus.text = "Perlu Revisi"
                        itemBinding.tvProposalStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.status_rejected))
                    }
                    Proposal.Status.DITOLAK -> {
                        itemBinding.tvProposalStatus.text = "Ditolak"
                        itemBinding.tvProposalStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.text_muted))
                    }
                }

                itemBinding.btnViewDetail.setOnClickListener {
                    showProposalDetailDialog(proposal)
                }

                itemBinding.root.setOnClickListener {
                    showProposalDetailDialog(proposal)
                }

                usulan.containerProposalsList.addView(itemBinding.root)
            }
        }
    }

    // ==========================================
    // 5. DIALOGS & ACTION HANDLERS
    // ==========================================
    private fun showCreateProposalDialog() {
        val dialog = Dialog(this, android.R.style.Theme_DeviceDefault_Light_NoActionBar_Fullscreen)
        val dBinding = DialogCreateProposalBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)

        // Spinners
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, SampleDataRepository.categoriesList)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dBinding.spNewProposalCategory.adapter = catAdapter

        val advAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, SampleDataRepository.advisorsList)
        advAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dBinding.spNewProposalAdvisor.adapter = advAdapter

        dBinding.ivCloseDialog.setOnClickListener {
            dialog.dismiss()
        }

        dBinding.btnCancelProposal.setOnClickListener {
            dialog.dismiss()
        }

        dBinding.btnSubmitProposal.setOnClickListener {
            val title = dBinding.etNewProposalTitle.text.toString().trim()
            val category = dBinding.spNewProposalCategory.selectedItem.toString()
            val scheme = if (dBinding.rbKelompok.isChecked) "Kelompok" else "Mandiri"
            val members = dBinding.etNewProposalMembers.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val advisor = dBinding.spNewProposalAdvisor.selectedItem.toString()
            val background = dBinding.etNewProposalBackground.text.toString().trim()
            val solution = dBinding.etNewProposalSolution.text.toString().trim()

            if (title.isEmpty()) {
                dBinding.etNewProposalTitle.error = "Judul usulan proyek wajib diisi"
                return@setOnClickListener
            }
            if (background.isEmpty()) {
                dBinding.etNewProposalBackground.error = "Latar belakang masalah wajib diisi"
                return@setOnClickListener
            }
            if (solution.isEmpty()) {
                dBinding.etNewProposalSolution.error = "Solusi dan rencana kerja wajib diisi"
                return@setOnClickListener
            }

            val outcomes = mutableListOf<String>()
            if (dBinding.cbOutcomeApp.isChecked) outcomes.add("Aplikasi / Sistem Siap Uji")
            if (dBinding.cbOutcomeReport.isChecked) outcomes.add("Laporan Akhir & Dokumen Teknis")
            if (dBinding.cbOutcomeHki.isChecked) outcomes.add("Sertifikat HKI / Publikasi")

            SampleDataRepository.createProposal(
                title = title,
                category = category,
                scheme = scheme,
                teamMembers = members.ifEmpty { listOf("${SampleDataRepository.currentUser.name} (${SampleDataRepository.currentUser.nimOrKtp})") },
                advisor = advisor,
                background = background,
                solution = solution,
                outcomes = outcomes,
                duration = "1 Semester (Ganjil 2026/2027)"
            )

            dialog.dismiss()
            Toast.makeText(this, "Usulan Proyek PBL Berhasil Dikirim!", Toast.LENGTH_LONG).show()
            refreshUsulanDashboard()
        }

        dialog.show()
    }

    private fun showProposalDetailDialog(proposal: Proposal) {
        val dialog = Dialog(this)
        val dBinding = DialogProposalDetailBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dBinding.tvDetailCategory.text = proposal.category
        dBinding.tvDetailStatus.text = proposal.status.displayName
        dBinding.tvDetailTitle.text = proposal.title
        dBinding.tvDetailCode.text = "Kode: ${proposal.id} • Tanggal: ${proposal.submittedAt}"
        dBinding.tvDetailStudent.text = "Ketua Pengusul: ${proposal.studentName} (${proposal.studentNim}) - ${proposal.studyProgram}"
        dBinding.tvDetailTeam.text = "Anggota: ${proposal.teamMembers.joinToString(", ")}"
        dBinding.tvDetailAdvisor.text = "Pembimbing / Manpro: ${proposal.advisorName}"
        dBinding.tvDetailBackground.text = proposal.problemBackground
        dBinding.tvDetailSolution.text = proposal.solutionDescription
        dBinding.tvDetailOutcomes.text = "Target Luaran: ${proposal.expectedOutcomes.joinToString(" • ")}"
        dBinding.tvDetailReviewNotes.text = proposal.reviewNotes.ifEmpty { "Belum ada catatan tambahan dari reviewer jurusan." }

        // Timeline step indicators
        dBinding.tvStep1.setTextColor(ContextCompat.getColor(this, R.color.status_approved))
        dBinding.tvStep2.setTextColor(
            ContextCompat.getColor(this, if (proposal.timelineStep >= 2) R.color.status_approved else R.color.text_muted)
        )
        dBinding.tvStep3.setTextColor(
            ContextCompat.getColor(this, if (proposal.timelineStep >= 3) R.color.status_approved else R.color.text_muted)
        )
        dBinding.tvStep4.setTextColor(
            ContextCompat.getColor(this, if (proposal.timelineStep >= 4) R.color.status_approved else R.color.text_muted)
        )

        dBinding.btnCloseDetail.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showShowcaseDialog() {
        val dialog = Dialog(this)
        val dBinding = DialogShowcaseBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dBinding.containerShowcaseItems.removeAllViews()
        for (item in SampleDataRepository.showcaseList) {
            val sBinding = ItemShowcaseBinding.inflate(layoutInflater, dBinding.containerShowcaseItems, false)
            sBinding.tvShowcaseCategory.text = item.category
            sBinding.tvShowcaseYear.text = "Tahun ${item.year}"
            sBinding.tvShowcaseTitle.text = item.title
            sBinding.tvShowcaseAbstract.text = item.abstractText
            sBinding.tvShowcaseTeam.text = "Tim: ${item.team} (${item.externalPartner})"
            sBinding.tvShowcaseAdvisor.text = "Pembimbing: ${item.advisor}"
            dBinding.containerShowcaseItems.addView(sBinding.root)
        }

        dBinding.ivCloseShowcase.setOnClickListener { dialog.dismiss() }
        dBinding.btnCloseShowcaseBtn.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    private fun showPanduanDialog() {
        val dialog = Dialog(this)
        val dBinding = DialogPanduanBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dBinding.btnClosePanduan.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showResetPasswordDialog() {
        val dialog = Dialog(this)
        val dBinding = DialogResetPasswordBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dBinding.btnCancelReset.setOnClickListener { dialog.dismiss() }
        dBinding.btnSubmitReset.setOnClickListener {
            val input = dBinding.etResetEmail.text.toString().trim()
            if (input.isEmpty()) {
                dBinding.etResetEmail.error = "Masukkan Email atau NIM Anda"
            } else {
                dialog.dismiss()
                AlertDialog.Builder(this)
                    .setTitle("Instruksi Dikirim")
                    .setMessage("Petunjuk reset password untuk '$input' telah dikirim ke email terdaftar di sistem Polibatam.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }

        dialog.show()
    }

    private fun showCheckAkunDialog() {
        val dialog = Dialog(this)
        val dBinding = DialogCheckAkunBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dBinding.btnRunCheckAccount.setOnClickListener {
            val input = dBinding.etCheckAccountInput.text.toString().trim()
            if (input.isEmpty()) {
                dBinding.etCheckAccountInput.error = "Masukkan NIM atau NIK"
                return@setOnClickListener
            }

            dBinding.resultCheckContainer.visibility = View.VISIBLE
            val student = SampleDataRepository.findStudentByNim(input)
            if (student != null) {
                dBinding.tvCheckAccountResult.text = "✓ NIM Terdaftar!\nNama: ${student.name}\nProgram Studi: ${student.studyProgram}\nStatus di Jurusan: AKUN AKTIF (Dapat digunakan untuk Sign In dan Mengajukan Proyek)."
            } else {
                dBinding.tvCheckAccountResult.text = "ℹ ID '$input' belum aktif di basis data jurusan.\nSilakan lakukan 'Register Eksternal > Mahasiswa Polibatam' atau hubungi Koordinator PBL Jurusan Teknik Informatika."
            }
        }

        dBinding.btnCloseCheckAccount.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}