package gr.indice.agents.dex.utilities

import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.foundation.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage

@Composable
fun UiImageView(
    modifier: Modifier = Modifier,
    uiImage: UiImage
) {
   when(uiImage) {
       is UiImage.Resource -> {
           Image(
               modifier = modifier,
               painter = uiImage.painter,
               contentDescription = "Logo"
           )
       }
       is UiImage.Url -> {
           val context = LocalContext.current

           val imageLoader = remember { ChatImageLoader.get(context) }
           AsyncImage(
               model = uiImage.url,
               contentDescription = "Logo",
               imageLoader = imageLoader,
               modifier = modifier
           )
       }
       is UiImage.Vector -> {
           Icon(
               imageVector = uiImage.imageVector,
               contentDescription = "Logo",
               modifier = modifier,
               tint = LocalContentColor.current
           )
       }
   }
}

@Composable
fun AnimatedSvg(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
            }
        },
        update = { webView ->
            if (webView.tag != url) {
                webView.tag = url
                val html = """
                <html style="height:100%">
                <body style="margin:0;height:100%;background:transparent">
                  <img src="$url" alt="Logo"
                       style="display:block;width:100%;height:100%;object-fit:contain">
                </body>
                </html>
            """.trimIndent()
                webView.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}