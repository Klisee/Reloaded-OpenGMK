package com.klisee.reloaded.gmk

import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
actual fun TouchEditorScreen(settings: SettingsStore, onBack: () -> Unit) {
    TouchEditorOrientation()
    TouchEditorSystemUi()
    val context = LocalContext.current
    BaseTouchEditorScreen(AndroidTouchPreferences(settings), context.filesDir, onBack)
}

internal class AndroidTouchPreferences(private val settings: SettingsStore) {
    fun touchLayouts(): Map<String, TouchPlacement> = settings.touchLayouts
    fun saveTouchLayouts(values: Map<String, TouchPlacement>, filesDir: File) { settings.touchLayouts = values }
    val keepAspect: Boolean get() = settings.keepAspect
    val touchOpacityPercent: Int get() = (settings.touchOpacity * 100f).roundToInt().coerceIn(5, 100)
    val touchAppearance: TouchAppearance get() = settings.touchAppearance
    val touchSprites: Map<String, String> get() = settings.touchSprites
}

private fun TouchAppearance.image(bitmap: android.graphics.Bitmap, tint: Int?): ImageBitmap {
    if (tint == null) return bitmap.asImageBitmap()
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    for (i in pixels.indices) {
        val pixel = pixels[i]
        val light = maxOf((pixel shr 16) and 255, (pixel shr 8) and 255, pixel and 255)
        fun channel(shift: Int) = ((light * ((tint shr shift) and 255) + 127) / 255) shl shift
        pixels[i] = (pixel and -0x1000000) or channel(16) or channel(8) or channel(0)
    }
    return android.graphics.Bitmap.createBitmap(pixels, bitmap.width, bitmap.height, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

private var transparentSkinNames: Set<String>? = null

/** Los sprites del diseño Transparente que lleva la app, con su ruta dentro de assets. */
private fun transparentSkin(context: android.content.Context): Set<String> =
    transparentSkinNames ?: (context.assets.list("transparent")?.map { "transparent/$it" }?.toSet() ?: emptySet()).also { transparentSkinNames = it }

@Composable
private fun controlImages(context: android.content.Context, prefs: AndroidTouchPreferences, appearance: TouchAppearance, profile: TouchProfile): Map<String, ImageBitmap> {
    val sprites = prefs.touchSprites
    return remember(appearance.colorHex, appearance.design, sprites, profile) {
        val images = mutableMapOf<String, ImageBitmap>()
        val transparent = appearance.design == TouchDesign.TRANSPARENT
        for (target in TouchSprites.targets) {
            // Con el diseño Transparente todos los botones tienen sprite, también los que no lo tenían.
            val name = target.asset ?: (if (transparent) "${target.id}.png" else null) ?: continue
            val asset = TouchSprites.bundledAsset(target.id, profile) ?: (if (transparent) name else null) ?: continue
            runCatching {
                val path = if (transparent && "transparent/$asset" in transparentSkin(context)) "transparent/$asset" else asset
                context.assets.open(path).use { stream ->
                    BitmapFactory.decodeStream(stream)?.let { bitmap ->
                        images[name] = appearance.image(bitmap, if (name.startsWith("joystick")) null else appearance.tint)
                    }
                }
            }
        }
        for (target in TouchSprites.targets) runCatching {
            TouchSprites.read(context, TouchSprites.effectiveKey(target.id, profile, sprites), sprites)?.let { bytes ->
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { bitmap ->
                    val image = appearance.image(bitmap, if (target.id.startsWith("joystick")) null else appearance.tint)
                    images["custom/" + target.id] = image
                    if (target.id.startsWith("joystick")) images[target.asset!!] = image
                }
            }
        }
        images
    }
}

private fun DrawScope.drawControl(spec: TouchControlSpec, g: TouchGeometry, appearance: TouchAppearance, images: Map<String, ImageBitmap>, alpha: Float, paint: Paint, scale: Float = 1f, brightness: Float = 1f) {
    val radius = g.radius * scale
    val halfWidth = g.halfWidth * scale
    val center = Offset(g.x, g.y)
    val custom = images["custom/" + spec.id]
    val sprite = custom ?: (spec.asset ?: if (appearance.design == TouchDesign.TRANSPARENT) "${spec.id}.png" else null)?.let { images[it] }
    if ((appearance.style == TouchStyle.ORIGINAL || custom != null) && sprite != null) {
        drawImage(sprite, dstOffset = IntOffset((g.x - halfWidth).roundToInt(), (g.y - radius).roundToInt()),
            dstSize = IntSize((halfWidth * 2).roundToInt().coerceAtLeast(1), (radius * 2).roundToInt().coerceAtLeast(1)),
            alpha = alpha, filterQuality = FilterQuality.None,
            colorFilter = ColorFilter.tint(Color(brightness, brightness, brightness), BlendMode.Modulate))
        return
    }
    val tint = appearance.tint
    val accent = if (tint == null) Color.White else Color(0xFF000000 or tint.toLong())
    val border = accent.copy(red = accent.red * brightness, green = accent.green * brightness, blue = accent.blue * brightness, alpha = (if (tint == null) .6f else .9f) * alpha)
    val fill = if (tint == null) Color(.1f * brightness, .1f * brightness, .16f * brightness, .28f * alpha) else Color(accent.red * .28f * brightness, accent.green * .28f * brightness, accent.blue * .28f * brightness, .7f * alpha)
    if (appearance.style == TouchStyle.PIXEL || abs(spec.aspect - 1f) > .1f) {
        val inset = maxOf(radius * .13f, 1f)
        drawRect(border, Offset(g.x - halfWidth, g.y - radius), Size(halfWidth * 2, radius * 2))
        drawRect(fill, Offset(g.x - halfWidth + inset, g.y - radius + inset), Size((halfWidth - inset) * 2, (radius - inset) * 2))
        if (appearance.style == TouchStyle.PIXEL) {
            drawRect(Color.White.copy(alpha = .23f * alpha), Offset(g.x - halfWidth + inset, g.y - radius + inset), Size((halfWidth - inset) * 2, inset))
            drawRect(Color.Black.copy(alpha = .35f * alpha), Offset(g.x - halfWidth + inset, g.y + radius - inset * 2), Size((halfWidth - inset) * 2, inset))
        }
    } else {
        drawCircle(fill, radius, center)
        drawCircle(border, radius, center, style = Stroke(maxOf(1f, size.width * .0013f)))
    }
    paint.color = android.graphics.Color.rgb((255 * brightness).roundToInt(), (255 * brightness).roundToInt(), (255 * brightness).roundToInt())
    paint.alpha = (.95f * alpha * 255).roundToInt()
    paint.textSize = radius * if (spec.label.length > 2) .53f else .8f
    drawContext.canvas.nativeCanvas.drawText(spec.label, g.x, g.y - (paint.ascent() + paint.descent()) / 2f, paint)
}

private val LayoutSaver = Saver<Map<String, TouchPlacement>, String>(
    save = { TouchLayouts.encode(it) }, restore = { TouchLayouts.parse(it) },
)

@Composable
private fun BaseTouchEditorScreen(prefs: AndroidTouchPreferences, filesDir: File, onExit: () -> Unit) {
    var values by rememberSaveable(stateSaver = LayoutSaver) { mutableStateOf(prefs.touchLayouts()) }
    var savedText by rememberSaveable { mutableStateOf(TouchLayouts.encode(prefs.touchLayouts())) }
    var profileId by rememberSaveable { mutableStateOf(TouchProfile.WORLD.id) }
    val profile = TouchProfile.entries.first { it.id == profileId }
    val controls = remember(profile, values) { TouchLayouts.controlsFor(profile, values) }
    var selectedId by rememberSaveable { mutableStateOf("joystick") }
    val selected = controls.firstOrNull { it.id == selectedId } ?: controls.firstOrNull()
    var profileMenu by remember { mutableStateOf(false) }
    var controlMenu by remember { mutableStateOf(false) }
    var addMenu by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val dirty = TouchLayouts.encode(values) != savedText

    fun update(spec: TouchControlSpec, placement: TouchPlacement) {
        val key = TouchLayouts.key(profile, spec)
        values = if (placement == TouchLayouts.original(spec, profile) && !TouchLayouts.added(profile, spec)) values - key else values + (key to placement)
    }
    fun exit() { if (dirty) confirmExit = true else onExit() }
    fun save() {
        if (saving) return
        saving = true
        val snapshot = values
        scope.launch {
            try {
                withContext(Dispatchers.IO) { prefs.saveTouchLayouts(snapshot, filesDir) }
                savedText = TouchLayouts.encode(snapshot)
                onExit()
            } catch (failure: Exception) {
                error = failure.message ?: tr("No se pudo guardar. Vuelve a intentarlo.", "Could not save. Please try again.", "Não foi possível salvar. Tente novamente.")
            } finally { saving = false }
        }
    }
    BackHandler { if (!saving) exit() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val gameAspect = (maxWidth.value / maxHeight.value).coerceAtLeast(1f)
        Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { exit() }, enabled = !saving) { Text(tr("Volver", "Back", "Voltar")) }
                    Box {
                        OutlinedButton(onClick = { profileMenu = true }, enabled = !saving,
                            modifier = Modifier.testTag("profile-picker")) { Text(tr("Perfil: ${profile.title}", "Profile: ${profile.title}", "Perfil: ${profile.title}")) }
                        DropdownMenu(expanded = profileMenu, onDismissRequest = { profileMenu = false }) {
                            for (item in TouchProfile.entries) {
                                DropdownMenuItem(text = { Text(item.title) }, onClick = {
                                    profileId = item.id
                                    selectedId = TouchLayouts.controlsFor(item, values).firstOrNull()?.id.orEmpty()
                                    profileMenu = false
                                })
                            }
                        }
                    }
                }
                Text(profile.description, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val previewWidth = minOf(maxWidth, maxHeight * gameAspect)
                    ControlPreview(
                        prefs = prefs, profile = profile, values = values, selectedId = selected?.id, enabled = !saving,
                        keepAspect = prefs.keepAspect, opacity = prefs.touchOpacityPercent / 100f, appearance = prefs.touchAppearance,
                        onSelect = { selectedId = it }, onChange = { spec, value -> update(spec, value) },
                        modifier = Modifier.width(previewWidth).aspectRatio(gameAspect)
                            .clip(RoundedCornerShape(16.dp)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                    )
                }
                Text(if (controls.isEmpty()) tr("Este modo conserva el toque directo.", "This mode keeps direct touch.", "Este modo mantém o toque direto.")
                    else tr("Arrastrá un control para moverlo. También podés elegirlo en la lista.", "Drag a control to move it. You can also pick it from the list.", "Arraste um controle para movê-lo. Você também pode escolhê-lo na lista."),
                    style = MaterialTheme.typography.bodySmall)
                Text(tr("El juego cambia de perfil automáticamente.", "The game switches profiles automatically.", "O jogo muda de perfil automaticamente."), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
            }

            Surface(Modifier.width(224.dp).fillMaxHeight(), shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(tr("Personalizar controles", "Customize controls", "Personalizar controles"), style = MaterialTheme.typography.titleMedium)
                        if (profile != TouchProfile.MENU) Box {
                            val candidates = TouchLayouts.availableFor(profile).filter { !it.joystick &&
                                (it !in controls || !TouchLayouts.placement(values, profile, it).visible) }
                            OutlinedButton(onClick = { addMenu = true }, enabled = !saving && candidates.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth().testTag("add-control")) { Text(tr("Agregar botón", "Add button", "Adicionar botão")) }
                            DropdownMenu(expanded = addMenu, onDismissRequest = { addMenu = false }, modifier = Modifier.heightIn(max = 240.dp)) {
                                for (spec in candidates) DropdownMenuItem(text = { Text(spec.title) },
                                    modifier = Modifier.testTag("add-${spec.id}"), onClick = {
                                        val p = if (spec in controls) TouchLayouts.placement(values, profile, spec).copy(visible = true)
                                            else TouchPlacement(.5f, .5f)
                                        values = values + (TouchLayouts.key(profile, spec) to p)
                                        selectedId = spec.id; addMenu = false
                                    })
                            }
                        }
                        if (selected == null) {
                            Text(tr("Sin controles para editar en este perfil.", "No controls to edit in this profile.", "Nenhum controle para editar neste perfil."), style = MaterialTheme.typography.bodyMedium)
                        } else {
                            val placement = TouchLayouts.placement(values, profile, selected)
                            Box {
                                OutlinedButton(onClick = { controlMenu = true }, enabled = !saving,
                                    modifier = Modifier.fillMaxWidth().testTag("control-picker")) { Text(selected.title) }
                                DropdownMenu(expanded = controlMenu, onDismissRequest = { controlMenu = false },
                                    modifier = Modifier.heightIn(max = 240.dp)) {
                                    for (spec in controls) {
                                        val shown = TouchLayouts.placement(values, profile, spec).visible
                                        DropdownMenuItem(text = { Text(spec.title + if (shown) "" else tr(" · oculto", " · hidden", " · oculto")) }, onClick = {
                                            selectedId = spec.id
                                            controlMenu = false
                                        })
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(tr("Visible", "Visible", "Visível"), style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = placement.visible, onCheckedChange = { update(selected, placement.copy(visible = it)) },
                                    enabled = !saving, modifier = Modifier.testTag("control-visible").semantics {
                                        contentDescription = tr("Mostrar ${selected.title} en ${profile.title}", "Show ${selected.title} in ${profile.title}", "Mostrar ${selected.title} em ${profile.title}")
                                    })
                            }
                            Text(tr("Tamaño: ${(placement.scale * 100).roundToInt()} %", "Size: ${(placement.scale * 100).roundToInt()} %", "Tamanho: ${(placement.scale * 100).roundToInt()} %"), style = MaterialTheme.typography.bodyMedium)
                            Slider(value = placement.scale, onValueChange = { update(selected, placement.copy(scale = it)) },
                                valueRange = .5f..2f, steps = 29, enabled = !saving,
                                modifier = Modifier.testTag("control-size").semantics { contentDescription = tr("Tamaño de ${selected.title}", "Size of ${selected.title}", "Tamanho de ${selected.title}") })
                            Text("Horizontal: ${(placement.x * 100).roundToInt()} %", style = MaterialTheme.typography.labelMedium)
                            Slider(value = placement.x, onValueChange = { update(selected, placement.copy(x = it)) },
                                valueRange = 0f..1f, enabled = !saving,
                                modifier = Modifier.testTag("control-x").semantics { contentDescription = tr("Posición horizontal de ${selected.title}", "Horizontal position of ${selected.title}", "Posição horizontal de ${selected.title}") })
                            Text("Vertical: ${(placement.y * 100).roundToInt()} %", style = MaterialTheme.typography.labelMedium)
                            Slider(value = placement.y, onValueChange = { update(selected, placement.copy(y = it)) },
                                valueRange = 0f..1f, enabled = !saving,
                                modifier = Modifier.testTag("control-y").semantics { contentDescription = tr("Posición vertical de ${selected.title}", "Vertical position of ${selected.title}", "Posição vertical de ${selected.title}") })
                            TextButton(onClick = { update(selected, TouchLayouts.original(selected, profile)) }, enabled = !saving) {
                                Text(tr("Restablecer este control", "Reset this control", "Restaurar este controle"))
                            }
                            if (TouchLayouts.added(profile, selected)) TextButton(onClick = {
                                values = values - TouchLayouts.key(profile, selected)
                                selectedId = TouchLayouts.controlsFor(profile, values).firstOrNull()?.id.orEmpty()
                            }, enabled = !saving, modifier = Modifier.testTag("remove-added-control")) { Text(tr("Quitar de este perfil", "Remove from this profile", "Remover deste perfil")) }
                            OutlinedButton(onClick = { confirmReset = true }, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                                Text(tr("Restablecer perfil", "Reset profile", "Restaurar perfil"))
                            }
                        }
                    }
                    Button(onClick = { save() }, enabled = !saving, modifier = Modifier.fillMaxWidth().testTag("save-exit")) {
                        Text(if (saving) tr("Guardando…", "Saving…", "Salvando…") else tr("Guardar y salir", "Save and exit", "Salvar e sair"))
                    }
                }
            }
        }
    }
    }
    if (confirmReset) AlertDialog(onDismissRequest = { confirmReset = false },
        title = { Text(tr("Restablecer ${profile.title}", "Reset ${profile.title}", "Restaurar ${profile.title}")) },
        text = { Text(tr("Se recuperarán las posiciones, tamaños y visibilidad originales de este perfil. Se quitarán los botones agregados a este perfil. Los otros perfiles se conservan. Pulsa Guardar y salir para aplicar los cambios.", "The original positions, sizes and visibility of this profile will be restored. Buttons added to this profile will be removed. Other profiles are kept. Press Save and exit to apply the changes.", "As posições, tamanhos e visibilidade originais deste perfil serão recuperados. Os botões adicionados a este perfil serão removidos. Os outros perfis são mantidos. Pressione Salvar e sair para aplicar as alterações.")) },
        confirmButton = { TextButton(onClick = { values = TouchLayouts.resetProfile(values, profile); confirmReset = false }) { Text(tr("Restablecer", "Reset", "Restaurar")) } },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(tr("Cancelar", "Cancel", "Cancelar")) } })
    if (confirmExit) AlertDialog(onDismissRequest = { confirmExit = false },
        title = { Text(tr("¿Salir sin guardar?", "Exit without saving?", "Sair sem salvar?")) }, text = { Text(tr("Hay cambios en los controles que todavía no guardaste.", "There are changes to the controls that you haven't saved yet.", "Há alterações nos controles que você ainda não salvou.")) },
        confirmButton = { TextButton(onClick = { confirmExit = false; onExit() }) { Text(tr("Descartar y salir", "Discard and exit", "Descartar e sair")) } },
        dismissButton = { TextButton(onClick = { confirmExit = false }) { Text(tr("Seguir editando", "Keep editing", "Continuar editando")) } })
    error?.let { message -> AlertDialog(onDismissRequest = { error = null }, title = { Text(tr("No se pudo guardar", "Could not save", "Não foi possível salvar")) },
        text = { Text(message) }, confirmButton = { TextButton(onClick = { error = null }) { Text(tr("Aceptar", "OK", "OK")) } }) }
}

@Composable
private fun ControlPreview(
    prefs: AndroidTouchPreferences, profile: TouchProfile, values: Map<String, TouchPlacement>, selectedId: String?, enabled: Boolean,
    keepAspect: Boolean, opacity: Float, appearance: TouchAppearance, onSelect: (String) -> Unit,
    onChange: (TouchControlSpec, TouchPlacement) -> Unit, modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val images = controlImages(context, prefs, appearance, profile)
    val specs = remember(profile, values) { TouchLayouts.controlsFor(profile, values) }
    val currentSpecs by rememberUpdatedState(specs)
    val currentValues by rememberUpdatedState(values)
    val currentSelection by rememberUpdatedState(selectedId)
    val select by rememberUpdatedState(onSelect)
    val update by rememberUpdatedState(onChange)
    val touchRadius = with(LocalDensity.current) { 20.dp.toPx() }
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = android.graphics.Typeface.DEFAULT_BOLD } }

    fun pick(point: Offset, width: Float, height: Float): TouchControlSpec? = currentSpecs
        .filter { TouchLayouts.placement(currentValues, profile, it).visible || it.id == currentSelection }
        .map { spec ->
            val g = TouchLayouts.geometry(spec, TouchLayouts.placement(currentValues, profile, spec), width, height, keepAspect, TouchLayouts.added(profile, spec))
            val dx = kotlin.math.abs(point.x - g.x)
            val dy = kotlin.math.abs(point.y - g.y)
            val inside = if (spec.asset != null && !spec.joystick)
                dx <= maxOf(touchRadius, g.halfWidth) && dy <= maxOf(touchRadius, g.radius)
            else hypot(dx, dy) <= maxOf(touchRadius, g.radius)
            Triple(spec, hypot(dx, dy), inside)
        }.filter { it.third }.minByOrNull { it.second }?.first

    Canvas(modifier.testTag("control-preview").semantics { contentDescription = tr("Vista previa de ${profile.title}; arrastra para mover los controles", "Preview of ${profile.title}; drag to move the controls", "Pré-visualização de ${profile.title}; arraste para mover os controles") }
        .pointerInput(profile, keepAspect, enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures { point -> pick(point, size.width.toFloat(), size.height.toFloat())?.let { select(it.id) } }
        }.pointerInput(profile, keepAspect, enabled) {
            if (!enabled) return@pointerInput
            // Keep the in-flight position inside the gesture. Several motion events can arrive
            // before Compose recomposes; reading the last rendered value would lose their deltas.
            var dragging: TouchControlSpec? = null
            var dragPlacement: TouchPlacement? = null
            detectDragGestures(onDragStart = { point ->
                dragging = pick(point, size.width.toFloat(), size.height.toFloat())
                dragging?.let {
                    dragPlacement = TouchLayouts.placement(currentValues, profile, it)
                    select(it.id)
                }
            }, onDragEnd = { dragging = null; dragPlacement = null },
                onDragCancel = { dragging = null; dragPlacement = null }) { change, amount ->
                dragging?.let { spec ->
                    change.consume()
                    val p = dragPlacement ?: TouchLayouts.placement(currentValues, profile, spec)
                    val next = TouchLayouts.moved(spec, p, amount.x, amount.y, size.width.toFloat(), size.height.toFloat(), keepAspect, TouchLayouts.added(profile, spec))
                    dragPlacement = next
                    update(spec, next)
                }
            }
        }) {
        drawRect(Color(0xFF131B25))
        val viewport = TouchLayouts.viewport(size.width, size.height, keepAspect)
        if (keepAspect) {
            drawRect(Color(0xFF090C12))
            drawRect(Color(0xFF131B25), Offset(viewport[0] * size.width, viewport[1] * size.height),
                Size(viewport[2] * size.width, viewport[3] * size.height))
        }
        for (i in 1..9) {
            drawLine(Color.White.copy(alpha = .035f), Offset(size.width * i / 10f, 0f), Offset(size.width * i / 10f, size.height))
        }
        for (i in 1..5) drawLine(Color.White.copy(alpha = .035f), Offset(0f,size.height * i / 6f), Offset(size.width,size.height * i / 6f))
        for (spec in specs) {
            val p = TouchLayouts.placement(values, profile, spec)
            val selected = spec.id == selectedId
            if (!p.visible && !selected) continue
            val g = TouchLayouts.geometry(spec, p, size.width, size.height, keepAspect, TouchLayouts.added(profile, spec))
            val center = Offset(g.x,g.y)
            val alpha = if (!p.visible) .18f else if (spec.joystick || spec.asset == null && images["custom/"+spec.id] == null) 1f else opacity
            fun sprite(name: String, half: Float) {
                images[name]?.let { bitmap ->
                    drawImage(bitmap, dstOffset = IntOffset((g.x-half).roundToInt(),(g.y-half).roundToInt()),
                        dstSize = IntSize((half*2).roundToInt().coerceAtLeast(1),(half*2).roundToInt().coerceAtLeast(1)),
                        alpha = alpha, filterQuality = FilterQuality.None)
                }
            }
            if(spec.joystick) { sprite("joystick-base.png",g.radius*1.05f);sprite("joystick-knob.png",g.radius*.88f) }
            else drawControl(spec,g,appearance,images,alpha,paint)
            if (selected) drawCircle(Color(0xFF63E0CA),g.radius + 3.dp.toPx(),center,style=Stroke(2.dp.toPx()))
            if (!p.visible) drawLine(Color(0xFF63E0CA),center-Offset(g.radius,g.radius),center+Offset(g.radius,g.radius),2.dp.toPx())
        }
    }
}
