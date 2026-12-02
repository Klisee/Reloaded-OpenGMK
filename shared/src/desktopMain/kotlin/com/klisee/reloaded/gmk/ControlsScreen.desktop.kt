package com.klisee.reloaded.gmk

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Códigos vk de Windows/Game Maker que usa el motor para las teclas del juego. */
private val keyOptions = listOf(
    "A" to 65, "B" to 66, "C" to 67, "D" to 68, "E" to 69, "F" to 70, "G" to 71,
    "H" to 72, "I" to 73, "J" to 74, "K" to 75, "L" to 76, "M" to 77, "N" to 78,
    "O" to 79, "P" to 80, "Q" to 81, "R" to 82, "S" to 83, "T" to 84, "U" to 85,
    "V" to 86, "W" to 87, "X" to 88, "Y" to 89, "Z" to 90,
    tr("Espacio", "Space", "Espaço") to 32, "Enter" to 13, "Esc" to 27, "Tab" to 9, tr("Retroceso", "Backspace", "Backspace") to 8,
    tr("Flecha arriba", "Up arrow", "Seta para cima") to 38, tr("Flecha abajo", "Down arrow", "Seta para baixo") to 40, tr("Flecha izquierda", "Left arrow", "Seta para a esquerda") to 37, tr("Flecha derecha", "Right arrow", "Seta para a direita") to 39,
    tr("Mayús izq.", "Left Shift", "Shift esq.") to 16, tr("Ctrl izq.", "Left Ctrl", "Ctrl esq.") to 17, tr("Alt izq.", "Left Alt", "Alt esq.") to 18,
    "0" to 48, "1" to 49, "2" to 50, "3" to 51, "4" to 52,
    "5" to 53, "6" to 54, "7" to 55, "8" to 56, "9" to 57,
)

private fun keyLabel(code: Int): String =
    keyOptions.firstOrNull { it.second == code }?.first ?: tr("Código $code", "Code $code", "Código $code")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun ControlsScreen(settings: SettingsStore, pads: List<String>, onBack: () -> Unit) {
    var bindings by remember { mutableStateOf(settings.controlBindings) }
    var stick by remember { mutableStateOf(settings.stickEnabled) }
    var editing by remember { mutableStateOf<ControlAction?>(null) }
    var editedCode by remember { mutableStateOf<Int?>(null) }

    fun store(newBindings: Map<ControlAction, Int>, newStick: Boolean) {
        bindings = newBindings
        stick = newStick
        settings.controlBindings = newBindings
        settings.stickEnabled = newStick
        settings.writeControls(newBindings, newStick, pads.isNotEmpty())
    }

    editing?.let { action ->
        val current = editedCode ?: bindings[action] ?: action.engineKeyCode
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(tr("Asignar tecla para ${action.hint}", "Assign key for ${action.hint}", "Atribuir tecla para ${action.hint}")) },
            text = {
                Column(
                    Modifier.height(380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    keyOptions.forEach { (label, code) ->
                        Surface(
                            onClick = { editedCode = code },
                            color = if (code == current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                if (code == current) {
                                    Text(
                                        tr("Actual", "Current", "Atual"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val chosen = editedCode ?: current
                        store(bindings + (action to chosen), stick)
                        editedCode = null
                        editing = null
                    },
                ) { Text(tr("Asignar", "Assign", "Atribuir")) }
            },
            dismissButton = { TextButton(onClick = { editing = null; editedCode = null }) { Text(tr("Cancelar", "Cancel", "Cancelar")) } },
        )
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
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                tr("Elige la tecla que quieres para cada acción del juego. Se guarda en la carpeta del juego y se aplica al abrirlo.", "Choose the key you want for each game action. It's saved in the game's folder and applied when you open it.", "Escolha a tecla que você quer para cada ação do jogo. Ela é salva na pasta do jogo e aplicada ao abri-lo."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            ControlsDesktopSection(tr("Acciones", "Actions", "Ações")) {
                ControlAction.entries.groupBy { it.group }.forEach { (group, actions) ->
                    Text(
                        group,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 6.dp),
                    )
                    actions.forEach { action ->
                        val code = bindings[action] ?: action.engineKeyCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    editedCode = null
                                    editing = action
                                }
                                .padding(horizontal = 20.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    action.hint,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    tr("Se juega con ${keyLabel(code)}", "Played with ${keyLabel(code)}", "Joga-se com ${keyLabel(code)}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ) {
                                Text(
                                    keyLabel(code),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            ControlsDesktopSection(tr("Movimiento", "Movement", "Movimento")) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Mover con el mando", "Move with the controller", "Mover com o controle"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr("En escritorio el motor ya lee los mandos conectados", "On desktop the engine already reads connected controllers", "No desktop o motor já lê os controles conectados"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = stick, onCheckedChange = { store(bindings, it) })
                }
            }

            Button(
                onClick = { store(emptyMap(), true) },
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
    }
}

@Composable
private fun ControlsDesktopSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}
