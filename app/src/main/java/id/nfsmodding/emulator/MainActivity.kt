package id.nfsmodding.emulator

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("nfs_modding", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        base("Modding Center")
        content.addView(text("Lingkungan editing NFS untuk Android", 15f))
        content.addView(text("Tahap 0.3 • Runtime package installation", 12f))
        content.addView(button("Pilih folder kerja NFS") { chooseFolder() })
        content.addView(text("TOOLS", 12f, true))
        content.addView(button("Windows Apps  ·  Binary / Binarius / TexEd") { showApps() })
        content.addView(button("CFG Installer") { showCfg() })
        content.addView(button("Runtime & Dependencies") { showRuntimes() })
        content.addView(button("Penyimpanan & Backup") { showStorage() })
        content.addView(text("STATUS IMPLEMENTASI", 12f, true))
        content.addView(text(
            "Pemeriksa paket runtime ARM64 dan workflow build APK sudah ditambahkan. " +
            "Wine/Box64 belum dieksekusi; binary Android ARM64 dan lingkungan Linux yang cocok masih diperlukan."
        ))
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

    private fun showApps() {
        base("Windows Applications")
        content.addView(text("Daftar aplikasi target. Peluncuran akan diaktifkan setelah runtime benar-benar terintegrasi dan lolos pengujian."))
        listOf(
            "Binary / Binarius" to "Editor struktur BIN NFS",
            "NFS TexEd" to "Editor tekstur dan arsip tekstur",
            "NFS-Cfg Installer" to "Installer konfigurasi kendaraan",
            "Savegame Editor" to "Utilitas savegame NFS",
            "Tools modding lainnya" to "Aplikasi Windows tambahan"
        ).forEach { (name, desc) ->
            content.addView(text(name, 17f, true))
            content.addView(text(desc, 13f))
            content.addView(text("Belum diaktifkan — menunggu runtime Wine/Box64.", 12f))
        }
        content.addView(button("Kembali") { buildHome() })
    }

    private fun showCfg() {
        base("CFG Installer")
        content.addView(text("Target modul: membaca paket installer kendaraan, memvalidasi file, membuat backup, memasang perubahan database GLOBALB, dan menyediakan rollback."))
        content.addView(text("Status: spesifikasi modul dicatat; parser installer belum diimplementasikan."))
        content.addView(button("Kembali") { buildHome() })
    }

    private fun showRuntimes() {
        base("Runtime & Dependencies")
        content.addView(text("Paket runtime harus dibuat khusus untuk Android ARM64. ZIP biasa berisi executable Linux ARM64 belum tentu dapat dijalankan di Android."))
        content.addView(text("Wine menyediakan kompatibilitas API Windows; Box64 menerjemahkan executable Linux x86-64. Keduanya membutuhkan rootfs dan library yang cocok."))
        content.addView(button("Pasang paket Wine + Box64 (.ZIP)") { chooseRuntimePackage() })
        val imported = prefs.getString("runtime_package_summary", null)
        if (imported != null) {
            content.addView(text("PAKET TERAKHIR LOLOS PEMERIKSAAN", 12f, true))
            content.addView(text(imported, 13f))
            content.addView(text("Status: file runtime diekstrak ke penyimpanan privat aplikasi. Eksekusi Wine/Box64 belum diaktifkan.", 12f))
            content.addView(text("Lokasi: ${prefs.getString("runtime_package_path", "tidak tersedia")}", 11f))
        } else {
            content.addView(text("Belum ada paket runtime yang diperiksa.", 12f))
        }
        content.addView(text("KOMPONEN TARGET", 12f, true))
        val items = listOf(
            "Wine ARM64" to "Lapisan API Windows dan proses Windows.",
            "Box64" to "Eksekusi aplikasi Linux x86-64 di host ARM64.",
            "Box86 (opsional)" to "Dukungan executable Linux x86 32-bit bila dibutuhkan.",
            "Linux rootfs" to "Loader, libc dan library userspace yang sesuai dengan build runtime.",
            "DirectX / D3DX" to "Komponen kompatibilitas grafis yang dipilih per aplikasi.",
            "VC++ / .NET / VB / DirectPlay / OpenAL" to "Dependensi tambahan hanya jika aplikasi memerlukannya."
        )
        items.forEach { (name, desc) ->
            content.addView(text(name, 16f, true))
            content.addView(text(desc, 13f))
        }
        content.addView(button("Kembali") { buildHome() })
    }

    private fun showStorage() {
        base("Penyimpanan & Backup")
        val saved = prefs.getString("work_tree", null)
        content.addView(text(if (saved == null) "Folder kerja belum dipilih." else "Folder kerja tersimpan melalui Android Storage Access Framework."))
        content.addView(text("Mesin file berikutnya: streaming I/O, temporary output, verifikasi hash, backup sebelum modifikasi, dan pemulihan setelah gagal."))
        content.addView(button("Pilih / ganti folder") { chooseFolder() })
        content.addView(button("Kembali") { buildHome() })
    }
}
