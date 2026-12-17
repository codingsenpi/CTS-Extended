/*
 *
 *  * Copyright (C) 2025 AKS-Labs (original author)
 *  *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *  *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.akslabs.circletosearch.utils

import android.graphics.Bitmap
import android.util.Base64
import com.akslabs.circletosearch.data.SearchEngine
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/** A bitmap encoded for direct-to-engine delivery: longest side <=1600px,
 *  JPEG q90, NO_WRAP base64 — the payload every engine's tab consumes. */
data class EncodedImage(val base64: String)

/**
 * Direct-delivery upload pages — no external image host is used. Each engine's
 * results tab loads a tiny generated page with THE ENGINE'S OWN ORIGIN as the
 * base URL; the page submits the engine's own upload form / endpoint (real
 * browser, real cookies, same origin) and navigates itself to the results.
 */
object ImageSearchUploader {

    /**
     * Encodes a bitmap for direct delivery: scales the longest side to <=1600px,
     * JPEG q90, NO_WRAP base64.
     */
    fun encode(bitmap: Bitmap): EncodedImage {
        val resized = ImageUtils.resizeBitmap(bitmap, 1600)
        val outputStream = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        return EncodedImage(Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP))
    }

    /**
     * Per-engine same-origin direct upload page.
     *
     * @return the base origin for [android.webkit.WebView.loadDataWithBaseURL]
     *         paired with the generated HTML document.
     */
    fun uploadPage(
        engine: SearchEngine,
        image: EncodedImage,
        language: String = java.util.Locale.getDefault().language,
    ): Pair<String, String> {
        val decodeBytes = """
              var bin = atob(B64), bytes = new Uint8Array(bin.length);
              for (var k = 0; k < bin.length; k++) bytes[k] = bin.charCodeAt(k);
        """.trimIndent()
        val origin: String
        val runBody: String
        when (engine) {
            is SearchEngine.Yandex -> {
                origin = "https://yandex.com/"
                runBody = """
              $decodeBytes
              var blob = new Blob([bytes], { type: 'image/jpeg' });
              var r = await fetch('https://yandex.com/images-apphost/image-download?cbird=111&images_avatars_size=preview&images_avatars_namespace=images-cbir',
                    { method: 'POST', body: blob });
              if (!r.ok) { var t = await r.text(); throw new Error('HTTP ' + r.status + ' — ' + t.slice(0, 120)); }
              var j = await r.json();
              var path = j && j.sizes && j.sizes.orig && j.sizes.orig.path;
              if (!path || !j.cbir_id) throw new Error('unexpected response');
              location.replace('https://yandex.com/images/search?rpt=imageview&url=' + encodeURIComponent(path) +
                '&cbir_id=' + encodeURIComponent(j.cbir_id) + '&cbir_page=search-by-image');
                """.trimIndent()
            }
            is SearchEngine.Google -> {
                origin = "https://lens.google.com/"
                runBody = """
              $decodeBytes
              var blob = new Blob([bytes], { type: 'image/jpeg' });
              // Lens wants the submitted image's pixel dimensions alongside the file.
              var dims = await new Promise(function (res) {
                var img = new Image();
                img.onload = function () { res(img.naturalWidth + ',' + img.naturalHeight); };
                img.onerror = function () { res('0,0'); };
                img.src = URL.createObjectURL(blob);
              });
              var f = document.createElement('form');
              f.method = 'POST';
              f.enctype = 'multipart/form-data';
              f.action = 'https://lens.google.com/v3/upload?hl=${language}&re=df&st=' + Date.now() + '&ep=gsbubb';
              var fi = document.createElement('input');
              fi.type = 'file'; fi.name = 'encoded_image'; fi.style.display = 'none';
              f.appendChild(fi);
              var di = document.createElement('input');
              di.type = 'hidden'; di.name = 'processed_image_dimensions'; di.value = dims;
              f.appendChild(di);
              document.body.appendChild(f);
              var dt = new DataTransfer();
              dt.items.add(new File([bytes], 'image.jpg', { type: 'image/jpeg' }));
              fi.files = dt.files;
              f.submit();
                """.trimIndent()
            }
            is SearchEngine.Bing -> {
                origin = "https://www.bing.com/"
                runBody = """
              var f = document.createElement('form');
              f.method = 'POST';
              f.enctype = 'multipart/form-data';
              f.action = 'https://www.bing.com/images/search?view=detailv2&iss=sbiupload&FORM=SBIIDP';
              function addText(name, value) {
                var i = document.createElement('input');
                i.type = 'hidden'; i.name = name; i.value = value;
                f.appendChild(i);
              }
              addText('cbir', 'sbi');
              addText('imageBin', B64);
              document.body.appendChild(f);
              f.submit();
                """.trimIndent()
            }
            is SearchEngine.TinEye -> {
                origin = "https://tineye.com/"
                runBody = """
              $decodeBytes
              var file = new File([bytes], 'image.jpg', { type: 'image/jpeg' });
              var fd = new FormData();
              fd.append('image', file);
              var r = await fetch('https://tineye.com/api/v1/result_json/?sort=score&order=desc',
                    { method: 'POST', body: fd, credentials: 'include' });
              if (r.status === 403 || r.status === 503) {
                location.replace('https://tineye.com/?verify=1');
                return;
              }
              if (!r.ok) { var t = await r.text(); throw new Error('HTTP ' + r.status + ' — ' + t.slice(0, 120)); }
              var j = await r.json();
              if (!j.query_hash) throw new Error('unexpected response');
              location.replace('https://tineye.com/search/' + j.query_hash + '?sort=score&order=desc');
                """.trimIndent()
            }
            else -> {
                origin = "about:blank"
                runBody = "fail('No direct-upload spec for ${engine.name}');"
            }
        }
        return origin to pageHtml(engine.name, image, runBody)
    }

    /** Shared fail-open scaffold: silent blank surface until results load, inline error + Retry on failure. */
    private fun pageHtml(engineName: String, image: EncodedImage, runBody: String): String = """
        <!DOCTYPE html>
        <html><head><meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
          :root { color-scheme: light dark; }
          body { font-family: sans-serif; background: #fff; color: #333;
                 display: flex; align-items: center; justify-content: center;
                 height: 100vh; margin: 0; }
          @media (prefers-color-scheme: dark) {
            body { background: #161616; color: #eee; }
          }
          .msg { text-align: center; }
          .err { color: #e53935; margin-top: 12px; max-width: 80vw; word-break: break-word; }
          .retry { margin-top: 12px; padding: 8px 16px; font-size: 14px; display: none; }
        </style></head>
        <body><div class="msg"><div class="err" id="err"></div>
        <button class="retry" id="retry" onclick="run()">Retry</button></div>
        <script>
          var ENGINE = ${JSONObject.quote(engineName)};
          var B64 = "${image.base64}";
          function fail(m) {
            try { console.warn('DIRECT[' + ENGINE + '] ' + m); } catch (e) {}
            document.getElementById('err').textContent = 'Upload failed: ' + m;
            document.getElementById('retry').style.display = 'inline-block';
          }
          function run() {
            document.getElementById('err').textContent = '';
            document.getElementById('retry').style.display = 'none';
            try {
              (async function () {
                $runBody
              })().catch(function (e) { fail(e && e.message ? e.message : e); });
            } catch (e) { fail(e && e.message ? e.message : e); }
          }
          run();
        </script></body></html>
    """.trimIndent()
}
