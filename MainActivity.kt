package com.ghostface.iptv.tv

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

/** GhostFace IPTV 2: acesso exclusivo por Xtream Codes API. */
class MainActivity : Activity() {
    private val bg = 0xFF0A0A0E.toInt()
    private val panel = 0xFF171720.toInt()
    private val purple = 0xFF8B5CF6.toInt()
    private val muted = 0xFFA3A4B1.toInt()
    private val io = Executors.newSingleThreadExecutor()
    private lateinit var root: LinearLayout
    private lateinit var serverInput: EditText
    private lateinit var userInput: EditText
    private lateinit var passInput: EditText
    private var screen = "login"
    private var lastCategoryScreen = "home"
    private var currentCategoryType = "live"
    private var currentCategoryTitle = "Categorias ao vivo"
    private var server = ""
    private var username = ""
    private var password = ""
    private var liveCategories = JSONArray()
    private var movieCategories = JSONArray()
    private var seriesCategories = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.decorView.systemUiVisibility = 5894
        val prefs = getSharedPreferences("xtream", MODE_PRIVATE)
        server = prefs.getString("server", "") ?: ""
        username = prefs.getString("username", "") ?: ""
        password = prefs.getString("password", "") ?: ""
        if (server.isNotBlank() && username.isNotBlank() && password.isNotBlank()) connectXtream()
        else showLogin()
    }

    private fun baseRoot(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(bg)
        setPadding(dp(34), dp(24), dp(34), dp(24))
        descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
    }

    private fun showLogin() {
        screen = "login"
        root = baseRoot()
        root.gravity = Gravity.CENTER_VERTICAL
        root.addView(label("GhostFace IPTV", 30f, Color.WHITE, true))
        root.addView(label("ENTRAR COM XTREAM CODES", 15f, purple, true).apply { setPadding(0, dp(8), 0, dp(22)) })
        serverInput = edit("URL do servidor (ex.: https://servidor.com:8080)", server)
        userInput = edit("Usuário", username)
        passInput = edit("Senha", password).apply { inputType = 0x00000081 }
        listOf(serverInput, userInput, passInput).forEach { field ->
            root.addView(field, LinearLayout.LayoutParams(-1, dp(58)).apply { bottomMargin = dp(12) })
        }
        root.addView(action("CONECTAR", true) { saveAndConnect() }, LinearLayout.LayoutParams(-1, dp(58)).apply { topMargin = dp(8) })
        root.addView(label("Acesso exclusivo por Xtream Codes. Não há importação M3U.", 13f, muted).apply { setPadding(0, dp(18), 0, 0) })
        setContentView(root)
        RemoteFocus.focusFirst(root)
    }

    private fun edit(hintText: String, value: String) = EditText(this).apply {
        hint = hintText
        setText(value)
        textSize = 16f
        setTextColor(Color.WHITE)
        setHintTextColor(muted)
        singleLine = true
        setPadding(dp(16), 0, dp(16), 0)
        background = shape(panel, 12, 0xFF393944.toInt())
        isFocusable = true
        isFocusableInTouchMode = true
    }

    private fun saveAndConnect() {
        server = serverInput.text.toString().trim().trimEnd('/')
        username = userInput.text.toString().trim()
        password = passInput.text.toString()
        if (server.isBlank() || username.isBlank() || password.isBlank()) {
            toast("Informe servidor, usuário e senha.")
            return
        }
        if (!server.startsWith("http://") && !server.startsWith("https://")) server = "http://$server"
        getSharedPreferences("xtream", MODE_PRIVATE).edit()
            .putString("server", server).putString("username", username).putString("password", password).apply()
        connectXtream()
    }

    private fun connectXtream() {
        screen = "loading"
        root = baseRoot()
        root.gravity = Gravity.CENTER
        root.addView(label("Conectando ao servidor Xtream Codes...", 20f, Color.WHITE, true))
        setContentView(root)
        io.execute {
            try {
                val auth = apiRequest(null)
                val userInfo = auth.optJSONObject("user_info")
                if (userInfo == null || userInfo.optInt("auth", 0) != 1) throw Exception("Usuário ou senha inválidos.")
                val live = apiArray("get_live_categories")
                val movies = apiArray("get_vod_categories")
                val series = apiArray("get_series_categories")
                liveCategories = live
                movieCategories = movies
                seriesCategories = series
                runOnUiThread { showHome(userInfo) }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Falha na conexão: ${e.message ?: "verifique os dados"}", Toast.LENGTH_LONG).show()
                    showLogin()
                }
            }
        }
    }

    private fun apiRequest(action: String?): JSONObject {
        val query = "username=${enc(username)}&password=${enc(password)}" + if (action == null) "" else "&action=${enc(action)}"
        val url = URL("$server/player_api.php?$query")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code !in 200..299) throw Exception("HTTP $code")
            return JSONObject(body)
        } finally { connection.disconnect() }
    }

    private fun enc(value: String) = URLEncoder.encode(value, "UTF-8")

    private fun showHome(userInfo: JSONObject) {
        screen = "home"
        root = baseRoot()
        root.addView(label("GhostFace IPTV", 29f, Color.WHITE, true))
        root.addView(label("Conectado: $username", 14f, muted).apply { setPadding(0, dp(5), 0, dp(22)) })
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        content.addView(action("AO VIVO  •  ${liveCategories.length()} categorias", false) { showCategories("live", "Categorias ao vivo", liveCategories) })
        content.addView(action("FILMES  •  ${movieCategories.length()} categorias", false) { showCategories("movie", "Categorias de filmes", movieCategories) })
        content.addView(action("SÉRIES  •  ${seriesCategories.length()} categorias", false) { showCategories("series", "Categorias de séries", seriesCategories) })
        content.addView(action("PESQUISAR", false) { showSearch() })
        content.addView(action("ALTERAR ACESSO", false) { showLogin() })
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        RemoteFocus.focusFirst(root)
    }

    private fun showCategories(type: String, title: String, data: JSONArray) {
        currentCategoryType = type
        currentCategoryTitle = title
        screen = "categories"
        root = baseRoot()
        root.addView(label(title, 25f, Color.WHITE, true).apply { setPadding(0, 0, 0, dp(18)) })
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (i in 0 until data.length()) {
            val item = data.optJSONObject(i) ?: continue
            val name = item.optString("category_name", "Categoria")
            val id = item.optString("category_id", "")
            list.addView(action(name, false) { showCategoryContents(type, name, id) })
        }
        if (data.length() == 0) list.addView(label("Nenhuma categoria retornada pelo servidor.", 16f, muted))
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(action("VOLTAR", false) { showHome(JSONObject()) })
        setContentView(root)
        RemoteFocus.focusFirst(root)
    }

    private fun showCategoryContents(type: String, categoryName: String, categoryId: String) {
        screen = "contents"
        root = baseRoot()
        root.addView(label(categoryName, 24f, Color.WHITE, true).apply { setPadding(0, 0, 0, dp(16)) })
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(action("VOLTAR", false) {
            val categories = when (currentCategoryType) { "live" -> liveCategories; "movie" -> movieCategories; else -> seriesCategories }
            showCategories(currentCategoryType, currentCategoryTitle, categories)
        })
        setContentView(root)
        list.addView(label("Carregando conteúdo...", 16f, muted))
        io.execute {
            try {
                val actionName = when (type) { "live" -> "get_live_streams"; "movie" -> "get_vod_streams"; else -> "get_series" }
                val data = apiArray(actionName, categoryId)
                runOnUiThread {
                    list.removeAllViews()
                    for (i in 0 until data.length()) {
                        val item = data.optJSONObject(i) ?: continue
                        val name = item.optString("name", "Conteúdo")
                        list.addView(action(name, false) { toast("Item selecionado: $name. Reprodução será integrada na etapa do player.") })
                    }
                    if (data.length() == 0) list.addView(label("Nenhum item nesta categoria.", 16f, muted))
                    RemoteFocus.focusFirst(list)
                }
            } catch (e: Exception) { runOnUiThread { toast("Erro ao carregar: ${e.message}") } }
        }
        RemoteFocus.focusFirst(root)
    }

    private fun apiArray(action: String, categoryId: String? = null): JSONArray {
        val query = "username=${enc(username)}&password=${enc(password)}&action=${enc(action)}" +
            if (categoryId == null) "" else "&category_id=${enc(categoryId)}"
        val connection = (URL("$server/player_api.php?$query").openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000; readTimeout = 20000; requestMethod = "GET"
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code !in 200..299) throw Exception("HTTP $code")
            return JSONArray(body)
        } finally { connection.disconnect() }
    }

    private fun showSearch() {
        screen = "search"
        root = baseRoot()
        root.addView(label("Pesquisar catálogo", 24f, Color.WHITE, true))
        val input = edit("Digite o nome do conteúdo", "")
        root.addView(input, LinearLayout.LayoutParams(-1, dp(58)).apply { topMargin = dp(18); bottomMargin = dp(14) })
        root.addView(action("BUSCAR", true) {
            val term = input.text.toString().trim().lowercase()
            if (term.isBlank()) toast("Digite algo para pesquisar.") else {
                val all = JSONArray()
                listOf(liveCategories, movieCategories, seriesCategories).forEach { arr ->
                    for (i in 0 until arr.length()) { val obj = arr.optJSONObject(i); if (obj != null && obj.optString("category_name").lowercase().contains(term)) all.put(obj) }
                }
                showSearchResults(term, all)
            }
        })
        root.addView(action("VOLTAR", false) { showHome(JSONObject()) })
        setContentView(root)
        RemoteFocus.focusFirst(root)
    }

    private fun showSearchResults(term: String, results: JSONArray) {
        screen = "results"
        root = baseRoot()
        root.addView(label("Resultados para: $term", 22f, Color.WHITE, true))
        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            root.addView(label(item.optString("category_name"), 16f, Color.WHITE))
        }
        root.addView(action("VOLTAR", false) { showSearch() })
        setContentView(root)
        RemoteFocus.focusFirst(root)
    }

    private fun action(caption: String, primary: Boolean, click: () -> Unit) = TextView(this).apply {
        text = caption; textSize = 16f; typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER_VERTICAL
        setTextColor(Color.WHITE); setPadding(dp(18), 0, dp(18), 0)
        background = shape(if (primary) 0xFF49306F.toInt() else panel, 13, if (primary) purple else 0xFF30303A.toInt())
        isFocusable = true; isFocusableInTouchMode = true
        setOnClickListener { click() }; RemoteFocus.configure(this)
        layoutParams = LinearLayout.LayoutParams(-1, dp(58)).apply { bottomMargin = dp(12) }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun shape(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat(); if (stroke != null) setStroke(dp(1), stroke)
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            when (screen) {
                "login" -> AlertDialog.Builder(this).setMessage("Deseja sair do GhostFace IPTV?").setNegativeButton("CANCELAR", null).setPositiveButton("SAIR") { _, _ -> finish() }.show()
                "home" -> AlertDialog.Builder(this).setMessage("Deseja sair do GhostFace IPTV?").setNegativeButton("CANCELAR", null).setPositiveButton("SAIR") { _, _ -> finish() }.show()
                "categories", "search" -> showHome(JSONObject())
                "contents" -> {
                    val categories = when (currentCategoryType) { "live" -> liveCategories; "movie" -> movieCategories; else -> seriesCategories }
                    showCategories(currentCategoryType, currentCategoryTitle, categories)
                }
                "results" -> showSearch()
                else -> showLogin()
            }
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            currentFocus?.performClick(); return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        io.shutdownNow()
        super.onDestroy()
    }
}
