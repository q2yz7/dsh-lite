package com.dshlite.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dshlite.Attachment
import com.dshlite.AttachmentStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 输入框上方待发送的附件条，可逐个移除。 */
@Composable
fun AttachmentStrip(attachments: List<Attachment>, onRemove: (Attachment) -> Unit) {
    if (attachments.isEmpty()) return
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        attachments.forEach { a ->
            Row(
                Modifier.heightIn(min = 30.dp).background(CardHi, R)
                    .padding(start = 10.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    (if (a.isImage) "图片 " else "文件 ") + a.name,
                    fontSize = 10.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 96.dp),
                )
                val removeSource = remember { MutableInteractionSource() }
                val removePressed = rememberPressLatch(removeSource)
                val removeWipe by androidx.compose.animation.core.animateFloatAsState(
                    if (removePressed) 1f else 0f,
                    androidx.compose.animation.core.tween(
                        if (!LocalMotion.current.enabled) 0 else if (removePressed) 100 else 280,
                        easing = MechEasing,
                    ),
                    label = "removeAttachmentWipe",
                )
                Box(
                    Modifier.size(minTouchDp()).clip(CutSmall)
                        .drawBehind { efPressSweep(Color.Transparent, Signal, removeWipe) }
                        .efPressGraphics(removeSource)
                        .semantics { contentDescription = "移除附件 " + a.name }
                        .clickable(interactionSource = removeSource, indication = null, role = Role.Button) { onRemove(a) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("×", fontSize = 14.sp, color = if (removePressed) OnSignal else Dim)
                }
            }
        }
    }
}

/** 气泡里的附件：图片显示缩略图，文本文件显示文件名。 */
@Composable
fun AttachmentList(attachments: List<Attachment>) {
    if (attachments.isEmpty()) return
    Column(
        Modifier.fillMaxWidth().padding(top = if (attachments.isNotEmpty()) 6.dp else 0.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        attachments.forEach { a ->
            if (a.isImage) {
                ImageAttachment(a)
            } else {
                Row(
                    Modifier.fillMaxWidth().background(CardHi, R)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("文件", fontSize = 10.sp, color = Blue)
                    Spacer(Modifier.size(6.dp))
                    Text(a.name, fontSize = 11.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ImageAttachment(a: Attachment) {
    val bmp by produceState<Bitmap?>(initialValue = ThumbCache.get(a.path), a.path) {
        if (value == null) {
            val loaded = withContext(Dispatchers.IO) {
                ThumbCache.get(a.path) ?: AttachmentStore.decodeThumbnail(a)
            }
            if (loaded != null) ThumbCache.put(a.path, loaded)
            value = loaded
        }
    }
    Column(Modifier.fillMaxWidth()) {
        val b = bmp
        if (b != null) {
            Image(
                bitmap = b.asImageBitmap(),
                contentDescription = "图片 " + a.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(110.dp)
                    .background(CardHi, R),
            )
        } else {
            Box(
                Modifier.fillMaxWidth().height(56.dp).background(CardHi, R),
                contentAlignment = Alignment.Center,
            ) { Text("图片 " + a.name, fontSize = 10.sp, color = Dim) }
        }
        Text("图片 │ " + a.name, fontSize = 10.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** 历史消息滚动时避免同一张缩略图反复从磁盘解码。不做 recycle，交给 GC。 */
private object ThumbCache {
    private const val MAX_ENTRIES = 24
    private val map = LinkedHashMap<String, Bitmap>(MAX_ENTRIES, 0.75f, true)

    @Synchronized
    fun get(path: String): Bitmap? = map[path]

    @Synchronized
    fun put(path: String, bitmap: Bitmap) {
        map[path] = bitmap
        while (map.size > MAX_ENTRIES) {
            val it = map.entries.iterator()
            if (!it.hasNext()) break
            it.next()
            it.remove()
        }
    }
}
