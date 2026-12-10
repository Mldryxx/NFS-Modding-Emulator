package id.nfsmodding.emulator

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.EditText
import android.view.inputmethod.InputMethodManager
import android.view.PointerIcon
import android.view.MotionEvent
import android.content.Context
import java.io.File

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("nfs_modding", MODE_PRIVATE) }
    private var binAnalysisReport: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        buildHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float = 15f, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(0xFFEAF0F6.toInt())
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dp(4), dp(8), dp(4), dp(8))
        }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun base(title: String) {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF101820.toInt())
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        outer.addView(text("NFS MODDING EMULATOR", 12f, true))
        outer.addView(text(title, 25f, true))
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(outer)
    }

    private fun buildHome() {
        val desktop = android.widget.FrameLayout(this).apply {
            setBackgroundColor(0xFF17334A.toInt())
        }
        val wallpaper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
        }
        wallpaper.addView(text("NFS MODDING WORKSTATION", 25f, true).apply {
            gravity = android.view.Gravity.CENTER
        })
        wallpaper.addView(text("Windows-style desktop  •  Android ARM64", 13f).apply {
            gravity = android.view.Gravity.CENTER
        })
        desktop.addView(wallpaper, android.widget.FrameLayout.LayoutParams(-1, -1))

        val shortcuts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(12), 0, dp(60))
        }
        val entries = listOf(
            "This PC" to { showCDrive() },
            "File Manager" to { showStorage() },
            "Install / Run EXE" to { chooseExe() },
            "BIN Workspace" to { showBin() },
            "System Settings" to { showSettings() }
        )
        entries.forEach { (caption, click) ->
            val tile = TextView(this).apply {
                text = "▣\n$caption"
                gravity = android.view.Gravity.CENTER
                textSize = 12f
                setTextColor(0xFFF0F4FA.toInt())
                setPadding(dp(4), dp(6), dp(4), dp(6))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0x553D6888)
                    cornerRadius = dp(7).toFloat()
                }
                setOnClickListener { click() }
            }
            shortcuts.addView(tile, LinearLayout.LayoutParams(dp(100), dp(72)).apply {
                bottomMargin = dp(8)
            })
        }
        desktop.addView(shortcuts, android.widget.FrameLayout.LayoutParams(dp(112), -2,
            android.view.Gravity.TOP or android.view.Gravity.START))

        val taskbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(3), dp(8), dp(3))
            setBackgroundColor(0xEE111B27.toInt())
        }
        taskbar.addView(button("⊞ Start") { showStartMenu() },
            LinearLayout.LayoutParams(-2, dp(42)))
        taskbar.addView(text("NFS Modding Emulator", 12f, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        taskbar.addView(button("⌖ Mouse") { showMouseHelp() },
            LinearLayout.LayoutParams(-2, dp(42)))
        taskbar.addView(button("⌨ Keyboard") { showAndroidKeyboard() },
            LinearLayout.LayoutParams(-2, dp(42)))
        taskbar.addView(text("ARM64  •  Android", 10f))
        desktop.addView(taskbar, android.widget.FrameLayout.LayoutParams(-1, dp(50),
            android.view.Gravity.BOTTOM))
        desktop.isFocusable = true
        desktop.isFocusableInTouchMode = true
        desktop.setOnHoverListener { view, event ->
            if (event.action == MotionEvent.ACTION_HOVER_ENTER ||
                event.action == MotionEvent.ACTION_HOVER_MOVE) {
                view.pointerIcon = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_ARROW)
            }
            false
        }
        desktop.setOnGenericMotionListener { view, event ->
            if (event.isFromSource(android.view.InputDevice.SOURCE_MOUSE)) {
                view.pointerIcon = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_ARROW)
            }
            false
        }
        setContentView(desktop)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.isFromSource(android.view.InputDevice.SOURCE_MOUSE)) {
            window.decorView.pointerIcon = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_ARROW)
        }
        return super.dispatchGenericMotionEvent(event)
    }

    private fun showMouseHelp() {
        base("Mouse & Pointer")
        content.addView(text("Kursor panah seperti Windows akan digunakan saat mouse USB atau Bluetooth, touchpad, atau mouse eksternal tersambung ke Android.", 14f))
        content.addView(text("Klik kiri, klik kanan, roda gulir, dan gerakan mouse diterima melalui sistem pointer Android. Bentuk kursor akan mengikuti kontrol pointer yang digunakan.", 13f))
        content.addView(text("Pada layar sentuh, interaksi sentuh tetap tersedia. Mode touchpad virtual untuk menggerakkan kursor di layar akan ditambahkan pada tahap integrasi jendela Wine.", 12f))
        content.addView(button("Kembali ke Desktop") { buildHome() })
    }

    private fun showAndroidKeyboard() {
        val overlay = android.widget.FrameLayout(this)
        overlay.setBackgroundColor(0xF0223040.toInt())
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(0xFF24384B.toInt())
        }
        panel.addView(text("Android keyboard input", 15f, true))
        val editor = EditText(this).apply {
            hint = "Tap di sini untuk mengetik..."
            textSize = 16f
            singleLine = false
            minLines = 1
            maxLines = 4
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFB8C6D4.toInt())
            setPadding(dp(10), dp(10), dp(10), dp(10))
            showSoftInputOnFocus = true
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        panel.addView(editor, LinearLayout.LayoutParams(-1, -2))
        panel.addView(button("Selesai") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(editor.windowToken, 0)
            overlay.visibility = android.view.View.GONE
            Toast.makeText(this, "Input keyboard diterima oleh jendela emulator.", Toast.LENGTH_SHORT).show()
        })
        overlay.addView(panel, android.widget.FrameLayout.LayoutParams(-1, -2, android.view.Gravity.BOTTOM))
        val root = window.decorView.findViewById<android.view.ViewGroup>(android.R.id.content)
        root.addView(overlay, android.view.ViewGroup.LayoutParams(-1, -1))
        editor.requestFocus()
        editor.post {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(editor, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun showStartMenu() {
        base("Start Menu")
        content.addView(button("This PC / Drive C:") { showCDrive() })
        content.addView(button("File Manager") { showStorage() })
        content.addView(button("Install Windows application (.EXE)") { chooseExe() })
        content.addView(button("BIN Workspace") { showBin() })
        content.addView(button("System Settings") { showSettings() })
        content.addView(button("Back to Desktop") { buildHome() })
    }

    private fun chooseExe() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/x-msdownload", "application/octet-stream"))
        }
        startActivityForResult(intent, 1005)
    }

    private fun showCDrive() {
        base("This PC  >  C:")
        content.addView(text("Windows virtual drive", 17f, true))
        content.addView(text("Program Files\nProgram Files (x86)\nusers\\default\\Desktop\nusers\\default\\Downloads", 14f))
        val pending = prefs.getString("pending_exe_name", null)
        content.addView(text(if (pending == null) "Belum ada installer EXE dipilih." else "Installer terakhir: $pending", 12f))
        content.addView(button("Pilih installer .EXE") { chooseExe() })
        content.addView(text("Eksekusi EXE belum tersedia sampai Wine/Box64 terintegrasi.", 12f))
        content.addView(button("Back to Desktop") { buildHome() })
    }

    private fun showSettings() {
        base("System Settings")
        content.addView(text("Device: Android ARM64"))
        content.addView(text("Profile: NFS modding utilities"))
        content.addView(text("Runtime Windows akan dikelola internal aplikasi. Pengguna tidak perlu mengimpor ZIP runtime.", 13f))
        content.addView(button("Back to Desktop") { buildHome() })
    }

    private fun chooseFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        startActivityForResult(intent, 1001)
    }

    private fun chooseRuntimePackage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/zip", "application/x-zip-compressed"))
        }
        startActivityForResult(intent, 1002)
    }

    @Deprecated("Use Activity Result API in production iteration")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return

        val uri: Uri = data?.data ?: return
        when (requestCode) {
            1001 -> {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                prefs.edit().putString("work_tree", uri.toString()).apply()
                Toast.makeText(this, "Folder kerja disimpan", Toast.LENGTH_SHORT).show()
                buildHome()
            }

            1003 -> {
                val displayName = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: "nfs_archive.bin"
                Thread({
                    val result = runCatching {
                        contentResolver.openInputStream(uri)?.use { input ->
                            BinWorkspaceEngine.importStream(input, File(noBackupFilesDir, "bin-workspace"), displayName)
                        } ?: throw IllegalArgumentException("File tidak dapat dibuka.")
                    }
                    runOnUiThread {
                        result.onSuccess { imported ->
                            prefs.edit().putString("bin_workspace_file", imported.file.absolutePath)
                                .putString("bin_workspace_name", imported.file.name)
                                .putString("bin_workspace_summary", "${imported.sizeBytes} byte\nSHA-256: ${imported.sha256}\nHeader: ${imported.headerHex}")
                                .putString("bin_workspace_backup", imported.backup?.absolutePath).apply()
                            showBin()
                        }.onFailure { error ->
                            Toast.makeText(this, "Impor gagal: ${error.message}", Toast.LENGTH_LONG).show()
                            showBin()
                        }
                    }
                }, "bin-import").start()
            }
            1004 -> {
                val source = prefs.getString("bin_workspace_file", null)?.let(::File)
                if (source == null || !source.isFile) {
                    Toast.makeText(this, "Belum ada BIN di workspace.", Toast.LENGTH_SHORT).show()
                    return
                }
                Thread({
                    val result = runCatching {
                        contentResolver.openOutputStream(uri, "w")?.use { output -> BinWorkspaceEngine.export(source, output) }
                            ?: throw IllegalArgumentException("Tujuan ekspor tidak dapat dibuka.")
                    }
                    runOnUiThread {
                        result.onSuccess { Toast.makeText(this, "BIN berhasil diekspor.", Toast.LENGTH_LONG).show() }
                            .onFailure { error -> Toast.makeText(this, "Ekspor gagal: ${error.message}", Toast.LENGTH_LONG).show() }
                    }
                }, "bin-export").start()
            }
            1005 -> {
                val displayName = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                } ?: "installer.exe"
                prefs.edit().putString("pending_exe_uri", uri.toString()).putString("pending_exe_name", displayName).apply()
                Toast.makeText(this, "Installer dipilih: $displayName. Mesin Wine belum aktif, jadi file belum dijalankan.", Toast.LENGTH_LONG).show()
                showCDrive()
            }
            1002 -> {
                Toast.makeText(this, "Pemeriksaan dan pemasangan runtime dimulai", Toast.LENGTH_SHORT).show()
                Thread({
                    val result = runCatching {
                        RuntimePackageInstaller.install(
                            contentResolver, uri, File(noBackupFilesDir, "runtimes")
                        )
                    }
                    runOnUiThread {
                        result.onSuccess { installed ->
                            prefs.edit()
                                .putString("runtime_package_summary", installed.info.summary())
                                .putString("runtime_package_path", installed.directory.absolutePath)
                                .apply()
                            Toast.makeText(this, "Paket runtime berhasil dipasang", Toast.LENGTH_LONG).show()
                            showRuntimes()
                        }.onFailure { error ->
                            Toast.makeText(
                                this, "Paket ditolak: ${error.message ?: "format tidak valid"}",
                                Toast.LENGTH_LONG
                            ).show()
                            showRuntimes()
                        }
                    }
                }, "runtime-package-install").start()
            }
        }
    }


    private fun chooseBin() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, 1003)
    }

    private fun analyzeBin() {
        val source = prefs.getString("bin_workspace_file", null)?.let(::File)
        if (source == null || !source.isFile) {
            Toast.makeText(this, "Impor BIN terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "Analisis struktur dimulai…", Toast.LENGTH_SHORT).show()
        Thread({
            val result = runCatching { BinStructureParser.analyze(source).report() }
            runOnUiThread {
                result.onSuccess { report -> binAnalysisReport = report; showBin() }
                    .onFailure { error -> Toast.makeText(this, "Analisis gagal: ${error.message}", Toast.LENGTH_LONG).show() }
            }
        }, "bin-structure-scan").start()
    }

    private fun exportBin() {
        val name = prefs.getString("bin_workspace_name", "nfs_archive.bin") ?: "nfs_archive.bin"
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_TITLE, name)
        }
        startActivityForResult(intent, 1004)
    }

    private fun showBin() {
        base("Native BIN Workspace")
        content.addView(text("Impor dan ekspor arsip NFS secara streaming. File asli tidak disentuh; salinan kerja disimpan di ruang privat aplikasi."))
        content.addView(button("Pilih / impor file BIN") { chooseBin() })
        content.addView(button("Analisis struktur BIN") { analyzeBin() })
        val file = prefs.getString("bin_workspace_file", null)?.let(::File)
        if (file != null && file.isFile) {
            content.addView(text("FILE AKTIF", 12f, true))
            content.addView(text(file.name, 17f, true))
            content.addView(text(prefs.getString("bin_workspace_summary", "") ?: "", 12f))
            binAnalysisReport?.let { report ->
                content.addView(text("HASIL ANALISIS STRUKTUR", 12f, true))
                content.addView(text(report, 12f))
            }
            val backup = prefs.getString("bin_workspace_backup", null)
            content.addView(text(if (backup != null && File(backup).isFile) "Backup workspace tersedia: ${File(backup).name}" else "File asli tetap aman; belum ada salinan lama yang perlu dicadangkan.", 12f))
            content.addView(button("Ekspor salinan BIN") { exportBin() })
        } else {
            content.addView(text("Belum ada file BIN yang diimpor.", 13f))
        }
        content.addView(text("Batas tahap ini: pemeriksaan ukuran, header 16-byte, dan SHA-256. Struktur internal BIN belum diubah agar arsip yang formatnya belum dikenali tetap aman.", 12f))
        content.addView(button("Kembali") { buildHome() })
    }

    private fun showApps() {
        base("File Explorer")
        content.addView(text("Tidak ada Binary, Binarius, TexEd, CFG Installer, atau Savegame Editor bawaan. Instal aplikasi Windows milik pengguna melalui file .EXE.", 14f))
        content.addView(button("Jalankan / Install .EXE") { chooseExe() })
        content.addView(button("Buka Drive C:") { showCDrive() })
        content.addView(button("Kembali ke Desktop") { buildHome() })
    }

    private fun showCfg() {
        base("CFG Installer")
        content.addView(text("Target modul: membaca paket installer kendaraan, memvalidasi file, membuat backup, memasang perubahan database GLOBALB, dan menyediakan rollback."))
        content.addView(text("Status: spesifikasi modul dicatat; parser installer belum diimplementasikan."))
        content.addView(button("Kembali") { buildHome() })
    }

    private fun showRuntimes() {
        base("System Components")
        content.addView(text("Runtime emulator disiapkan dan dikelola di dalam aplikasi. Pengguna tidak perlu mengunduh atau mengimpor paket runtime ZIP secara terpisah.", 14f))
        content.addView(text("Komponen internal: Wine ARM64, Box64, Linux userspace yang kompatibel, serta dependensi Windows sesuai kebutuhan aplikasi.", 13f))
        content.addView(text("Catatan: integrasi runtime dan eksekusi .EXE masih dalam tahap pengembangan; pemilihan file installer belum berarti program sudah dapat dijalankan.", 12f))
        content.addView(button("Kembali ke Desktop") { buildHome() })
    }

    private fun showStorage() {
        base("Penyimpanan & Backup")
        val saved = prefs.getString("work_tree", null)
        content.addView(text(if (saved == null) "Folder kerja belum dipilih." else "Folder kerja tersimpan melalui Android Storage Access Framework."))
        content.addView(text("BIN Workspace sudah memakai streaming I/O, SHA-256, salinan kerja privat, backup salinan lama, dan ekspor byte-preserving. File asli di folder game belum dimodifikasi."))
        content.addView(button("Pilih / ganti folder") { chooseFolder() })
        content.addView(button("Kembali") { buildHome() })
    }
}
