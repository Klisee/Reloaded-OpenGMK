package com.klisee.reloaded.gmk.update

import com.klisee.reloaded.gmk.tr

/** En qué punto está la comprobación o la descarga de una actualización. */
sealed interface UpdateState {
    data object Idle : UpdateState

    data object Checking : UpdateState

    data class UpToDate(val checkedAt: Long) : UpdateState

    data class Available(val release: GitHubRelease) : UpdateState

    data class Downloading(val release: GitHubRelease, val percent: Int) : UpdateState

    /** Ya está en disco y verificado; [installing] mientras el sistema abre el instalador. */
    data class Ready(val release: GitHubRelease, val path: String, val installing: Boolean = false) : UpdateState

    data class Failed(val reason: UpdateFailure, val release: GitHubRelease? = null) : UpdateState
}

/** Qué falló, para poder decírselo al usuario sin enseñar la traza. */
enum class UpdateFailure {
    Check,
    NoAsset,
    Download,
    Digest,
    Install,
}

/** Lo que se le enseña al usuario cuando algo falla. */
fun UpdateFailure.message(): String = when (this) {
    UpdateFailure.Check -> tr("No pude consultar GitHub. Revisa tu conexión.", "Couldn't reach GitHub. Check your connection.", "Não consegui consultar o GitHub. Verifique sua conexão.")
    UpdateFailure.NoAsset -> tr("La versión nueva no trae un instalador para este dispositivo.", "The new version doesn't include an installer for this device.", "A nova versão não traz um instalador para este dispositivo.")
    UpdateFailure.Download -> tr("La descarga se cortó o el servidor no respondió.", "The download was interrupted or the server didn't respond.", "O download foi interrompido ou o servidor não respondeu.")
    UpdateFailure.Digest -> tr("El archivo descargado no coincide con el que publicó GitHub. Se borró por seguridad.", "The downloaded file doesn't match the one published on GitHub. It was deleted for security.", "O arquivo baixado não corresponde ao publicado no GitHub. Ele foi apagado por segurança.")
    UpdateFailure.Install -> tr("No pude abrir el instalador del sistema.", "Couldn't open the system installer.", "Não consegui abrir o instalador do sistema.")
}

/**
 * Ajustes del actualizador. Se guardan aparte del resto para no mezclar con `SettingsStore`,
 * que es común a todas las plataformas y ya es bastante grande.
 */
interface UpdateSettings {
    /** Comprobar sola al arrancar (como mucho una vez por hora). */
    var autoCheck: Boolean

    /** Canal: `stable` o `beta`. */
    var channel: String

    /** Última comprobación que terminó bien, en milisegundos. */
    var lastCheckAt: Long

    /** Último intento, para no machacar la API si falla. */
    var lastAttemptAt: Long

    /** Las releases ya consultadas, en JSON, para enseñar el historial sin red. */
    var cachedReleasesJson: String
}

/** Cada cuánto se vuelve a mirar GitHub por iniciativa propia. */
const val UPDATE_CHECK_INTERVAL_MS: Long = 60 * 60 * 1_000L

/** Dice si toca comprobar sin que el usuario lo pida. */
fun updateCheckIsDue(lastAttemptAt: Long, now: Long): Boolean =
    lastAttemptAt !in 1..now || now - lastAttemptAt >= UPDATE_CHECK_INTERVAL_MS

/** Reloj en milisegundos; cada plataforma lo resolvió a su manera. */
expect fun nowMillis(): Long
