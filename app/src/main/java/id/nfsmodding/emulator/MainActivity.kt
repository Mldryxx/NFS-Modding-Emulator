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
        content.addView(text("Tahap 0.1 • Fondasi aplikasi native", 12f))
        content.addView(button("Pilih folder kerja NFS") { chooseFolder() })
        content.addView(text("TOOLS", 12f, true))
        content.addView(button("Windows Apps  ·  Binary / Binarius / TexEd") { showApps() })
        content.addView(button("CFG Installer") { showCfg() })
        content.addView(button("Runtime & Dependencies") { showRuntimes() })
        content.addView(button("Penyimpanan & Backup") { showStorage() })
        content.addView(text("STATUS IMPLEMENTASI", 12f, true))
        content.addView(text(
            "Launcher native dan navigasi dasar tersedia. Wine/Box64, installer runtime, " +
            "serta kompatibilitas editor Windows belum terintegrasi pada build fondasi ini."
        ))
    }

    private fun chooseFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        startActivityForResult(intent, 1001)
    }

    @Deprecated("Use Activity Result API in production iteration")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                prefs.edit().putString("work_tree", uri.toString()).apply()
                Toast.makeText(this, "Folder kerja disimpan", Toast.LENGTH_SHORT).show()
                buildHome()
            }
        }
    }

    private fun showApps() {
        base("Windows Applications")
        content.addView(text("Daftar aplikasi target. Penambahan aplikasi akan diaktifkan setelah backend Wine tersedia."))
        listOf(
            "Binary / Binarius" to "Editor struktur BIN NFS",
            "NFS TexEd" to "Editor tekstur dan arsip tekstur",
            "NFS-Cfg Installer" to "Installer konfigurasi kendaraan",
            "Savegame Editor" to "Utilitas savegame NFS",
            "Tools modding lainnya" to "Aplikasi Windows tambahan"
        ).forEach { (name, desc) ->
            content.addView(text(name, 17f, true))
            content.addView(text(desc, 13f))
            content.addView(text("Belum diaktifkan — menunggu integrasi compatibility layer.", 12f))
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
        content.addView(text("Runtime tidak dibundel secara membabi-buta. Setiap aplikasi akan diperiksa kebutuhannya agar ukuran dan penggunaan RAM tetap rendah."))
        val items = listOf(
            "Wine + Box64" to "Backend utama untuk menjalankan aplikasi Windows x86/x64 di ARM64.",
            "DirectX 9 / D3DX" to "Komponen kompatibilitas grafis lama; gunakan implementasi Wine/DXVK atau paket legal yang sesuai.",
            "Visual C++ Runtime" to "Pilih versi sesuai dependensi aplikasi (mis. VC++ 2005–2022).",
            ".NET Framework / Wine Mono" to "Untuk editor berbasis .NET; versi dipilih per aplikasi.",
            "Visual Basic Runtime" to "Untuk aplikasi Windows lawas yang memerlukannya.",
            "DirectPlay / OpenAL" to "Komponen opsional, hanya dipasang bila dibutuhkan.",
            "DLL khusus aplikasi" to "Dikelola per profil aplikasi, bukan disalin global tanpa pemeriksaan."
        )
        items.forEach { (name, desc) ->
            content.addView(text(name, 16f, true))
            content.addView(text(desc, 13f))
            content.addView(text("Belum terpasang • menunggu backend runtime", 12f))
        }
        content.addView(button("Kembali") { buildHome() })
    }

    private fun showStorage() {
        base("Penyimpanan & Backup")
        val saved = prefs.getString("work_tree", null)
        content.addView(text(if (saved == null) "Folder kerja belum dipilih." else "Folder kerja tersimpan melalui Android Storage Access Framework."))
        content.addView(text("Rencana mesin file: streaming I/O, temporary output, verifikasi ukuran/hash, atomic replace bila didukung, backup sebelum modifikasi, dan pemulihan setelah gagal."))
        content.addView(button("Pilih / ganti folder") { chooseFolder() })
        content.addView(button("Kembali") { buildHome() })
    }
}
