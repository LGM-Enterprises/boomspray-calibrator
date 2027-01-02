package io.github.lgm_enterprises.boomspray.ui.voice

import kotlinx.coroutines.delay

/** The job's readings in the units on screen. Nozzles are numbered from 0. */
interface RoundJob {
    /** What one minute at the rated flow gives, or null when it isn't known. */
    val expected: Double?

    /** How many of the units on screen are in a litre, in case a reading is said in litres. */
    val perLitre: Double

    fun save(nozzle: Int, amount: Double)

    /** The first nozzle with no reading, or null when all are entered. */
    fun nextBlank(): Int?
}

/** What the app is waiting to hear. */
enum class RoundQuestion { READING, CONFIRM, NEXT }

/** What to show while listening. [heard] is the reading, and [next] the nozzle that comes after. */
data class RoundView(val nozzle: Int, val question: RoundQuestion, val heard: Double? = null, val next: Int? = null)

/** What to do after a round. */
sealed interface RoundEnd {
    data class TimeNozzle(val nozzle: Int) : RoundEnd
    data class TypeReading(val nozzle: Int) : RoundEnd
    data object Finished : RoundEnd

    /** Listening stopped working. [nozzle] still needs its reading typed, or is null if it was saved. */
    data class Failed(val problem: EarProblem, val nozzle: Int?) : RoundEnd
}

/** Takes one nozzle's reading by voice after its minute is up, then waits to be told to go on. */
class VoiceRound(
    private val job: RoundJob,
    private val speaker: Speaker,
    private val ear: Ear,
    private val now: () -> Long = System::currentTimeMillis,
    private val show: (RoundView) -> Unit,
) {
    private class EarFailure(val problem: EarProblem) : Exception()

    private var saved = false

    suspend fun run(nozzle: Int): RoundEnd = try {
        show(RoundView(nozzle, RoundQuestion.READING))
        when (val said = waitFor { it is Spoken.Reading || it == Spoken.Again || it == Spoken.Stop }) {
            is Spoken.Reading -> accept(nozzle, said.amount)
            Spoken.Again -> RoundEnd.TimeNozzle(nozzle)
            else -> RoundEnd.TypeReading(nozzle)
        }
    } catch (e: EarFailure) {
        RoundEnd.Failed(e.problem, nozzle.takeUnless { saved })
    }

    /** Saves the reading, says it back and waits for "next". Saying another number corrects the reading. */
    private suspend fun accept(nozzle: Int, first: Double): RoundEnd {
        var amount = confirmed(nozzle, first) ?: return RoundEnd.TypeReading(nozzle)
        while (true) {
            job.save(nozzle, amount)
            saved = true
            val next = job.nextBlank()
            show(RoundView(nozzle, RoundQuestion.NEXT, amount, next))
            speaker.sayAndWait(NozzlePrompts.saved(amount, next))
            if (next == null) return RoundEnd.Finished
            when (val said = waitFor { it != Spoken.Yes }) {
                is Spoken.Reading -> amount = confirmed(nozzle, said.amount) ?: return RoundEnd.Finished
                Spoken.Next -> return RoundEnd.TimeNozzle(next)
                Spoken.Again -> return RoundEnd.TimeNozzle(nozzle)
                else -> return RoundEnd.Finished
            }
        }
    }

    /** Asks about a reading far from the rated flow. Saying the same number again also confirms it. */
    private suspend fun confirmed(nozzle: Int, heard: Double): Double? {
        var amount = heard
        while (!isBelievable(amount, job.expected)) {
            show(RoundView(nozzle, RoundQuestion.CONFIRM, amount))
            speaker.sayAndWait(NozzlePrompts.didYouSay(amount))
            val said = waitFor { it is Spoken.Reading || it == Spoken.Yes || it == Spoken.Stop }
            when {
                said == Spoken.Yes || said == Spoken.Reading(amount) -> return amount
                said is Spoken.Reading -> amount = said.amount
                else -> return null
            }
        }
        return amount
    }

    /** Listens until something [accepted] is said, or returns null when nothing is for a few minutes. */
    private suspend fun waitFor(accepted: (Spoken) -> Boolean): Spoken? {
        val end = now() + MAX_WAIT_MS
        var unclear = 0
        var glitches = 0
        while (now() < end) {
            val heard = ear.listen()
            glitches = if (heard == Heard.Glitch) glitches + 1 else 0
            when (heard) {
                is Heard.Words -> {
                    bestGuess(heard.guesses, job.expected, job.perLitre, accepted)?.let { return it }
                    // A noisy pump can sound like speech, so don't keep asking.
                    if (++unclear <= MAX_SORRY) speaker.sayAndWait(NozzlePrompts.SORRY)
                }
                is Heard.Failed -> throw EarFailure(heard.problem)
                Heard.Nothing, Heard.Glitch -> Unit
            }
            if (glitches >= MAX_GLITCHES) throw EarFailure(EarProblem.BROKEN)
            delay(PAUSE_MS)
        }
        return null
    }

    private companion object {
        /** Long enough to weigh the jug. */
        const val MAX_WAIT_MS = 3 * 60_000L
        const val PAUSE_MS = 300L
        const val MAX_SORRY = 2
        const val MAX_GLITCHES = 5
    }
}
