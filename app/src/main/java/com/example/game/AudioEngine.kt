package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural PCM synthesizer for Xianxia SFX and ambient pentatonic chimes.
 * Requires zero external audio assets and gracefully handles headless environments.
 */
class AudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private var bgmJob: Job? = null

    var sfxEnabled: Boolean = true
    var bgmEnabled: Boolean = true

    private val pentatonicNotes = floatArrayOf(
        261.63f, 293.66f, 329.63f, 392.00f, 440.00f,
        523.25f, 587.33f, 659.25f, 783.99f,
    )

    fun startAmbience() {
        if (bgmJob?.isActive == true) return
        bgmJob = scope.launch {
            while (isActive) {
                if (bgmEnabled) {
                    val freq = pentatonicNotes[Random.nextInt(pentatonicNotes.size)]
                    playPluck(freq, 0.9f, 0.06f)
                    if (Random.nextFloat() < 0.35f) {
                        delay(420)
                        val harm = pentatonicNotes[Random.nextInt(pentatonicNotes.size)]
                        playPluck(harm, 0.7f, 0.045f)
                    }
                }
                delay(Random.nextLong(2100L, 3800L))
            }
        }
    }

    fun stopAmbience() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun playClick() = ifSfx { playToneSweep(660f, 880f, 0.06f, 0.10f) }

    fun playSlash(combo: Int) = ifSfx {
        val base = 420f + combo * 90f
        playNoiseBurst(0.10f, 0.14f, base)
    }

    fun playHeavyHit() = ifSfx {
        playToneSweep(180f, 65f, 0.22f, 0.22f)
        playNoiseBurst(0.14f, 0.18f, 240f)
    }

    fun playSkillCast(pitchOffset: Float = 0f) = ifSfx {
        playToneSweep(320f + pitchOffset, 840f + pitchOffset, 0.25f, 0.16f)
    }

    fun playDodge() = ifSfx {
        playNoiseBurst(0.12f, 0.11f, 600f)
    }

    fun playGather() = ifSfx {
        playPluck(587.33f, 0.32f, 0.16f)
        scope.launch {
            delay(85)
            playPluck(880f, 0.42f, 0.15f)
        }
    }

    fun playBreakthrough() = ifSfx {
        playToneSweep(110f, 520f, 0.65f, 0.22f)
        scope.launch {
            delay(180)
            playPluck(523.25f, 0.9f, 0.16f)
            delay(120)
            playPluck(659.25f, 0.9f, 0.16f)
            delay(120)
            playPluck(783.99f, 1.1f, 0.18f)
        }
    }

    fun playHurt() = ifSfx {
        playToneSweep(210f, 80f, 0.15f, 0.18f)
    }

    private fun ifSfx(block: () -> Unit) {
        if (!sfxEnabled) return
        scope.launch {
            runCatching { block() }
        }
    }

    private fun playToneSweep(startHz: Float, endHz: Float, durationSec: Float, volume: Float) {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - t) * exp(-2.2f * t)
            val s = sin(phase) * env * volume
            pcm[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        writePcm(pcm)
    }

    private fun playPluck(freqHz: Float, durationSec: Float, volume: Float) {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-3.8f * t) * (1f - exp(-90f * t))
            val s = (sin(2.0 * PI * freqHz * t) * 0.72 + sin(4.0 * PI * freqHz * t) * 0.28) * env * volume
            pcm[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        writePcm(pcm)
    }

    private fun playNoiseBurst(durationSec: Float, volume: Float, modHz: Float) {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = (1f - t) * (1f - t)
            val noise = (Random.nextFloat() * 2f - 1f) * 0.55f +
                sin(2.0 * PI * modHz * i / sampleRate).toFloat() * 0.45f
            pcm[i] = ((noise * env * volume).coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        writePcm(pcm)
    }

    private fun writePcm(pcm: ShortArray) {
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
            track.release()
        }
    }
}
