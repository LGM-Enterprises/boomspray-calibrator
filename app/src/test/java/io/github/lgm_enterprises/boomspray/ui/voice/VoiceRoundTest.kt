package io.github.lgm_enterprises.boomspray.ui.voice

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceRoundTest {

    private class FakeJob(val readings: MutableList<Double?>, override val expected: Double? = 800.0) : RoundJob {
        override val perLitre = 1000.0

        override fun save(nozzle: Int, amount: Double) {
            readings[nozzle] = amount
        }

        override fun nextBlank(): Int? = readings.indexOfFirst { it == null }.takeIf { it >= 0 }
    }

    private class FakeSpeaker : Speaker {
        val said = mutableListOf<String>()
        override fun say(text: String) = Unit
        override suspend fun sayAndWait(text: String) {
            said += text
        }
        override fun stop() = Unit
    }

    private val job = FakeJob(mutableListOf(null, null))
    private val speaker = FakeSpeaker()

    /** Hears [heard] in order. Each time it listens, a minute passes. */
    private fun run(vararg heard: Heard, nozzle: Int = 0, job: RoundJob = this.job): RoundEnd = runBlocking {
        val queue = ArrayDeque(heard.toList())
        var clock = 0L
        val ear = object : Ear {
            override suspend fun listen(): Heard {
                clock += 60_000
                return queue.removeFirst()
            }
        }
        VoiceRound(job, speaker, ear, { clock }) {}.run(nozzle)
    }

    private fun words(vararg guesses: String) = Heard.Words(guesses.toList())

    @Test
    fun savesTheReadingThenGoesOnWhenTold() {
        assertEquals(RoundEnd.TimeNozzle(1), run(words("790"), words("next")))
        assertEquals(listOf(790.0, null), job.readings)
        assertEquals(listOf("790. Say next for nozzle 2."), speaker.said)
    }

    @Test
    fun anotherNumberCorrectsTheReading() {
        assertEquals(RoundEnd.TimeNozzle(1), run(words("719"), words("790"), words("next")))
        assertEquals(790.0, job.readings[0])
    }

    @Test
    fun finishesAfterTheLastNozzle() {
        job.save(0, 800.0)
        assertEquals(RoundEnd.Finished, run(words("790"), nozzle = 1))
        assertEquals(listOf("790. All nozzles entered."), speaker.said)
    }

    @Test
    fun anOddReadingNeedsConfirming() {
        run(words("79"), words("790"), words("stop"))
        assertEquals(790.0, job.readings[0])
        run(words("300"), words("yes"), words("stop"), nozzle = 1)
        assertEquals(300.0, job.readings[1])
    }

    @Test
    fun anOddReadingIsNotSavedWithoutAYes() {
        assertEquals(RoundEnd.TypeReading(0), run(words("79"), words("stop")))
        assertEquals(null, job.readings[0])
    }

    @Test
    fun againTimesTheSameNozzle() {
        assertEquals(RoundEnd.TimeNozzle(0), run(words("again")))
        assertEquals(RoundEnd.TimeNozzle(0), run(words("790"), words("again")))
    }

    @Test
    fun givesUpAfterAWhileOfSilence() {
        assertEquals(RoundEnd.TypeReading(0), run(Heard.Nothing, Heard.Nothing, Heard.Nothing))
    }

    @Test
    fun aFailureAsksForTypingOnlyIfNothingWasSaved() {
        val failed = Heard.Failed(EarProblem.NO_ENGLISH)
        assertEquals(RoundEnd.Failed(EarProblem.NO_ENGLISH, 0), run(failed))
        assertEquals(RoundEnd.Failed(EarProblem.NO_ENGLISH, null), run(words("790"), failed))
    }
}
