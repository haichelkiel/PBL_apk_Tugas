package com.example.aplikasiaplikasiusulanmahasiswav

import android.app.Dialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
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
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogPrivacyNoticeBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogProposalDetailBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogResetPasswordBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.DialogShowcaseDetailBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.ItemHomeShowcasePreviewBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.ItemProposalBinding
import com.example.aplikasiaplikasiusulanmahasiswav.databinding.ItemShowcasePamerinBinding
import com.example.aplikasiaplikasiusulanmahasiswav.model.PblShowcase
import com.example.aplikasiaplikasiusulanmahasiswav.model.Proposal
import com.example.aplikasiaplikasiusulanmahasiswav.model.User
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentProposalFilter: Proposal.Status? = null
    private var currentProposalQuery: String = ""

    private var currentProposerFilter: String? = null // null = Semua, "Internal", "Eksternal"
    private var currentDeptFilter: String = "Semua Jurusan"
    private var currentShowcaseQuery: String = ""

    private var isPasswordVisible = false
    private var isNavigating = false

    private val heroWords = listOf("Project", "Problem", "Product")
    private var heroWordIndex = 0
    private val heroHandler = Handler(Looper.getMainLooper())
    private val heroWordRunnable = object : Runnable {
        override fun run() {
            heroWordIndex = (heroWordIndex + 1) % heroWords.size
            binding.viewHome.tvAnimatedWord.text = heroWords[heroWordIndex]
            heroHandler.postDelayed(this, 2200)
        }
    }

    companion object {
        private const val VIEW_TENTANG_ID = -101
    }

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

        SampleDataRepository.init(applicationContext)

        setupNavigation()
        setupHomeView()
        setupTentangView()
        setupShowcaseView()
        setupLoginView()
        setupRegisterView()
        setupUsulanView()

        val initialViewId = if (SampleDataRepository.isLoggedIn) {
            R.id.menu_usulan
        } else {
            R.id.menu_home
        }
        showView(initialViewId)
        heroHandler.postDelayed(heroWordRunnable, 2200)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.viewHome.root.visibility != View.VISIBLE) {
                    showView(R.id.menu_home)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        heroHandler.removeCallbacks(heroWordRunnable)
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (isNavigating) return@setOnItemSelectedListener true
            showView(item.itemId, updateBottomNav = false)
            true
        }
    }

    private fun showView(viewId: Int, updateBottomNav: Boolean = true) {
        if (viewId == R.id.menu_usulan && !SampleDataRepository.isLoggedIn) {
            Toast.makeText(
                this,
                "Silakan login terlebih dahulu untuk mengakses Usulan",
                Toast.LENGTH_SHORT
            ).show()
            showView(R.id.menu_login, updateBottomNav = true)
            return
        }

        binding.viewHome.root.visibility = if (viewId == R.id.menu_home) View.VISIBLE else View.GONE
        binding.viewTentang.root.visibility = if (viewId == VIEW_TENTANG_ID) View.VISIBLE else View.GONE
        binding.viewShowcase.root.visibility = if (viewId == R.id.menu_showcase) View.VISIBLE else View.GONE
        binding.viewLogin.root.visibility = if (viewId == R.id.menu_login) View.VISIBLE else View.GONE
        binding.viewRegister.root.visibility = if (viewId == R.id.menu_register) View.VISIBLE else View.GONE
        binding.viewUsulan.root.visibility = if (viewId == R.id.menu_usulan) View.VISIBLE else View.GONE

        if (updateBottomNav && viewId != VIEW_TENTANG_ID && binding.bottomNavigation.selectedItemId != viewId) {
            isNavigating = true
            binding.bottomNavigation.selectedItemId = viewId
            isNavigating = false
        }

        when (viewId) {
            R.id.menu_home -> refreshHomeView()
            R.id.menu_showcase -> refreshShowcaseView()
            R.id.menu_usulan -> refreshUsulanDashboard()
        }
    }

    // ==========================================
    // 1. HOME VIEW (pbl.polibatam.ac.id layout)
    // ==========================================
    private fun setupHomeView() {
        val home = binding.viewHome

        home.btnNavHome.setOnClickListener { showView(R.id.menu_home) }
        home.btnNavTentang.setOnClickListener { showView(VIEW_TENTANG_ID) }
        home.btnNavRegister.setOnClickListener { showView(R.id.menu_register) }
        home.btnNavLogin.setOnClickListener {
            if (SampleDataRepository.isLoggedIn) {
                showView(R.id.menu_usulan)
            } else {
                showView(R.id.menu_login)
            }
        }

        home.btnHeroShowcase.setOnClickListener { showView(R.id.menu_showcase) }
        home.btnHeroUsulan.setOnClickListener { showView(R.id.menu_usulan) }

        home.btnAcademicLearnMore.setOnClickListener { showView(VIEW_TENTANG_ID) }
        home.btnBusinessLearnMore.setOnClickListener {
            showView(R.id.menu_register)
            binding.viewRegister.spRegRole.setSelection(1) // Pre-select Mitra Industri
        }
        home.btnOpenFullPamerin.setOnClickListener { showView(R.id.menu_showcase) }
        home.btnCtaLetsTalk.setOnClickListener {
            showView(R.id.menu_register)
            binding.viewRegister.spRegRole.setSelection(1)
        }

        // Footer links
        home.tvFooterAbout.setOnClickListener { showView(VIEW_TENTANG_ID) }
        home.tvFooterShowcase.setOnClickListener { showView(R.id.menu_showcase) }
        home.tvFooterRegister.setOnClickListener { showView(R.id.menu_register) }
        home.tvFooterPanduan.setOnClickListener { showPanduanDialog() }
        home.tvFooterPrivacy.setOnClickListener { showPrivacyNoticeDialog() }
        home.tvFooterCheckAkun.setOnClickListener { showCheckAkunDialog() }

        refreshHomeView()
    }

    private fun refreshHomeView() {
        val home = binding.viewHome
        val nf = NumberFormat.getNumberInstance(Locale.US)

        home.tvStatAccepted.text = nf.format(SampleDataRepository.getTotalAcceptedProjectsCount())
        home.tvStatStudents.text = nf.format(SampleDataRepository.getTotalStudentParticipantsCount())
        home.tvStatExternal.text = nf.format(SampleDataRepository.getTotalExternalProjectsCount())

        home.tvNavLoginLabel.text = if (SampleDataRepository.isLoggedIn) {
            SampleDataRepository.currentUser.name.substringBefore(" ")
        } else {
            "Login"
        }

        // Populate horizontal Showcase preview cards
        home.containerHomeShowcasePreview.removeAllViews()
        for (item in SampleDataRepository.showcaseList) {
            val previewBinding = ItemHomeShowcasePreviewBinding.inflate(
                layoutInflater,
                home.containerHomeShowcasePreview,
                false
            )
            previewBinding.tvPreviewCategory.text = item.subType
            previewBinding.tvPreviewTitle.text = item.title
            previewBinding.tvPreviewPartner.text = item.externalPartner
            previewBinding.root.setOnClickListener {
                showShowcaseDetailDialog(item)
            }
            home.containerHomeShowcasePreview.addView(previewBinding.root)
        }
    }

    // ==========================================
    // 2. TENTANG VIEW (tentang.html equivalent)
    // ==========================================
    private fun setupTentangView() {
        val tentang = binding.viewTentang

        tentang.btnTentangBack.setOnClickListener { showView(R.id.menu_home) }
        tentang.btnTentangLogin.setOnClickListener {
            if (SampleDataRepository.isLoggedIn) {
                showView(R.id.menu_usulan)
            } else {
                showView(R.id.menu_login)
            }
        }
        tentang.btnTentangJoin.setOnClickListener { showView(R.id.menu_register) }
        tentang.btnTentangPanduan.setOnClickListener { showPanduanDialog() }
        tentang.btnTentangStartRegister.setOnClickListener { showView(R.id.menu_register) }
    }

    // ==========================================
    // 3. PAMER.IN SHOWCASE VIEW (pamerinNew/)
    // ==========================================
    private fun setupShowcaseView() {
        val sc = binding.viewShowcase

        sc.btnShowcaseBackHome.setOnClickListener { showView(R.id.menu_home) }

        sc.etShowcaseSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentShowcaseQuery = s?.toString()?.trim() ?: ""
                renderShowcaseList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        sc.chipProposerAll.setOnClickListener {
            currentProposerFilter = null
            updateProposerChipsUI(sc.chipProposerAll)
            renderShowcaseList()
        }
        sc.chipProposerInternal.setOnClickListener {
            currentProposerFilter = "Internal"
            updateProposerChipsUI(sc.chipProposerInternal)
            renderShowcaseList()
        }
        sc.chipProposerExternal.setOnClickListener {
            currentProposerFilter = "Eksternal"
            updateProposerChipsUI(sc.chipProposerExternal)
            renderShowcaseList()
        }

        // Build department filter chips dynamically
        buildDepartmentChips()
        refreshShowcaseView()
    }

    private fun buildDepartmentChips() {
        val sc = binding.viewShowcase
        sc.containerDeptChips.removeAllViews()
        val marginEndPx = (8 * resources.displayMetrics.density).toInt()
        val padHPx = (14 * resources.displayMetrics.density).toInt()
        val padVPx = (6 * resources.displayMetrics.density).toInt()

        for (dept in SampleDataRepository.departmentClusters) {
            val chip = TextView(this).apply {
                text = dept
                textSize = 12f
                setPadding(padHPx, padVPx, padHPx, padVPx)
                val lp = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                lp.marginEnd = marginEndPx
                layoutParams = lp
                tag = dept
                setOnClickListener {
                    currentDeptFilter = dept
                    updateDepartmentChipsUI()
                    renderShowcaseList()
                }
            }
            sc.containerDeptChips.addView(chip)
        }
        updateDepartmentChipsUI()
    }

    private fun updateProposerChipsUI(selected: View) {
        val sc = binding.viewShowcase
        val chips = listOf(sc.chipProposerAll, sc.chipProposerInternal, sc.chipProposerExternal)
        for (chip in chips) {
            if (chip == selected) {
                chip.setBackgroundResource(R.drawable.btn_royal_blue_pill)
                chip.setTextColor(ContextCompat.getColor(this, R.color.white))
            } else {
                chip.setBackgroundResource(R.drawable.bg_notice_box)
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_main))
            }
        }
    }

    private fun updateDepartmentChipsUI() {
        val sc = binding.viewShowcase
        for (i in 0 until sc.containerDeptChips.childCount) {
            val chip = sc.containerDeptChips.getChildAt(i) as? TextView ?: continue
            val isSelected = chip.tag == currentDeptFilter
            if (isSelected) {
                chip.setBackgroundResource(R.drawable.btn_primary)
                chip.setTextColor(ContextCompat.getColor(this, R.color.white))
            } else {
                chip.setBackgroundResource(R.drawable.bg_notice_box)
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_main))
            }
        }
    }

    private fun refreshShowcaseView() {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        binding.viewShowcase.tvShowcaseTotalCounter.text =
            nf.format(SampleDataRepository.getTotalShowcasedCount())
        renderShowcaseList()
    }

    private fun renderShowcaseList() {
        val sc = binding.viewShowcase
        sc.containerShowcaseList.removeAllViews()

        val filtered = SampleDataRepository.showcaseList.filter { item ->
            val matchProposer = currentProposerFilter == null || item.proposerType == currentProposerFilter
            val matchDept = currentDeptFilter == "Semua Jurusan" || item.department == currentDeptFilter
            val q = currentShowcaseQuery.lowercase(Locale.getDefault())
            val matchQuery = q.isEmpty() ||
                item.title.lowercase(Locale.getDefault()).contains(q) ||
                item.abstractText.lowercase(Locale.getDefault()).contains(q) ||
                item.category.lowercase(Locale.getDefault()).contains(q) ||
                item.subType.lowercase(Locale.getDefault()).contains(q) ||
                item.externalPartner.lowercase(Locale.getDefault()).contains(q) ||
                item.teamCode.lowercase(Locale.getDefault()).contains(q)
            matchProposer && matchDept && matchQuery
        }

        sc.tvShowcaseResultCount.text = "${filtered.size} proyek ditemukan"

        if (filtered.isEmpty()) {
            sc.emptyStateShowcase.visibility = View.VISIBLE
        } else {
            sc.emptyStateShowcase.visibility = View.GONE
            for (item in filtered) {
                val card = ItemShowcasePamerinBinding.inflate(layoutInflater, sc.containerShowcaseList, false)
                card.tvPamerinSubType.text = item.subType
                card.tvPamerinTeamCode.text = item.teamCode
                card.tvPamerinCategory.text = "${item.department} • ${item.category}"
                card.tvPamerinTitle.text = item.title
                card.tvPamerinProposer.text = item.proposerType
                card.tvPamerinSemester.text = item.semester
                card.tvPamerinPartner.text = "Pengaju: ${item.externalPartner}"
                card.tvPamerinAbstract.text = item.abstractText

                card.btnPamerinDetail.setOnClickListener { showShowcaseDetailDialog(item) }
                card.root.setOnClickListener { showShowcaseDetailDialog(item) }
                sc.containerShowcaseList.addView(card.root)
            }
        }
    }

    private fun showShowcaseDetailDialog(item: PblShowcase) {
        val dialog = Dialog(this)
        val dBinding = DialogShowcaseDetailBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dBinding.tvDetailBreadcrumb.text = "Home > ${item.category} > Detail Proyek"
        dBinding.tvShowcaseDetailTitle.text = item.title
        dBinding.tvShowcaseDetailMeta.text = "${item.teamCode} • ${item.semester} • ${item.proposerType}"
        dBinding.tvShowcaseDetailMembers.text = item.teamMembers.joinToString("\n")
        dBinding.tvShowcaseDetailAdvisor.text = "Pembimbing / Manpro: ${item.advisor}"
        dBinding.tvShowcaseDetailPartner.text = "Pengaju / Mitra: ${item.externalPartner}"
        dBinding.tvShowcaseDetailAbstract.text = item.abstractText
        dBinding.tvShowcaseDetailOutcomes.text =
            item.outcomes.joinToString("\n") { "• $it" } + "\n• ${item.demoVideoTitle}"

        dBinding.btnCloseShowcaseDetail.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // ==========================================
    // 4. LOGIN VIEW (apps/index.php?page=login)
    // ==========================================
    private fun setupLoginView() {
        val login = binding.viewLogin

        login.btnLoginBackHome.setOnClickListener {
            showView(R.id.menu_home)
        }

        val userTypes = arrayOf(
            "Pilih Jenis User",
            "Internal (Mahasiswa / Dosen)",
            "Eksternal (Mitra Industri)",
            "Praktisi",
            "PMM"
        )
        val adapter = ArrayAdapter(this, R.layout.item_spinner_login, userTypes)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        login.spUserType.adapter = adapter
        login.spUserType.setSelection(0)

        login.etLoginId.setText("")
        login.etLoginPassword.setText("")

        // Toggle password visibility (fixed missing listener)
        login.ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                login.etLoginPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                login.ivTogglePassword.setImageResource(R.drawable.ic_visibility)
            } else {
                login.etLoginPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                login.ivTogglePassword.setImageResource(R.drawable.ic_visibility_off)
            }
            login.etLoginPassword.setSelection(login.etLoginPassword.text?.length ?: 0)
        }

        // Demo quick-fill buttons for effortless testing
        login.btnDemoMahasiswa.setOnClickListener {
            login.spUserType.setSelection(1)
            login.etLoginId.setText("2316001001")
            login.etLoginPassword.setText("Pbl12345")
        }
        login.btnDemoDosen.setOnClickListener {
            login.spUserType.setSelection(1)
            login.etLoginId.setText("hendra.kusuma@politanisamarinda.ac.id")
            login.etLoginPassword.setText("Dosen123")
        }
        login.btnDemoMitra.setOnClickListener {
            login.spUserType.setSelection(2)
            login.etLoginId.setText("wahyu.prasetyo@pupukkaltim.com")
            login.etLoginPassword.setText("Mitra123")
        }

        login.btnSignIn.setOnClickListener {
            val selectedPos = login.spUserType.selectedItemPosition
            val enteredId = login.etLoginId.text.toString().trim()
            val enteredPass = login.etLoginPassword.text.toString()

            when (val result = SampleDataRepository.authenticate(selectedPos, enteredId, enteredPass)) {
                is SampleDataRepository.AuthResult.Success -> {
                    Toast.makeText(
                        this,
                        "Login Berhasil sebagai ${result.user.name} (${result.user.role.label})",
                        Toast.LENGTH_SHORT
                    ).show()
                    showView(R.id.menu_usulan)
                }
                is SampleDataRepository.AuthResult.PendingActivation -> {
                    AlertDialog.Builder(this)
                        .setTitle("Akun Menunggu Aktivasi")
                        .setMessage(result.message)
                        .setPositiveButton("Mengerti", null)
                        .show()
                }
                is SampleDataRepository.AuthResult.Error -> {
                    if (selectedPos <= 0) {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    } else if (enteredId.isEmpty()) {
                        login.etLoginId.error = result.message
                    } else if (enteredPass.isEmpty()) {
                        login.etLoginPassword.error = result.message
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Gagal Masuk")
                            .setMessage(result.message)
                            .setPositiveButton("OK", null)
                            .show()
                    }
                }
            }
        }

        login.tvResetPassword.setOnClickListener { showResetPasswordDialog() }
        login.tvCheckAkun.setOnClickListener { showCheckAkunDialog() }
        login.tvPanduan.setOnClickListener { showPanduanDialog() }
        login.tvPrivacyNotice.setOnClickListener { showPrivacyNoticeDialog() }
    }

    // ==========================================
    // 5. REGISTER VIEW (apps/index.php?page=register)
    // ==========================================
    private fun setupRegisterView() {
        val reg = binding.viewRegister

        reg.btnHeaderLogin.setOnClickListener { showView(R.id.menu_login) }
        reg.ivHeaderExit.setOnClickListener { showView(R.id.menu_home) }

        val roleOptions = arrayOf(
            getString(R.string.opt_pilih_tipe),
            getString(R.string.opt_mitra_industri),
            getString(R.string.opt_mahasiswa_campus)
        )
        val roleAdapter = ArrayAdapter(this, R.layout.item_spinner_login, roleOptions)
        roleAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        reg.spRegRole.adapter = roleAdapter

        reg.spRegRole.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> {
                        reg.containerMitra.visibility = View.GONE
                        reg.containerMahasiswa.visibility = View.GONE
                    }
                    1 -> {
                        reg.containerMitra.visibility = View.VISIBLE
                        reg.containerMahasiswa.visibility = View.GONE
                    }
                    2 -> {
                        reg.containerMitra.visibility = View.GONE
                        reg.containerMahasiswa.visibility = View.VISIBLE
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Mahasiswa Form: NIM Auto-lookup + fallback prodi inference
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
                } else if (nim.length >= 8) {
                    val (inferredProdi, _) = SampleDataRepository.inferStudyProgramFromNim(nim)
                    reg.etMhsProdi.setText(inferredProdi)
                    if (reg.etMhsNama.text.isNullOrBlank()) {
                        reg.etMhsNama.hint = "Ketik Nama Lengkap Anda"
                    }
                } else {
                    reg.etMhsNama.setText("")
                    reg.etMhsProdi.setText("")
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        reg.btnSubmitMahasiswa.setOnClickListener {
            val nim = reg.etMhsNim.text.toString().trim()
            val nama = reg.etMhsNama.text.toString().trim()
            val prodi = reg.etMhsProdi.text.toString().trim()
            val email = reg.etMhsEmail.text.toString().trim()
            val pass1 = reg.etMhsPassword.text.toString()
            val pass2 = reg.etMhsPasswordRepeat.text.toString()

            if (nim.length < 8) {
                reg.etMhsNim.error = "Masukkan NIM Politani Samarinda yang valid (min. 8 karakter)"
                return@setOnClickListener
            }
            if (nama.isEmpty()) {
                reg.etMhsNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (!SampleDataRepository.isValidEmail(email)) {
                reg.etMhsEmail.error = "Masukkan alamat email yang valid"
                return@setOnClickListener
            }
            if (!SampleDataRepository.isValidPassword(pass1)) {
                reg.etMhsPassword.error = "Minimal 8 karakter dengan huruf besar, huruf kecil, dan angka"
                return@setOnClickListener
            }
            if (pass1 != pass2) {
                reg.etMhsPasswordRepeat.error = "Konfirmasi password tidak sesuai"
                return@setOnClickListener
            }

            SampleDataRepository.registerStudent(nim, nama, prodi, email, pass1)
            refreshHomeView()

            AlertDialog.Builder(this)
                .setTitle("Registrasi Berhasil!")
                .setMessage(
                    "Akun Pengusul Mahasiswa atas nama $nama ($nim) di Politeknik Pertanian Negeri Samarinda berhasil terdaftar.\n\n" +
                        "Catatan sistem:\nMahasiswa selanjutnya dapat berkoordinasi dengan Ketua Jurusan / Sekjur / Koordinator Prodi untuk verifikasi akun pengusul."
                )
                .setPositiveButton("Buka Aplikasi Usulan") { _, _ ->
                    showView(R.id.menu_usulan)
                }
                .setCancelable(false)
                .show()
        }

        reg.btnSubmitMitra.setOnClickListener {
            val nik = reg.etMitraNik.text.toString().trim()
            val nama = reg.etMitraNama.text.toString().trim()
            val instansi = reg.etMitraInstansi.text.toString().trim()
            val jabatan = reg.etMitraJabatan.text.toString().trim()
            val email = reg.etMitraEmail.text.toString().trim()
            val pass1 = reg.etMitraPassword.text.toString()
            val pass2 = reg.etMitraPasswordRepeat.text.toString()

            if (nik.length != 16 || !nik.all { it.isDigit() }) {
                reg.etMitraNik.error = "Masukkan tepat 16 digit angka KTP/NIK yang valid"
                return@setOnClickListener
            }
            if (nama.isEmpty()) {
                reg.etMitraNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (instansi.isEmpty()) {
                reg.etMitraInstansi.error = "Instansi / Perusahaan wajib diisi"
                return@setOnClickListener
            }
            if (jabatan.isEmpty()) {
                reg.etMitraJabatan.error = "Jabatan wajib diisi"
                return@setOnClickListener
            }
            if (!SampleDataRepository.isValidEmail(email)) {
                reg.etMitraEmail.error = "Masukkan alamat email aktif yang valid"
                return@setOnClickListener
            }
            if (!SampleDataRepository.isValidPassword(pass1)) {
                reg.etMitraPassword.error = "Minimal 8 karakter dengan huruf besar, huruf kecil, dan angka"
                return@setOnClickListener
            }
            if (pass1 != pass2) {
                reg.etMitraPasswordRepeat.error = "Ulangi kata sandi tidak cocok"
                return@setOnClickListener
            }

            SampleDataRepository.registerMitra(nik, nama, instansi, jabatan, email, pass1)

            AlertDialog.Builder(this)
                .setTitle("Registrasi Mitra Diterima")
                .setMessage(
                    "Data registrasi Mitra Industri atas nama $nama ($instansi) telah disimpan.\n\n" +
                        "Data menunggu persetujuan dari pihak Politeknik Pertanian Negeri Samarinda (1 - 3 hari kerja). Anda juga dapat memantau status lewat menu 'Check Akun Login'."
                )
                .setPositiveButton("Ke Halaman Login") { _, _ ->
                    showView(R.id.menu_login)
                }
                .show()
        }
    }

    // ==========================================
    // 6. USULAN MAHASISWA & REVIEWER VIEW
    // ==========================================
    private fun setupUsulanView() {
        val usulan = binding.viewUsulan

        usulan.ivLogoutUsulan.setOnClickListener {
            SampleDataRepository.logout()
            binding.viewLogin.etLoginPassword.setText("")
            refreshHomeView()
            Toast.makeText(this, "Keluar dari sesi SIAP-PBL", Toast.LENGTH_SHORT).show()
            showView(R.id.menu_login)
        }

        usulan.btnOpenCreateProposal.setOnClickListener {
            showCreateOrEditProposalDialog(null)
        }

        usulan.etSearchUsulan.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentProposalQuery = s?.toString()?.trim() ?: ""
                renderProposalsList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        usulan.chipFilterAll.setOnClickListener {
            currentProposalFilter = null
            updateFilterChipsUI(usulan.chipFilterAll)
            renderProposalsList()
        }
        usulan.chipFilterPending.setOnClickListener {
            currentProposalFilter = Proposal.Status.MENUNGGU_REVIEW
            updateFilterChipsUI(usulan.chipFilterPending)
            renderProposalsList()
        }
        usulan.chipFilterApproved.setOnClickListener {
            currentProposalFilter = Proposal.Status.DISETUJUI
            updateFilterChipsUI(usulan.chipFilterApproved)
            renderProposalsList()
        }
        usulan.chipFilterRevision.setOnClickListener {
            currentProposalFilter = Proposal.Status.PERLU_REVISI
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
        val idPrefix = when (user.role) {
            User.Role.MAHASISWA -> "NIM"
            User.Role.DOSEN -> "NIP"
            else -> "ID"
        }
        usulan.tvStudentNimProdi.text = "$idPrefix: ${user.nimOrKtp} • ${user.prodiOrCompany}"

        // Dynamic account status & reviewer mode banner
        usulan.tvAccountStatus.text = if (user.isActive) {
            "Aktif (${user.role.label})"
        } else {
            "Menunggu Aktivasi"
        }
        usulan.tvAccountStatus.setTextColor(
            ContextCompat.getColor(
                this,
                if (user.isActive) R.color.status_approved else R.color.status_pending
            )
        )
        usulan.bannerReviewerMode.visibility =
            if (user.role == User.Role.DOSEN) View.VISIBLE else View.GONE

        val allProposals = SampleDataRepository.getProposals()
        val approvedCount = allProposals.count { it.status == Proposal.Status.DISETUJUI }
        val pendingCount = allProposals.count { it.status == Proposal.Status.MENUNGGU_REVIEW }
        val revisionCount = allProposals.count {
            it.status == Proposal.Status.PERLU_REVISI || it.status == Proposal.Status.DITOLAK
        }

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
        val q = currentProposalQuery.lowercase(Locale.getDefault())
        val filtered = allProposals.filter { proposal ->
            val matchStatus = currentProposalFilter == null || proposal.status == currentProposalFilter
            val matchQuery = q.isEmpty() ||
                proposal.title.lowercase(Locale.getDefault()).contains(q) ||
                proposal.category.lowercase(Locale.getDefault()).contains(q) ||
                proposal.studentName.lowercase(Locale.getDefault()).contains(q) ||
                proposal.externalPartner.lowercase(Locale.getDefault()).contains(q)
            matchStatus && matchQuery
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

                itemBinding.btnViewDetail.setOnClickListener { showProposalDetailDialog(proposal) }
                itemBinding.root.setOnClickListener { showProposalDetailDialog(proposal) }

                usulan.containerProposalsList.addView(itemBinding.root)
            }
        }
    }

    // ==========================================
    // 7. DIALOGS & ACTION HANDLERS
    // ==========================================
    private fun showCreateOrEditProposalDialog(existing: Proposal?) {
        val dialog = Dialog(this, android.R.style.Theme_DeviceDefault_Light_NoActionBar_Fullscreen)
        val dBinding = DialogCreateProposalBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)

        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, SampleDataRepository.categoriesList)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dBinding.spNewProposalCategory.adapter = catAdapter

        val advAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, SampleDataRepository.advisorsList)
        advAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dBinding.spNewProposalAdvisor.adapter = advAdapter

        val durAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, SampleDataRepository.durationsList)
        durAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dBinding.spNewProposalDuration.adapter = durAdapter

        if (existing != null) {
            dBinding.tvFormProposalTitle.text = "Revisi Usulan Proyek PBL"
            dBinding.btnSubmitProposal.text = "Kirim Ulang Revisi"
            dBinding.etNewProposalTitle.setText(existing.title)
            dBinding.etNewProposalPartner.setText(existing.externalPartner)
            dBinding.etNewProposalMembers.setText(existing.teamMembers.joinToString(", "))
            dBinding.etNewProposalBackground.setText(existing.problemBackground)
            dBinding.etNewProposalSolution.setText(existing.solutionDescription)

            val catIdx = SampleDataRepository.categoriesList.indexOf(existing.category)
            if (catIdx >= 0) dBinding.spNewProposalCategory.setSelection(catIdx)
            val advIdx = SampleDataRepository.advisorsList.indexOf(existing.advisorName)
            if (advIdx >= 0) dBinding.spNewProposalAdvisor.setSelection(advIdx)
            val durIdx = SampleDataRepository.durationsList.indexOf(existing.duration)
            if (durIdx >= 0) dBinding.spNewProposalDuration.setSelection(durIdx)

            if (existing.scheme == "Mandiri") {
                dBinding.rbMandiri.isChecked = true
            } else {
                dBinding.rbKelompok.isChecked = true
            }
        }

        dBinding.ivCloseDialog.setOnClickListener { dialog.dismiss() }
        dBinding.btnCancelProposal.setOnClickListener { dialog.dismiss() }

        dBinding.btnSubmitProposal.setOnClickListener {
            val title = dBinding.etNewProposalTitle.text.toString().trim()
            val category = dBinding.spNewProposalCategory.selectedItem.toString()
            val scheme = if (dBinding.rbKelompok.isChecked) "Kelompok" else "Mandiri"
            val partner = dBinding.etNewProposalPartner.text.toString().trim()
            val members = dBinding.etNewProposalMembers.text.toString()
                .split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val advisor = dBinding.spNewProposalAdvisor.selectedItem.toString()
            val duration = dBinding.spNewProposalDuration.selectedItem.toString()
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
            if (dBinding.cbOutcomeApp.isChecked) outcomes.add("Aplikasi / Sistem / Hardware Siap Uji")
            if (dBinding.cbOutcomeReport.isChecked) outcomes.add("Laporan Akhir & Poster Pamer.in")
            if (dBinding.cbOutcomeHki.isChecked) outcomes.add("Hak Cipta (HKI) / Publikasi")
            if (outcomes.isEmpty()) outcomes.add("Laporan Akhir Proyek PBL")

            val finalMembers = members.ifEmpty {
                listOf("${SampleDataRepository.currentUser.name} (${SampleDataRepository.currentUser.nimOrKtp})")
            }

            if (existing == null) {
                SampleDataRepository.createProposal(
                    title = title,
                    category = category,
                    scheme = scheme,
                    teamMembers = finalMembers,
                    advisor = advisor,
                    background = background,
                    solution = solution,
                    outcomes = outcomes,
                    duration = duration,
                    externalPartner = partner.ifBlank { SampleDataRepository.CAMPUS_NAME }
                )
                Toast.makeText(this, "Usulan Proyek PBL Berhasil Dikirim!", Toast.LENGTH_LONG).show()
            } else {
                val updated = existing.copy(
                    title = title,
                    category = category,
                    scheme = scheme,
                    teamMembers = finalMembers,
                    advisorName = advisor,
                    duration = duration,
                    externalPartner = partner.ifBlank { SampleDataRepository.CAMPUS_NAME },
                    problemBackground = background,
                    solutionDescription = solution,
                    expectedOutcomes = outcomes,
                    status = Proposal.Status.MENUNGGU_REVIEW,
                    timelineStep = 2,
                    reviewNotes = "Revisi telah dikirim ulang oleh pengusul. Menunggu pemeriksaan kembali oleh Dosen/Manpro.",
                    kanbanProgress = "Verifikasi Ulang Revisi"
                )
                SampleDataRepository.updateProposal(updated)
                Toast.makeText(this, "Revisi Usulan Berhasil Dikirim Ulang!", Toast.LENGTH_LONG).show()
            }

            dialog.dismiss()
            refreshUsulanDashboard()
            refreshHomeView()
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
        val statusColor = when (proposal.status) {
            Proposal.Status.DISETUJUI -> R.color.status_approved
            Proposal.Status.MENUNGGU_REVIEW -> R.color.status_pending
            Proposal.Status.PERLU_REVISI -> R.color.status_rejected
            Proposal.Status.DITOLAK -> R.color.text_muted
        }
        dBinding.tvDetailStatus.setBackgroundColor(ContextCompat.getColor(this, statusColor))

        dBinding.tvDetailTitle.text = proposal.title
        dBinding.tvDetailCode.text = "Kode: ${proposal.id} • Tanggal: ${proposal.submittedAt}"
        dBinding.tvDetailStudent.text = "Ketua Pengusul: ${proposal.studentName} (${proposal.studentNim}) - ${proposal.studyProgram}"
        dBinding.tvDetailTeam.text = "Anggota (${proposal.scheme}): ${proposal.teamMembers.joinToString(", ")}"
        dBinding.tvDetailAdvisor.text = "Pembimbing / Manpro: ${proposal.advisorName}"
        dBinding.tvDetailPartner.text = "Mitra / Pengaju: ${proposal.externalPartner} • ${proposal.duration}"
        dBinding.tvDetailKanbanLogbook.text = "Board KANBAN: ${proposal.kanbanProgress} • Logbook: ${proposal.logbookCount} entri"
        dBinding.tvDetailBackground.text = proposal.problemBackground
        dBinding.tvDetailSolution.text = proposal.solutionDescription
        dBinding.tvDetailOutcomes.text = "Target Luaran: ${proposal.expectedOutcomes.joinToString(" • ")}"
        dBinding.tvDetailReviewNotes.text = proposal.reviewNotes.ifEmpty { "Belum ada catatan tambahan dari reviewer jurusan." }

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

        // Student actions (Revisi & Hapus) when proposal is pending or needs revision
        val canStudentModify = proposal.status == Proposal.Status.PERLU_REVISI ||
            proposal.status == Proposal.Status.MENUNGGU_REVIEW
        dBinding.containerStudentActions.visibility = if (canStudentModify) View.VISIBLE else View.GONE

        dBinding.btnEditProposal.setOnClickListener {
            dialog.dismiss()
            showCreateOrEditProposalDialog(proposal)
        }
        dBinding.btnDeleteProposal.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Usulan?")
                .setMessage("Yakin ingin menghapus usulan '${proposal.title}'?")
                .setPositiveButton("Hapus") { _, _ ->
                    SampleDataRepository.deleteProposal(proposal.id)
                    dialog.dismiss()
                    refreshUsulanDashboard()
                    refreshHomeView()
                    Toast.makeText(this, "Usulan dihapus", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Reviewer actions visible when signed in as Dosen / Manpro
        val isDosen = SampleDataRepository.currentUser.role == User.Role.DOSEN
        dBinding.containerReviewerActions.visibility = if (isDosen) View.VISIBLE else View.GONE
        dBinding.btnApproveProposal.setOnClickListener {
            val note = dBinding.etReviewerNoteInput.text.toString().trim()
                .ifEmpty { "Proposal disetujui oleh ${SampleDataRepository.currentUser.name}. Board KANBAN & Logbook aktif." }
            SampleDataRepository.reviewProposal(proposal.id, Proposal.Status.DISETUJUI, note)
            dialog.dismiss()
            refreshUsulanDashboard()
            refreshHomeView()
            Toast.makeText(this, "Usulan Disetujui!", Toast.LENGTH_SHORT).show()
        }
        dBinding.btnRequestRevisionProposal.setOnClickListener {
            val note = dBinding.etReviewerNoteInput.text.toString().trim()
            if (note.isEmpty()) {
                dBinding.etReviewerNoteInput.error = "Tuliskan alasan / poin revisi untuk mahasiswa"
                return@setOnClickListener
            }
            SampleDataRepository.reviewProposal(proposal.id, Proposal.Status.PERLU_REVISI, note)
            dialog.dismiss()
            refreshUsulanDashboard()
            Toast.makeText(this, "Status diubah ke Perlu Revisi", Toast.LENGTH_SHORT).show()
        }

        dBinding.btnCloseDetail.setOnClickListener { dialog.dismiss() }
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

    private fun showPrivacyNoticeDialog() {
        val dialog = Dialog(this)
        val dBinding = DialogPrivacyNoticeBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val textIndo = """
            Pemberitahuan Privasi SIAP-PBL (Sesuai UU No. 27 Tahun 2022 tentang Pelindungan Data Pribadi)

            1. Pengelola Data:
            Sistem Informasi Aktivitas Proyek (SIAP-PBL) dikelola oleh Politeknik Pertanian Negeri Samarinda.

            2. Data yang Dikumpulkan:
            • Data identitas pengusul (NIM/NIK, nama, program studi, instansi/perusahaan, jabatan, dan email).
            • Data aktivitas PBL (usulan proyek, logbook mingguan, papan Kanban, diskusi kelompok, dan berkas luaran).

            3. Tujuan & Publikasi:
            Data digunakan untuk administrasi akademik, pembimbingan proyek, serta publikasi karya terpilih (poster, abstrak, dan demo) pada Ruang Karya Digital Pamer.in Politani Samarinda.

            4. Hak Pengguna:
            Anda berhak mengakses, memperbaiki, dan mengajukan penghapusan data pribadi melalui Helpdesk SIAP-PBL (${SampleDataRepository.CAMPUS_SHORT}) di siap-pbl@politanisamarinda.ac.id.
        """.trimIndent()

        val textEng = """
            SIAP-PBL Privacy Notice (Pursuant to Law No. 27 of 2022 on Personal Data Protection)

            1. Data Controller:
            SIAP-PBL (Project-Based Learning Activity Information System) is operated by Politeknik Pertanian Negeri Samarinda.

            2. Data Collected:
            • Identity records (Student ID/National ID, full name, study program, company/institution, role, and email).
            • PBL workspace records (project proposals, weekly logbooks, Kanban tasks, group discussions, and final outputs).

            3. Purpose & Showcase Publication:
            Data is processed for academic supervision, industry collaboration, and publishing approved project outputs (posters, abstracts, and demos) on Pamer.in Digital Showcase.

            4. Your Rights:
            You may request access, correction, or removal of your personal data via SIAP-PBL Helpdesk at siap-pbl@politanisamarinda.ac.id.
        """.trimIndent()

        fun selectLanguage(isIndo: Boolean) {
            dBinding.tvPrivacyContent.text = if (isIndo) textIndo else textEng
            if (isIndo) {
                dBinding.btnPrivacyId.setBackgroundResource(R.drawable.btn_primary)
                dBinding.btnPrivacyId.setTextColor(ContextCompat.getColor(this, R.color.white))
                dBinding.btnPrivacyEn.setBackgroundResource(R.drawable.bg_notice_box)
                dBinding.btnPrivacyEn.setTextColor(ContextCompat.getColor(this, R.color.text_main))
            } else {
                dBinding.btnPrivacyEn.setBackgroundResource(R.drawable.btn_primary)
                dBinding.btnPrivacyEn.setTextColor(ContextCompat.getColor(this, R.color.white))
                dBinding.btnPrivacyId.setBackgroundResource(R.drawable.bg_notice_box)
                dBinding.btnPrivacyId.setTextColor(ContextCompat.getColor(this, R.color.text_main))
            }
        }

        selectLanguage(true)
        dBinding.btnPrivacyId.setOnClickListener { selectLanguage(true) }
        dBinding.btnPrivacyEn.setOnClickListener { selectLanguage(false) }
        dBinding.btnClosePrivacy.setOnClickListener { dialog.dismiss() }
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
                dBinding.etResetEmail.error = "Masukkan Email atau NIM terdaftar"
                return@setOnClickListener
            }
            if (input.contains("@") && !SampleDataRepository.isValidEmail(input)) {
                dBinding.etResetEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }
            val diagnostic = SampleDataRepository.checkAccountStatus("Reset Password", input)
            dialog.dismiss()
            val msg = if (diagnostic.found) {
                "Instruksi reset kata sandi untuk '${diagnostic.name}' ($input) telah dikirimkan ke email terdaftar pada sistem Politeknik Pertanian Negeri Samarinda."
            } else {
                "Data '$input' belum ditemukan pada basis data SIAP-PBL Politani Samarinda. Pastikan email/NIM benar atau lakukan Register Eksternal."
            }
            AlertDialog.Builder(this)
                .setTitle("Reset Password Eksternal")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show()
        }

        dialog.show()
    }

    private fun showCheckAkunDialog() {
        val dialog = Dialog(this)
        val dBinding = DialogCheckAkunBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val checkTypes = arrayOf(
            "Internal (Dokpol / Mahasiswa / Dosen)",
            "Eksternal (Mitra Industri)",
            "PMM"
        )
        val checkAdapter = ArrayAdapter(this, R.layout.item_spinner_login, checkTypes)
        checkAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        dBinding.spCheckAccountType.adapter = checkAdapter

        dBinding.btnRunCheckAccount.setOnClickListener {
            val input = dBinding.etCheckAccountInput.text.toString().trim()
            if (input.isEmpty()) {
                dBinding.etCheckAccountInput.error = "Masukkan NIM, NIK, atau Email"
                return@setOnClickListener
            }

            val roleType = dBinding.spCheckAccountType.selectedItem.toString()
            val result = SampleDataRepository.checkAccountStatus(roleType, input)
            dBinding.resultCheckContainer.visibility = View.VISIBLE
            dBinding.tvCheckAccountResult.text = result.detail
        }

        dBinding.btnCloseCheckAccount.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}
