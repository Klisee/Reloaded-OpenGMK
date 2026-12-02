package com.klisee.reloaded.gmk

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Entrada del mando para la interfaz del launcher (no la del juego).
 *
 * La actividad le pasa todos los eventos antes que a Compose. Aquí se hacen tres cosas:
 * 1. Se guarda el estado del mando (botones, sticks, gatillos) para dibujarlo en vivo.
 * 2. Si una pantalla está esperando un botón ([capture]), se lo entregamos y no llega a la interfaz.
 * 3. Si no, se traduce a lo que la interfaz entiende: A confirma y B vuelve atrás. Compose solo
 *    reconoce Intro y el centro de la cruceta como «pulsar», así que A no hacía nada.
 *    La cruceta y el stick izquierdo ya mueven el foco por sí solos (Android los convierte en flechas).
 */
object PadInput {
    var snapshot by mutableStateOf(PadSnapshot())
        private set

    /** Se activa en cuanto llega cualquier evento de un mando, para mostrar el foco solo entonces. */
    var padActive by mutableStateOf(false)
        private set

    /** Mientras no sea nulo, el siguiente botón del mando va aquí en vez de a la interfaz. */
    @Volatile
    var capture: ((Int) -> Unit)? = null

    private val padKeys = setOf(96, 97, 99, 100, 102, 103, 104, 105, 106, 107, 108, 109, 19, 20, 21, 22, 23)

    private fun isPadEvent(event: KeyEvent): Boolean {
        val fromPad = event.source and (InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_JOYSTICK) != 0
        return fromPad || KeyEvent.isGamepadButton(event.keyCode)
    }

    /** Devuelve verdadero si el evento ya está atendido. [send] lo entrega a la jerarquía de vistas. */
    fun dispatchKey(event: KeyEvent, send: (KeyEvent) -> Boolean): Boolean {
        if (!isPadEvent(event)) {
            // El teclado o la pantalla vuelven a mostrar la interfaz normal.
            if (event.action == KeyEvent.ACTION_DOWN && event.source and InputDevice.SOURCE_DPAD == 0) padActive = false
            return send(event)
        }
        val code = event.keyCode
        val down = event.action == KeyEvent.ACTION_DOWN
        if (code in padKeys) {
            snapshot = snapshot.copy(pressed = if (down) snapshot.pressed + code else snapshot.pressed - code)
        }
        padActive = true

        val capturing = capture
        if (capturing != null) {
            if (down && event.repeatCount == 0 && code in padKeys && code != 23) {
                // Con el stick fuera de su zona muerta las «flechas» son el stick, no la cruceta.
                val dpad = code in 19..22
                val stickMoved = kotlin.math.abs(snapshot.leftX) > 0.3f || kotlin.math.abs(snapshot.leftY) > 0.3f
                if (!(dpad && stickMoved)) capturing(code)
            }
            return true
        }

        val mapped = when (code) {
            KeyEvent.KEYCODE_BUTTON_A -> KeyEvent.KEYCODE_DPAD_CENTER
            KeyEvent.KEYCODE_BUTTON_B -> KeyEvent.KEYCODE_BACK
            else -> return send(event)
        }
        return send(
            KeyEvent(
                event.downTime, event.eventTime, event.action, mapped, event.repeatCount, event.metaState,
                event.deviceId, event.scanCode, event.flags, InputDevice.SOURCE_KEYBOARD,
            ),
        )
    }

    /** Actualiza sticks y gatillos. No consume el evento: Android sigue usándolo para mover el foco. */
    fun dispatchMotion(event: MotionEvent) {
        if (event.source and InputDevice.SOURCE_JOYSTICK != InputDevice.SOURCE_JOYSTICK || event.actionMasked != MotionEvent.ACTION_MOVE) return
        fun axis(a: Int) = event.getAxisValue(a)
        val hatX = axis(MotionEvent.AXIS_HAT_X)
        val hatY = axis(MotionEvent.AXIS_HAT_Y)
        var pressed = snapshot.pressed - setOf(19, 20, 21, 22)
        if (hatX < -0.5f) pressed = pressed + 21
        if (hatX > 0.5f) pressed = pressed + 22
        if (hatY < -0.5f) pressed = pressed + 19
        if (hatY > 0.5f) pressed = pressed + 20
        val capturing = capture
        if (capturing != null) {
            val fresh = pressed - snapshot.pressed
            fresh.firstOrNull { it in 19..22 }?.let(capturing)
        }
        snapshot = snapshot.copy(
            pressed = pressed,
            leftX = axis(MotionEvent.AXIS_X),
            leftY = axis(MotionEvent.AXIS_Y),
            rightX = axis(MotionEvent.AXIS_Z),
            rightY = axis(MotionEvent.AXIS_RZ),
            leftTrigger = maxOf(axis(MotionEvent.AXIS_LTRIGGER), axis(MotionEvent.AXIS_BRAKE)),
            rightTrigger = maxOf(axis(MotionEvent.AXIS_RTRIGGER), axis(MotionEvent.AXIS_GAS)),
        )
        padActive = true
    }
}
