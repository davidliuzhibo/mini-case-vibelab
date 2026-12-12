package com.vrgames.minicase.game

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vrgames.minicase.core.Cases
import com.vrgames.minicase.core.Casebook
import com.vrgames.minicase.core.Clue
import com.vrgames.minicase.core.Investigation

/**
 * State shared by the stage and both windows (one process). [book] holds the rules; the Compose
 * fields mirror what the panels and windows show and change only on events, never per frame.
 */
object Game {
    private const val PREFS = "mini_case"
    private const val TAG = "CaseGame"

    /** Guards [book]: gestures, the frame callback and window buttons all touch it. */
    val lock = Any()
    var book = Casebook(); private set
    private var prefs: android.content.SharedPreferences? = null

    val inv: Investigation get() = book.current
    var caseId by mutableStateOf(book.current.case.id); private set
    /** Bumps when the scene must rebuild (another case, a restart). */
    var sceneVersion by mutableIntStateOf(0); private set
    /** Bumps whenever the investigation changes (a clue, a question, a link, a verdict). */
    var version by mutableIntStateOf(0); private set

    var showTitle by mutableStateOf(true)
    /** The case card (who, where, what happened) has been put away; it comes back with each case. */
    var caseCardDismissed by mutableStateOf(false)
    var menuOpen by mutableStateOf(false)
    /** The 案情板 stands open behind the scene (it takes the place of the case card and the talk). */
    var boardOpen by mutableStateOf(false)
    /**
     * The windows on screen (卷宗, 人物档案, 证物柜). Several may be up at once, each beside the table
     * (contest round 2026-11-15); never one twice: opening a window that is already open starts a second copy.
     */
    var openWindows by mutableStateOf<Set<String>>(emptySet()); private set
    /** The first window up, or null (kept for the older call sites). */
    val window: String? get() = openWindows.firstOrNull()
    fun isOpen(id: String) = id in openWindows
    private val windowCopies = HashMap<String, Any>()
    /** Closes a window (set by the stage; the windows' 关闭 buttons call it). */
    var closeWindow: (String) -> Unit = {}

    /** The window [id] opens (from the stage), or a [copy] of it comes on screen. */
    fun windowShown(id: String, copy: Any? = null) {
        if (copy != null) windowCopies[id] = copy
        openWindows = openWindows + id
    }

    /** The window [id] is gone: closed from the stage, or the system took this [copy] down. */
    fun windowGone(id: String, copy: Any? = null) {
        if (copy != null && windowCopies[id] != null && windowCopies[id] !== copy) return
        windowCopies.remove(id)
        openWindows = openWindows - id
    }

    /** The prop shown large in the 证物柜 window. */
    var cabinetPick by mutableStateOf<String?>(null)

    var talkingTo by mutableStateOf<String?>(null)
    /** The answer just given in the scene's question panel. */
    var lastAnswer by mutableStateOf<String?>(null)
    /** Clues just found, shown for a moment over the scene ("新线索"). */
    var toast by mutableStateOf<List<Clue>>(emptyList()); private set
    var toastVersion by mutableIntStateOf(0); private set
    /** A short line over the scene after something that did not work ("先打开…"), or while loading. */
    var note by mutableStateOf<String?>(null)
    /** The current hint: what to look at, ask or link. */
    var hint by mutableStateOf<Investigation.Hint?>(null); private set
    /** The last verdict on the board, until the next try. */
    var verdict by mutableStateOf<Investigation.Verdict?>(null)
    /** Clues selected on the board for linking (at most two). */
    var picked by mutableStateOf<List<String>>(emptyList())
    var linkResult by mutableStateOf<String?>(null)
    /** The table top's height above the floor (meters); the player can raise or lower it. */
    var tableHeight by mutableStateOf(DEFAULT_TABLE_HEIGHT)
    var musicOn by mutableStateOf(true); private set
    /** The first-time "pinch a figurine / pick something up" label, until the player has done it once. */
    var coached by mutableStateOf(false); private set

    var sound: com.vrgames.minicase.render.Sound? = null
    var music: com.vrgames.minicase.render.Music? = null
    /** Debug only (AutoPilot): table pose override "x,y,z,yaw,scale" to frame it for the emulator camera. */
    var debugView by mutableStateOf<String?>(null)
    /** Bumped to measure the eye height and place the table again (debug hook "replace"). */
    var placeRequest by mutableStateOf(0)
    /** Debug only: the head reads all zeros this many seconds into a placement, as a device can right after start. */
    var debugZeroHeadS = 0.0
    /** Debug only (AutoPilot): a window to open ("board" or "file"), cleared once opened. */
    var debugOpen by mutableStateOf<String?>(null)

    fun init(context: Context) {
        appContext = context.applicationContext
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        val saved = Cases.all.mapNotNull { c -> p.getString(KEY_CASE + c.id, null)?.let { c.id to it } }.toMap()
        synchronized(lock) { book = Casebook(saved) }
        // v0.9: the old saved absolute height is no longer read (it carried a height from another session, another
        // tracking origin); only the player's own 升高/降低 adjustment is kept.
        tableAdjust = p.getFloat(KEY_ADJUST, 0f)
        musicOn = p.getBoolean(KEY_MUSIC, true)
        coached = p.getBoolean(KEY_COACHED, false)
        refresh(rebuild = true)
        AutoPilot.register(context)
    }

    fun start() {
        showTitle = false
    }

    fun select(id: String) {
        val ok = synchronized(lock) { book.load(id) }
        if (!ok) return
        showTitle = false
        caseCardDismissed = false
        resetUi()
        refresh(rebuild = true)
    }

    fun restartCase() {
        synchronized(lock) { book.restart(inv.case.id) }
        resetUi()
        save()
        refresh(rebuild = true)
    }

    fun nextCase() {
        val next = synchronized(lock) { book.next() } ?: return
        // The board would show the new case over its scene: let the case card on the table start it.
        boardOpen = false
        select(next.id)
    }

    private fun resetUi() {
        talkingTo = null
        lastAnswer = null
        hint = null
        verdict = null
        picked = emptyList()
        linkResult = null
        toast = emptyList()
        note = null
    }

    /** The scene handled a prop (opened, lifted, examined; [sawHidden]: its hidden side was turned to view). */
    fun handled(propId: String, sawHidden: Boolean = false): List<Clue> {
        val got = synchronized(lock) { inv.handle(propId, sawHidden) }
        caseCardDismissed = true
        coach()
        if ((hint as? Investigation.Hint.Look)?.prop?.id == propId && got.isNotEmpty()) hint = null
        found(got)
        return got
    }

    fun talk(personId: String?) {
        stopSpeaking()
        talkingTo = personId
        lastAnswer = null
        caseCardDismissed = true
        // Talk and the board share the place behind the scene.
        if (personId != null) boardOpen = false
        if (personId != null) coach()
    }

    /** The question whose answer is on show (its recording: narration/<id>.ogg). */
    var lastQuestion by mutableStateOf<String?>(null); private set
    /** The recording now playing, or null. */
    var speaking by mutableStateOf<String?>(null); private set
    private var narrator: android.media.MediaPlayer? = null
    private var appContext: android.content.Context? = null

    /** Plays a character's recorded line; the music dips under it. */
    /** Spatial voices (set by the stage), and where a person's figurine is on the table. */
    var voice: com.vrgames.minicase.render.Voice? = null
    var figureAt: (String) -> com.vrgames.minicase.core.Vec3? = { null }

    fun speak(id: String) {
        stopSpeaking()
        // Heard from the speaker's own figurine when it is on the table (contest round 2026-11-15: spatial audio).
        val who = inv.case.people.firstOrNull { p -> p.questions.any { it.id == id } }?.id
        val at = who?.let { figureAt(it) }
        if (at != null && voice?.play(id, at) == true) {
            speaking = id
            music?.ducked = true
            return
        }
        val c = appContext ?: return
        runCatching {
            val fd = c.assets.openFd("narration/$id.ogg")
            narrator = android.media.MediaPlayer().apply {
                setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                fd.close()
                setOnCompletionListener { stopSpeaking() }
                prepare()
                start()
            }
            speaking = id
            music?.ducked = true
        }.onFailure { android.util.Log.i("MiniCase", "line $id: ${it.message}") }
    }

    fun stopSpeaking() {
        voice?.stop()
        runCatching { narrator?.stop() }
        runCatching { narrator?.release() }
        narrator = null
        speaking = null
        music?.ducked = false
    }

    fun ask(questionId: String) {
        val q = inv.case.people.flatMap { it.questions }.first { it.id == questionId }
        val got = synchronized(lock) { inv.ask(questionId) }
        lastAnswer = q.answer
        lastQuestion = questionId
        speak(questionId)
        if ((hint as? Investigation.Hint.Ask)?.question?.id == questionId) hint = null
        found(got)
    }

    /** Toggles a clue on the board; with two picked, links them. */
    fun pick(id: String) {
        picked = if (id in picked) picked - id else (picked + id).takeLast(2)
        linkResult = null
        if (picked.size == 2) {
            val (a, b) = picked
            val r = synchronized(lock) { inv.link(a, b) }
            linkResult = when (r) {
                is Investigation.Link.New -> "Linked! New deduction · ${r.clue.title.removePrefix("Deduction · ")}"
                is Investigation.Link.Known -> "Already linked · ${r.clue.title.removePrefix("Deduction · ")}"
                Investigation.Link.Nothing -> "No clear connection. Try another pair."
            }
            if (r is Investigation.Link.New) {
                if (hint is Investigation.Hint.Link) hint = null
                found(listOf(r.clue))
                picked = emptyList()
            }
        }
    }

    fun accuse(person: String, motive: String, proof: String) {
        val v = synchronized(lock) { inv.accuse(person, motive, proof) }
        Log.i(TAG, "accuse ${inv.case.id}: $person / $motive / $proof -> $v")
        verdict = v
        hint = null
        save()
        version++
    }

    fun askHint() {
        hint = synchronized(lock) { inv.hint() }
        save()
        version++
    }

    fun clearHint() {
        hint = null
    }

    fun clearToast() {
        toast = emptyList()
    }

    private fun found(got: List<Clue>) {
        if (got.isNotEmpty()) {
            toast = got
            toastVersion++
            sound?.play(com.vrgames.minicase.render.Sfx.CLUE)
        }
        save()
        version++
    }

    private fun coach() {
        if (coached) return
        coached = true
        prefs?.edit()?.putBoolean(KEY_COACHED, true)?.apply()
    }

    fun toggleMusic() {
        musicOn = !musicOn
        music?.muted = !musicOn
        prefs?.edit()?.putBoolean(KEY_MUSIC, musicOn)?.apply()
    }

    fun raiseTable(d: Float) {
        tableAdjust = (tableAdjust + d).coerceIn(-0.3f, 0.3f)
        tableHeight = lastEye?.let { com.vrgames.minicase.core.Placement.tableFor(it, tableAdjust) } ?: (tableHeight + d)
        prefs?.edit()?.putFloat(KEY_ADJUST, tableAdjust)?.apply()
    }

    /** The player's 升高/降低 on top of the height from the eyes (saved). */
    var tableAdjust = 0f; private set
    private var lastEye: Float? = null

    /**
     * v0.9 (device 2026-11-18: the scene came in 40–50 cm too low): the table is placed from the head's measured height
     * every time, [Placement.tableFor], whatever the tracking origin is (floor or head) — no saved absolute height, no
     * plane found under the table, no clamp to 0.5–1.3 m (with the origin at the head the right height is below zero).
     */
    fun fromEye(eye: Float) {
        lastEye = eye
        tableHeight = com.vrgames.minicase.core.Placement.tableFor(eye, tableAdjust)
    }

    /** Kept for the debug hooks: an absolute height. */
    fun tableFound(height: Float) {
        tableHeight = height
    }

    /** Test hook: forget all progress. */
    fun resetSave() {
        val e = prefs?.edit()
        Cases.all.forEach { e?.remove(KEY_CASE + it.id) }
        e?.remove(KEY_COACHED)?.apply()
        coached = false
        synchronized(lock) { book = Casebook() }
        resetUi()
        showTitle = true
        caseCardDismissed = false
        refresh(rebuild = true)
    }

    private fun save() {
        val e = prefs?.edit() ?: return
        synchronized(lock) { book.serialize() }.forEach { (id, s) -> e.putString(KEY_CASE + id, s) }
        e.apply()
    }

    private fun refresh(rebuild: Boolean = false) {
        caseId = synchronized(lock) { book.current.case.id }
        version++
        if (rebuild) sceneVersion++
    }

    const val DEFAULT_TABLE_HEIGHT = 0.8f
    private const val KEY_CASE = "case_"
    private const val KEY_ADJUST = "table_adjust"
    private const val KEY_MUSIC = "music"
    private const val KEY_COACHED = "coached"
}
