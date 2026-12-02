package com.klisee.reloaded.gmk

import android.content.Context
import android.hardware.input.InputManager
import android.view.HapticFeedbackConstants
import android.view.InputDevice
import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun actionFor(bindings: Map<ControlAction, Int>, code: Int): ControlAction? =
    ControlAction.entries.firstOrNull { (bindings[it] ?: it.defaultCode) == code }

/** Color del botón en el mando, para reconocerlo de un vistazo en la lista. */
private fun padColor(code: Int): Color? = when (code) {
    PadButton.A -> Color(0xFF6BBF59)
    PadButton.B -> Color(0xFFE0524A)
    PadButton.X -> Color(0xFF4A90E2)
    PadButton.Y -> Color(0xFFF2C94C)
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun ControlsScreen(settings: SettingsStore, pads: List<String>, onBack: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    var bindings by remember { mutableStateOf(settings.controlBindings) }
    var stick by remember { mutableStateOf(settings.stickEnabled) }
    var capturing by remember { mutableStateOf<ControlAction?>(null) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var currentPads by remember { mutableStateOf(pads) }
    val snapshot = PadInput.snapshot

    fun store(newBindings: Map<ControlAction, Int>, newStick: Boolean) {
        bindings = newBindings
        stick = newStick
        settings.controlBindings = newBindings
        settings.stickEnabled = newStick
        settings.writeControls(newBindings, newStick, currentPads.isNotEmpty())
    }

    /** Asigna un botón a una acción; si otra acción ya lo tenía, se intercambian para no dejar ninguna sin botón. */
    fun assign(action: ControlAction, code: Int) {
        val previous = bindings[action] ?: action.defaultCode
        val other = actionFor(bindings, code)?.takeIf { it != action }
        var next = bindings + (action to code)
        if (other != null) next = next + (other to previous)
        store(next, stick)
        selected = code
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        capturing = null
    }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.INPUT_SERVICE) as InputManager
        val listener = object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) { currentPads = connectedPads(context) }
            override fun onInputDeviceRemoved(deviceId: Int) { currentPads = connectedPads(context) }
            override fun onInputDeviceChanged(deviceId: Int) { currentPads = connectedPads(context) }
        }
        manager.registerInputDeviceListener(listener, null)
        currentPads = connectedPads(context)
        onDispose { manager.unregisterInputDeviceListener(listener) }
    }

    // Mientras se espera un botón, la actividad se lo entrega a esta pantalla en vez de a la interfaz.
    DisposableEffect(capturing) {
        val action = capturing
        PadInput.capture = if (action == null) null else { code -> assign(action, code) }
        onDispose { PadInput.capture = null }
    }
    // Por si el mando no responde: la espera se cancela sola para no dejar la pantalla atrapada.
    LaunchedEffect(capturing) {
        if (capturing != null) {
            delay(10_000)
            capturing = null
        }
    }
    // Si el último botón pulsado lleva a una acción, se marca en el dibujo.
    LaunchedEffect(snapshot.pressed) {
        snapshot.pressed.firstOrNull { it != 23 }?.let { if (capturing == null) selected = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Controles", "Controls", "Controles")) },
                navigationIcon = { ReloadedBackButton(onBack) },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GamepadView(
                        snapshot = snapshot,
                        connected = currentPads.isNotEmpty(),
                        highlight = setOfNotNull(selected, capturing?.let { bindings[it] ?: it.defaultCode }),
                        onTapButton = { code ->
                            val action = capturing
                            if (action != null) assign(action, code) else selected = code
                        },
                    )
                    val sel = selected
                    val owner = sel?.let { actionFor(bindings, it) }
                    Text(
                        when {
                            capturing != null -> tr("Pulsa el botón del mando para «${capturing!!.hint}», o tócalo en el dibujo.", "Press the controller button for “${capturing!!.hint}”, or tap it on the drawing.", "Pressione o botão do controle para «${capturing!!.hint}», ou toque nele no desenho.")
                            sel != null && owner != null -> "${buttonName(sel)} → ${owner.hint} (${tr("tecla", "key", "tecla")} ${owner.key})"
                            sel != null -> "${buttonName(sel)} → ${tr("sin asignar", "unassigned", "não atribuído")}"
                            currentPads.isEmpty() -> tr("Conecta un mando: se moverá aquí a la vez que el real.", "Connect a controller: it will move here along with the real one.", "Conecte um controle: ele vai se mover aqui junto com o real.")
                            else -> tr("Pulsa cualquier botón para ver a qué acción va.", "Press any button to see which action it triggers.", "Pressione qualquer botão para ver a qual ação ele vai.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        if (currentPads.isEmpty()) tr("Sin mando conectado", "No controller connected", "Nenhum controle conectado") else currentPads.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (currentPads.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                tr("Toca una acción y pulsa el botón que quieras. Con el mando: muévete con la cruceta o el stick, A elige y B vuelve.", "Tap an action and press the button you want. With a controller: move with the D-pad or stick, A selects and B goes back.", "Toque em uma ação e pressione o botão que quiser. Com o controle: mova com o direcional ou o analógico, A seleciona e B volta."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            ControlsSection(tr("Botones", "Buttons", "Botões")) {
                ControlAction.entries.groupBy { it.group }.forEach { (group, actions) ->
                    Text(
                        group,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, top = 10.dp, bottom = 4.dp),
                    )
                    actions.forEach { action ->
                        val code = bindings[action] ?: action.defaultCode
                        ControlRow(
                            action = action,
                            code = code,
                            waiting = capturing == action,
                            pressed = code in snapshot.pressed,
                            onClick = { capturing = if (capturing == action) null else action },
                        )
                    }
                }
            }

            ControlsSection(tr("Movimiento", "Movement", "Movimento")) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { store(bindings, !stick) }.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Mover con el stick", "Move with the stick", "Mover com o direcional analógico"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr("El stick izquierdo mueve al personaje", "The left stick moves the character", "O direcional analógico esquerdo move o personagem"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = stick, onCheckedChange = { store(bindings, it) })
                }
            }

            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { store(emptyMap(), true); selected = null },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Restaurar los valores por defecto", "Restore default values", "Restaurar os valores padrão"))
                }
                Text(
                    tr("Los cambios se aplican la próxima vez que abras el juego.", "Changes apply the next time you open the game.", "As alterações são aplicadas na próxima vez que você abrir o jogo."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ControlRow(action: ControlAction, code: Int, waiting: Boolean, pressed: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val tint = padColor(code)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    waiting -> scheme.primaryContainer.copy(alpha = 0.55f)
                    pressed -> scheme.tertiaryContainer.copy(alpha = 0.6f)
                    else -> Color.Transparent
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = RoundedCornerShape(10.dp), color = scheme.surfaceContainerHighest, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(action.key.take(3), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(action.hint, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                if (waiting) tr("Pulsa un botón del mando…", "Press a controller button…", "Pressione um botão do controle…")
                else tr("Tecla ${action.key}", "Key ${action.key}", "Tecla ${action.key}"),
                style = MaterialTheme.typography.bodySmall,
                color = if (waiting) scheme.primary else scheme.onSurfaceVariant,
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = (tint ?: scheme.surfaceContainerHighest).copy(alpha = if (tint != null) 0.28f else 1f),
            border = tint?.let { BorderStroke(1.5.dp, it) },
        ) {
            Text(
                buttonName(code),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun ControlsSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 20.dp, bottom = 6.dp),
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            Column { content() }
        }
    }
}

private fun connectedPads(context: Context): List<String> {
    val manager = context.getSystemService(Context.INPUT_SERVICE) as InputManager
    val names = mutableListOf<String>()
    for (id in manager.inputDeviceIds) {
        val device = manager.getInputDevice(id) ?: continue
        val gamepad = device.sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD
        val joystick = device.sources and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
        if (!device.isVirtual && (gamepad || joystick)) names.add(device.name)
    }
    return names
}
