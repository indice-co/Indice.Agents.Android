package gr.indice.agents.dex.ui.elements

import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.viewinterop.AndroidView
import gr.indice.agents.dex.utilities.LocalColors


const val DEX_CSS = """
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
:root {
  --primary: #422ad5; --bg: #ffffff; --bg-soft: #f8f8f8; --border: #eeeeee;
  --text: #18181b; --muted: rgba(24,24,27,.6); --info: #00bafe;
}
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: sans-serif; font-size: .95rem; line-height: 1.55; color: var(--text); }
a { color: var(--primary); text-decoration: none; }
ul { list-style: none; margin: .5rem 0; }
li { margin: .375rem 0; }
img { max-width: 100%; height: auto; border-radius: .75rem; }

.dex-card { display: flex; gap: 1rem; align-items: flex-start; padding: 1rem; margin: .25rem 0; border: 1px solid var(--border); border-radius: 1rem; background: var(--bg); }
.dex-card img { width: 5rem; height: 5rem; border-radius: 50%; object-fit: cover; flex: none; outline: 2px solid var(--primary); outline-offset: 2px; }
.dex-badge { display: inline-block; padding: .125rem .625rem; border-radius: 999px; font-size: .75rem; font-weight: 500; background: rgba(66,42,213,.12); color: var(--primary); }

.dex-sheet { max-width: 30rem; margin: .25rem 0; overflow: hidden; border: 1px solid var(--border); border-radius: 1rem; background: var(--bg); }
.dex-sheet > * { padding: .875rem 1.125rem; }
.dex-sheet > * + * { border-top: 1px solid var(--border); }
.dex-sheet h3 { margin: .125rem 0 .5rem; font-size: 1.25rem; font-weight: 600; line-height: 1.3; }
.dex-sheet-head, .dex-sheet-row, .dex-sheet-foot { display: flex; flex-wrap: wrap; gap: .75rem 1rem; align-items: flex-start; justify-content: space-between; }
.dex-sheet-row { align-items: center; }
.dex-sheet-foot { align-items: flex-end; background: var(--bg-soft); }
.dex-sheet-media { text-align: center; }
.dex-sheet-media img { max-height: 10rem; border-radius: 0; }

.dex-eyebrow, .dex-facts dt { font-size: .7rem; font-weight: 600; letter-spacing: .08em; text-transform: uppercase; color: var(--muted); }
.dex-lead { font-size: 1.05rem; font-weight: 500; }
.dex-muted { font-size: .85em; color: var(--muted); }
.dex-plate { flex: none; padding: .3rem .7rem .3rem 1.2rem; border: 1.5px solid var(--text); border-radius: .375rem; box-shadow: inset .6rem 0 0 var(--info); font-family: monospace; font-size: 1.05rem; font-weight: 600; letter-spacing: .1em; }
.dex-facts { display: grid; grid-template-columns: repeat(auto-fit, minmax(8.5rem, 1fr)); gap: .75rem 1.25rem; }
.dex-facts dd { font-weight: 500; overflow-wrap: anywhere; }
.dex-amount { font-size: 1.6rem; font-weight: 700; line-height: 1.15; }
.dex-code { font-family: monospace; font-size: .9rem; letter-spacing: .04em; overflow-wrap: anywhere; }
</style>
"""

@Composable
fun ChatHtmlView(html: String, modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val uriHandler = LocalUriHandler.current
    val colors = LocalColors.current
    val document = remember(html, isDark) { htmlDocument(html, textColor = colors.contentColor, linkColor = colors.primary) }

    AndroidView(
        modifier = modifier
            .fillMaxWidth(),
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(Color.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = WebView.OVER_SCROLL_NEVER

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    setGeolocationEnabled(false)
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    textZoom = 100
                    setSupportZoom(false)
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val url = request.url
                        if (request.hasGesture() ) {
                            uriHandler.openUri(url.toString())
                        }
                        return true
                    }
                }

                loadDataWithBaseURL(null, "<!DOCTYPE html>$DEX_CSS$document", "text/html", "utf-8", null)
            }
        }
    )
}

private fun htmlDocument(html: String, textColor: androidx.compose.ui.graphics.Color, linkColor: androidx.compose.ui.graphics.Color): String {
    val scheme = "light"
    fun androidx.compose.ui.graphics.Color.toHex(): String {
        return String.format("#%06X", this.toArgb() and 0xFFFFFF)
    }
//    val textColor = if (isDark) "#f5f5f5" else "#202124"
//    val linkColor = if (isDark) "#80b5ff" else "#1263c5"
    return """
        <!doctype html><html><head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width,initial-scale=1">
        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'none'; style-src 'unsafe-inline'; img-src data: https: http:; frame-src 'none'; object-src 'none'; connect-src 'none'; form-action 'none'; base-uri 'none'">
        <style>
        :root { color-scheme: $scheme; }
        html, body { margin: 0; padding: 0; background: transparent; }
        body { font: 17px sans-serif; color: ${textColor.toHex()}; line-height: 1.5; overflow-wrap: anywhere; }
        #indice-content { display: flow-root; padding: 2px; }
        * { box-sizing: border-box; }
        img, svg { max-width: 100%; height: auto; }
        p { margin: .35em 0; }
        h1, h2, h3, h4 { margin: .6em 0 .2em; line-height: 1.2; }
        h1 { font-size: 1.5em; } h2 { font-size: 1.3em; } h3 { font-size: 1.1em; }
        a { color: ${linkColor.toHex()}; }
        pre { white-space: pre-wrap; } table { border-collapse: collapse; max-width: 100%; }
        th, td { padding: .3em; border: 1px solid #8886; }
        figure { margin: 0; }
        .dex-card { display: flex; gap: 1em; align-items: flex-start; padding: 1em; border: 1px solid #8886; border-radius: 1em; }
        .dex-card img { width: 5em; height: 5em; border-radius: 50%; object-fit: cover; flex: none; }
        .dex-muted { opacity: .7; font-size: .85em; }
        .dex-badge { display: inline-block; padding: .1em .6em; border-radius: 1em; font-size: .8em; background: #8883; }
        </style></head><body><div id="indice-content">$html</div></body></html>
    """.trimIndent()
}