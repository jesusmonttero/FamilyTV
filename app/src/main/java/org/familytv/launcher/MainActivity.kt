package org.familytv.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.util.Base64
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("family_tv_local", MODE_PRIVATE) }
    private val bg = Color.parseColor("#10151F")
    private var selected = "orange"
    private var admin = false
    private val tiles = mutableMapOf<String, View>()
    private fun dp(v: Int) = (v * resources.displayMetrics.density + .5f).toInt()
    private fun ids() = MenuModel.normalize(prefs.getString("services", MenuModel.defaults.joinToString(","))!!.split(','))
    private fun rounded(color: Int, radius: Int = 14, stroke: Int = 0): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat(); if (stroke != 0) setStroke(dp(3), stroke)
    }
    private fun label(s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD); includeFontPadding = false
    }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); selected = MenuModel.initial(ids()); showHome() }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); selected = MenuModel.initial(ids()); showHome() }
    override fun onBackPressed() { if (admin) showHome() else super.onBackPressed() }
    private fun showHome() {
        admin = false; tiles.clear()
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(dp(25), dp(12), dp(25), dp(10)) }
        root.addView(label("Family TV", 14f, Color.parseColor("#AEBACA")))
        root.addView(label("¿Qué quieres ver?", 28f, bold = true).apply { setPadding(0, dp(5), 0, dp(5)) })
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
        val rows = MenuModel.rows(ids())
        rows.forEach { line ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            grid.addView(row, LinearLayout.LayoutParams(-1, 0, 1f))
            line.forEach { id ->
                val service = MenuModel.catalog.first { it.id == id }
                val tile = tile(service, ids().size)
                val lp = LinearLayout.LayoutParams(0, -1, 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                row.addView(tile, lp); tiles[id] = tile
            }
        }
        val foot = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val settings = label("⚙  Ajustes", 16f, Color.parseColor("#AEBACA"), true).apply {
            setPadding(dp(10), dp(8), dp(10), dp(8)); isFocusable = true; isClickable = true
            setOnFocusChangeListener { v, f -> v.background = rounded(bg, 8, if(f) Color.WHITE else 0); if(f) selected = "settings" }
            setOnClickListener { authenticate { showAdmin() } }
        }
        foot.addView(settings); tiles["settings"] = settings
        foot.addView(label("Pulsa OK para entrar", 14f, Color.parseColor("#AEBACA")).apply { gravity = Gravity.END }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(foot); setContentView(root)
        (tiles[selected] ?: tiles[MenuModel.initial(ids())])?.requestFocus()
    }
    private fun tile(s: Service, count: Int): View {
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; isFocusable = true; isClickable = true; setPadding(dp(5), dp(5), dp(5), dp(5)); contentDescription = s.title + ", " + s.subtitle }
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(14), dp(6), dp(14), dp(6)); background = rounded(Color.parseColor(s.bg)); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        val compact = count >= 5
        inner.addView(label(s.symbol, if(compact) 20f else 25f, Color.parseColor(s.fg), true))
        inner.addView(label(s.title, if(compact) 19f else 25f, Color.parseColor(s.fg), true).apply { setPadding(0, dp(3), 0, dp(2)) })
        inner.addView(label(s.subtitle, if(compact) 12f else 14f, Color.parseColor(s.sub)))
        outer.addView(inner, LinearLayout.LayoutParams(-1, -1)); outer.background = rounded(bg, 19)
        outer.setOnFocusChangeListener { v, f -> v.background = rounded(bg, 19, if(f) Color.WHITE else 0); if(f) selected = s.id }
        outer.setOnClickListener { open(s) }; return outer
    }
    private fun open(s: Service) {
        when (s.id) {
            "orange" -> openHdmi()
            "tdt" -> openTdt()
            else -> {
                for (p in s.packages) { val intent = packageManager.getLeanbackLaunchIntentForPackage(p) ?: packageManager.getLaunchIntentForPackage(p); if (intent != null && launch(intent)) return }
                message("No está disponible", "No encontramos ${s.title}. Pide ayuda para instalar la aplicación oficial.")
            }
        }
    }
    private fun inputs(): List<TvInputInfo> = try { (getSystemService(TV_INPUT_SERVICE) as? TvInputManager)?.tvInputList.orEmpty().filter { it.type == TvInputInfo.TYPE_HDMI && it.isPassthroughInput } } catch (_: Exception) { emptyList() }
    private fun systemTvView(intent: Intent): Boolean {
        val candidates = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).filter {
            it.activityInfo.applicationInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0 && it.activityInfo.packageName != packageName
        }
        if (candidates.size != 1) return false
        val a = candidates.first().activityInfo
        return launch(Intent(intent).setClassName(a.packageName, a.name))
    }
    private fun openHdmi() {
        val id = prefs.getString("orange_input", null)
        val input = inputs().firstOrNull { it.id == id }
        if(input != null && systemTvView(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(input.id)))) return
        message("Ver Orange TV", "Pulsa el botón de entradas de tu mando y selecciona el HDMI del descodificador. Si necesitas ayuda, pide al administrador que configure Orange TV.")
    }
    private fun openTdt() {
        if (systemTvView(Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI))) return
        message("Ver canales TDT", "Pulsa el botón de entradas de tu mando y elige TV o Antena.")
    }
    private fun launch(intent: Intent): Boolean = try { startActivity(intent); true } catch (_: Exception) { false }
    private fun message(title: String, content: String) { AlertDialog.Builder(this).setTitle(title).setMessage(content).setPositiveButton("Volver", null).show() }
    private fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 120000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded } finally { spec.clearPassword() }
    }
    private fun askPin(title: String, callback: (String) -> Unit) {
        val e = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD; hint = "4–8 cifras"; setSingleLine(true) }
        AlertDialog.Builder(this).setTitle(title).setView(e).setNegativeButton("Cancelar", null).setPositiveButton("Aceptar") { _, _ -> callback(e.text.toString()) }.show()
        e.requestFocus()
    }
    private fun authenticate(ok: () -> Unit) {
        val saved = prefs.getString("pin_hash", null); val saltText = prefs.getString("pin_salt", null)
        if(saved == null || saltText == null) {
            askPin("Crea tu PIN de administrador") { p ->
                if(!p.matches(Regex("[0-9]{4,8}"))) { message("PIN no válido", "Elige entre 4 y 8 cifras."); return@askPin }
                askPin("Confirma tu PIN") { q ->
                    if (p != q) { message("Los PIN no coinciden", "Vuelve a intentarlo."); return@askPin }
                    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                    prefs.edit().putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP)).putString("pin_hash", Base64.encodeToString(hash(p,salt), Base64.NO_WRAP)).apply(); ok()
                }
            }
        } else askPin("PIN de administrador") { p ->
            val valid = p.matches(Regex("[0-9]{4,8}")) && MessageDigest.isEqual(hash(p,Base64.decode(saltText,Base64.NO_WRAP)),Base64.decode(saved,Base64.NO_WRAP))
            if(valid) ok() else message("PIN incorrecto", "Vuelve a intentarlo.")
        }
    }
    private fun showAdmin() {
        admin = true
        val options = arrayOf("Personalizar accesos", "Cambiar orden", "Configurar HDMI de Orange TV", "Ajustes de Android / recuperación", "Versión y ayuda")
        AlertDialog.Builder(this).setTitle("Ajustes de Family TV").setItems(options) { _, i -> when(i) {
            0 -> chooseServices(); 1 -> orderServices(); 2 -> chooseHdmi(); 3 -> { admin=false; if (!launch(Intent(Settings.ACTION_SETTINGS))) message("Ajustes", "Abre los ajustes con el mando original.") }; 4 -> message("Family TV 0.1.0-alpha", "Prueba local. No sustituir el launcher original hasta verificar recuperación, Home y HDMI.")
        } }.setNegativeButton("Volver") { _, _ -> admin=false }.setOnCancelListener { admin=false }.show()
    }
    private fun saveServices(list: List<String>) { prefs.edit().putString("services", MenuModel.normalize(list).joinToString(",")).apply(); selected = MenuModel.initial(ids()); showHome() }
    private fun chooseServices() {
        val chosen = ids().toMutableList(); val catalog = MenuModel.catalog
        val dialog = AlertDialog.Builder(this).setTitle("Accesos visibles (1–6)").setMultiChoiceItems(catalog.map{it.title}.toTypedArray(),catalog.map{it.id in chosen}.toBooleanArray()) { d, i, checked ->
            val id = catalog[i].id; val list = (d as AlertDialog).listView
            if(checked && chosen.size >= MenuModel.MAX) list.setItemChecked(i,false)
            else if(!checked && chosen.size == 1) list.setItemChecked(i,true)
            else if(checked) chosen.add(id) else chosen.remove(id)
        }.setPositiveButton("Guardar") { _, _ -> saveServices(chosen) }.setNegativeButton("Cancelar",null).create(); dialog.show()
    }
    private fun orderServices() {
        val current = ids().toMutableList()
        AlertDialog.Builder(this).setTitle("Cambiar orden").setItems(current.map { id -> MenuModel.catalog.first { it.id==id }.title }.toTypedArray()) { _, pos ->
            val actions = arrayOf("Mover antes", "Mover después")
            AlertDialog.Builder(this).setTitle("Mover acceso").setItems(actions) { _, dir ->
                val next = (pos + if(dir==0) -1 else 1).coerceIn(0,current.lastIndex); val item=current.removeAt(pos); current.add(next,item); saveServices(current)
            }.setNegativeButton("Cancelar",null).show()
        }.setNegativeButton("Cancelar",null).show()
    }
    private fun chooseHdmi() {
        val entries=inputs(); if(entries.isEmpty()) { message("No encontramos entradas HDMI", "Usa el selector de entradas de la televisión. No se cambiará ninguna configuración del sistema."); return }
        AlertDialog.Builder(this).setTitle("HDMI del descodificador").setItems(entries.map { it.loadLabel(this).toString() }.toTypedArray()) { _, i -> prefs.edit().putString("orange_input",entries[i].id).apply(); showHome() }.setNegativeButton("Cancelar",null).show()
    }
}
