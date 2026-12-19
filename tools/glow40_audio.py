"""Synthesize 40 original six-cue banks for crossover themes 7–46.

Pure stdlib: each bank has its own root, mode, timbre, attack/decay envelope,
pulse instrument and optional noise texture. No samples or quoted melodies.
"""
from __future__ import annotations

import math
import random
import struct
import sys
import wave
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from glow40_catalog import THEMES  # noqa: E402

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/assets/glow"
RATE = 44100
NAMES = ("inspection_start", "inspection_tick", "inspection_urgent", "inspection_timeout", "timer_start", "timer_stop")

# root, mode (scale degrees), lead, pulse, beat, decay, brightness, texture, vibrato, bass
MOODS = {
    "bronze": (50, (0, 3, 5, 7, 10, 12), "bell", "mallet", .118, 7.5, .62, "fire", .002, .22),
    "rain": (57, (0, 2, 3, 7, 8, 10), "glass", "water", .088, 11, .70, "rain", .0015, .10),
    "rev": (52, (0, 3, 5, 6, 7, 10), "electro", "tick", .066, 15, .82, None, .002, .28),
    "sakura": (67, (0, 2, 3, 7, 8, 12), "koto", "woodblock", .122, 8.5, .58, "wind", .004, .08),
    "koto": (62, (0, 1, 5, 7, 8, 12), "koto", "woodblock", .108, 9, .62, None, .003, .08),
    "star": (72, (0, 2, 4, 7, 9, 12), "celesta", "chip", .082, 10, .84, "shimmer", .003, .08),
    "ice": (79, (0, 2, 4, 7, 9, 12), "musicbox", "mallet", .088, 13, .90, "shimmer", .001, .04),
    "clock": (64, (0, 2, 3, 5, 7, 8, 11), "harpsi", "clock", .116, 10, .65, "clock", .002, .05),
    "ghost": (66, (0, 1, 5, 7, 10, 12), "glass", "woodblock", .134, 7, .50, "wind", .006, .12),
    "prism": (73, (0, 2, 4, 6, 7, 9, 11), "glass", "musicbox", .078, 13, .92, "shimmer", .004, .06),
    "wind": (71, (0, 2, 4, 5, 7, 9, 10), "harp", "mallet", .094, 8.5, .64, "wind", .004, .08),
    "geo": (60, (0, 2, 4, 7, 9, 12), "zheng", "woodblock", .114, 9, .54, "bell", .003, .12),
    "thunder": (63, (0, 1, 5, 7, 8, 12), "koto", "taiko", .096, 9, .68, "rain", .003, .24),
    "forest": (65, (0, 2, 4, 7, 9, 12), "flute", "mallet", .110, 8, .52, "wind", .006, .05),
    "opera": (69, (0, 2, 3, 5, 7, 9, 11), "harpsi", "water", .102, 9, .78, "wave", .003, .10),
    "sunfire": (55, (0, 1, 4, 5, 7, 8, 10), "brass", "taiko", .080, 12, .76, "fire", .004, .34),
    "camera": (76, (0, 2, 4, 7, 9, 12), "celesta", "click", .078, 11, .86, "shimmer", .002, .04),
    "general": (62, (0, 2, 4, 7, 9, 12), "zheng", "taiko", .104, 8, .58, "wind", .003, .22),
    "firefly": (69, (0, 2, 4, 7, 9, 12), "musicbox", "glass", .106, 8.5, .72, "shimmer", .005, .04),
    "void": (58, (0, 1, 3, 5, 7, 8, 10), "cello", "water", .116, 7, .40, "rain", .006, .20),
    "orbit": (70, (0, 2, 4, 6, 7, 9, 11), "synth", "chip", .070, 12, .78, "shimmer", .004, .22),
    "shark": (60, (0, 3, 5, 6, 7, 10), "water", "bass", .088, 13, .60, "wave", .003, .28),
    "siren": (61, (0, 2, 3, 5, 7, 8, 10), "electro", "tick", .074, 15, .74, "siren", .002, .26),
    "moonblade": (66, (0, 1, 5, 7, 10, 12), "flute", "woodblock", .122, 8, .46, "wind", .005, .10),
    "funk": (57, (0, 2, 4, 5, 7, 9, 10), "epiano", "click", .070, 10, .64, None, .001, .24),
    "rhodes": (64, (0, 2, 3, 5, 7, 8, 10), "piano", "mallet", .106, 8, .46, None, .002, .10),
    "lungmen": (59, (0, 3, 5, 7, 10, 12), "pipa", "taiko", .080, 11, .70, "wind", .003, .26),
    "karlan": (74, (0, 2, 3, 5, 7, 8, 10), "glass", "mallet", .112, 9, .74, "wind", .003, .08),
    "abyss": (52, (0, 1, 3, 5, 6, 8, 10), "pad", "water", .140, 6, .34, "wave", .006, .18),
    "stationery": (79, (0, 2, 4, 7, 9, 12), "musicbox", "pencil", .076, 11, .88, "shimmer", .002, .04),
    "abydos": (65, (0, 2, 4, 5, 7, 9, 10), "synth", "chip", .082, 12, .76, "wind", .002, .22),
    "trinity": (72, (0, 2, 4, 7, 9, 12), "celesta", "organ", .116, 8, .86, "shimmer", .004, .10),
    "jinhsi": (64, (0, 2, 4, 7, 9, 12), "flute", "mallet", .122, 8, .52, "wind", .005, .08),
    "phoenix": (67, (0, 2, 3, 7, 8, 12), "pipa", "taiko", .076, 12, .74, "fire", .004, .26),
    "shore": (73, (0, 2, 4, 6, 7, 9, 11), "pad", "glass", .126, 8, .50, "wave", .004, .10),
    "camellia": (66, (0, 2, 3, 7, 8, 12), "pipa", "woodblock", .086, 13, .70, None, .004, .10),
    "pika": (76, (0, 2, 4, 7, 9, 12), "chip", "zap", .062, 16, .86, "zap", .003, .20),
    "eevee": (69, (0, 2, 4, 7, 9, 12), "mallet", "bounce", .086, 10, .56, None, .002, .10),
    "aura": (62, (0, 2, 4, 6, 7, 9, 11), "bell", "bass", .086, 10, .66, "shimmer", .004, .28),
    "mew": (77, (0, 2, 4, 7, 9, 12), "celesta", "bubble", .104, 9, .90, "shimmer", .005, .04),
}


def midi_freq(n):
    return 440.0 * 2 ** ((n - 69) / 12)


def lead_sample(kind, freq, duration, t, bright):
    """A note as a function of time; returns mono amplitude at t (seconds)."""
    if t < 0 or t > duration:
        return 0.0
    env = min(1.0, t / .006) * min(1.0, (duration - t) / .035)
    if kind == "bell":
        parts = ((1, 1), (2.01, .38), (2.78, .24), (5.42, .15), (8.93, .06))
        v = sum(a * math.sin(math.tau * freq * r * t) * math.exp(-(3.2 + r * 1.5) * t) for r, a in parts)
    elif kind == "glass":
        parts = ((1, .65), (2.01, .22), (3.03, .13), (4.07, .08), (6.5, .05))
        v = sum(a * math.sin(math.tau * freq * r * t + r) * math.exp(-(2.8 + r) * t) for r, a in parts)
    elif kind == "musicbox":
        parts = ((1, 1), (2, .32), (3, .14), (5, .08))
        v = sum(a * math.sin(math.tau * freq * r * t) * math.exp(-(5.5 + r) * t) for r, a in parts)
    elif kind in ("celesta", "mallet"):
        v = math.sin(math.tau * freq * t) * math.exp(-6.2 * t) + .28 * math.sin(math.tau * freq * 3.98 * t) * math.exp(-11 * t)
        if kind == "mallet":
            v += .18 * math.sin(math.tau * freq * .5 * t) * math.exp(-7 * t)
    elif kind in ("harp", "piano", "epiano"):
        decay = 4.5 if kind == "harp" else (3.0 if kind == "piano" else 2.7)
        v = sum((bright ** (h - 1)) * math.sin(math.tau * freq * h * t) * math.exp(-(decay + h * .8) * t) for h in range(1, 7)) / 1.45
        if kind == "epiano":
            v *= .82 + .18 * math.sin(math.tau * 5.3 * t)
    elif kind in ("koto", "zheng", "pipa", "harpsi"):
        bend = 1.0 + .008 * math.exp(-22 * t) * (1 if kind in ("koto", "pipa") else -1)
        v = sum((bright ** (h - 1)) * math.sin(math.tau * freq * bend * h * t) * math.exp(-(4.8 + h * 1.1) * t) for h in range(1, 9)) / 1.7
        v += .08 * math.sin(math.tau * freq * 2.01 * t) * math.exp(-30 * t)
    elif kind == "flute":
        v = math.sin(math.tau * freq * t) + .13 * math.sin(math.tau * freq * 2 * t) + .035 * math.sin(math.tau * freq * 3 * t)
        v *= .82 + .18 * math.sin(math.tau * 5.4 * t)
    elif kind in ("pad", "organ"):
        if kind == "pad":
            v = math.sin(math.tau * freq * t) + .35 * math.sin(math.tau * freq * 1.005 * t) + .15 * math.sin(math.tau * freq * 2 * t)
            v *= .85 + .15 * math.sin(math.tau * 4.4 * t)
        else:
            v = sum(((.7 if h % 2 else .45) * math.sin(math.tau * freq * h * t)) for h in range(1, 7)) / 1.6
    elif kind in ("synth", "chip", "electro", "brass"):
        limit = 9 if kind == "chip" else 7
        v = sum((bright ** (h - 1)) * math.sin(math.tau * freq * h * t) * math.exp(-(1.4 + h * (1.2 if kind == "chip" else .65)) * t) for h in range(1, limit + 1)) / (1.9 if kind != "chip" else 1.5)
        if kind == "electro":
            v += .35 * math.sin(math.tau * freq * .5 * t) * math.exp(-4 * t)
    elif kind in ("cello", "bass", "water"):
        v = sum((bright ** (h - 1)) * math.sin(math.tau * freq * h * t) * math.exp(-(1.2 + h * .55) * t) for h in range(1, 7)) / 1.9
        if kind == "water":
            v = math.sin(math.tau * freq * (1 - .02 * math.sin(12 * t)) * t) * math.exp(-4.2 * t) + .20 * math.sin(math.tau * freq * 2 * t) * math.exp(-7 * t)
    else:
        v = math.sin(math.tau * freq * t) * math.exp(-4.5 * t)
    return v * env


def pulse_sample(kind, freq, duration, t, rng):
    if t < 0 or t > duration:
        return 0.0
    env = min(1.0, t / .003) * min(1.0, (duration - t) / .018)
    if kind in ("woodblock", "clock", "click", "pencil"):
        decay = 95 if kind in ("woodblock", "clock") else (130 if kind == "click" else 150)
        v = math.sin(math.tau * freq * (1.2 if kind in ("woodblock", "clock") else 1) * t) * math.exp(-decay * t)
        if kind in ("click", "pencil"):
            v += (rng.random() * 2 - 1) * .45 * math.exp(-310 * t)
        if kind == "clock":
            v = math.sin(math.tau * freq * 4 * t) * math.exp(-160 * t) + .35 * math.sin(math.tau * freq * t) * math.exp(-70 * t)
    elif kind in ("zap", "siren"):
        v = math.sin(math.tau * freq * (1 + .28 * math.sin(42 * t * math.pi)) * t) * math.exp(-40 * t)
        v += (rng.random() * 2 - 1) * .24 * math.exp(-120 * t)
    elif kind in ("taiko", "bass"):
        v = math.sin(math.tau * freq * (.55 * math.exp(-6 * t) + .15) * t) * math.exp(-16 * t)
        if kind == "taiko":
            v += (rng.random() * 2 - 1) * .23 * math.exp(-90 * t)
    elif kind in ("water", "bubble"):
        v = math.sin(math.tau * freq * (1.45 - 1.55 * t / duration) * t) * math.exp(-19 * t)
    elif kind == "bounce":
        v = math.sin(math.tau * freq * t) * math.exp(-26 * t) + .25 * math.sin(math.tau * freq * 2.01 * t) * math.exp(-38 * t)
    elif kind == "mallet":
        v = math.sin(math.tau * freq * t) * math.exp(-30 * t) + .28 * math.sin(math.tau * freq * 3.99 * t) * math.exp(-44 * t)
    else:
        v = math.sin(math.tau * freq * t) * math.exp(-48 * t)
    return v * env


def texture(kind, length, rng):
    n = int(length * RATE)
    if not kind:
        return [0.0] * n
    out = [0.0] * n
    if kind == "rain":
        prev = 0.0
        for i in range(n):
            x = rng.uniform(-1, 1)
            out[i] = (x - prev) * .20
            prev = x
    elif kind == "wind":
        low = 0.0
        for i in range(n):
            low += (rng.uniform(-1, 1) - low) * .025
            out[i] = low * (.6 + .4 * math.sin(math.tau * .8 * i / RATE)) * .9
    elif kind == "wave":
        low = 0.0
        for i in range(n):
            low += (rng.uniform(-1, 1) - low) * .008
            env = (.35 + .65 * (math.sin(math.tau * 1.9 * i / RATE) * .5 + .5))
            out[i] = low * env * 1.8
    elif kind == "fire":
        for i in range(n):
            if rng.random() < .0024:
                for k in range(min(170, n - i)):
                    out[i + k] += rng.uniform(-1, 1) * math.exp(-k / 32) * .45
            out[i] += rng.uniform(-1, 1) * .025
    elif kind == "shimmer":
        for i in range(n):
            t = i / RATE
            out[i] = (math.sin(math.tau * 4200 * t + 2 * math.sin(math.tau * 6 * t)) + .4 * math.sin(math.tau * 6500 * t)) * math.exp(-t * 7) * .055
    elif kind == "clock":
        for i in range(n):
            t = i / RATE
            ph = t % .12
            out[i] = math.sin(math.tau * 1900 * ph) * math.exp(-90 * ph) * .18
    elif kind == "zap":
        for i in range(n):
            t = i / RATE
            out[i] = (rng.random() * 2 - 1) * math.exp(-30 * t) * (.5 + .5 * math.sin(math.tau * 110 * t)) * .25
    elif kind == "siren":
        for i in range(n):
            t = i / RATE
            out[i] = math.sin(math.tau * (630 + 170 * math.sin(math.tau * 11 * t)) * t) * math.exp(-5 * t) * .09
    elif kind == "bell":
        for i in range(n):
            t = i / RATE
            out[i] = (math.sin(math.tau * 1760 * t) + .4 * math.sin(math.tau * 2640 * t)) * math.exp(-8 * t) * .08
    return out


def make_cue(cfg, effect, seed):
    root, mode, lead, pulse, beat, decay, bright, texture_kind, vib, bass = cfg
    rng = random.Random(seed + effect * 101)
    # (scale degree index, beat offset) for each cue; zero-length rest not required.
    scores = (
        ((0, 0.0), (1, 1.05), (2, 2.15)),
        ((3, 0.0),),
        ((4, 0.0), (4, .72)),
        ((3, 0.0), (2, .72), (0, 1.42)),
        ((0, 0.0), (1, .68), (2, 1.36), (3, 2.05)),
        ((3, 0.0), (2, .82), (0, 1.62)),
    )[effect]
    note_len = (.31, .062, .075, .27, .29, .32)[effect]
    rhythm = (beat, beat, .105, .16, beat * .92, beat * 1.28)[effect]
    total = note_len + max(offset for _, offset in scores) * rhythm + .025
    length = int(total * RATE)
    mix = [0.0] * length
    for degree, offset in scores:
        midi = root + mode[degree % len(mode)] + (12 if degree >= len(mode) else 0)
        freq = midi_freq(midi + (12 if effect == 2 else 0))
        start = int(offset * rhythm * RATE)
        for i in range(length - start):
            t = i / RATE
            if t > note_len:
                break
            # subtle vibrato after the attack
            vibmul = 1 + vib * math.sin(math.tau * 5.5 * t) * min(1, t * 8)
            v = lead_sample(lead, freq * vibmul, note_len, t, bright) * (.55 if effect in (1, 2) else .48)
            if bass:
                v += bass * pulse_sample("bass", freq * .5, min(note_len, .22), t, rng) * .5
            mix[start + i] += v
    # Percussive pulse on tick, urgent and downbeat points.
    p_deg = {1: 3, 2: 4, 3: 0, 0: 0}.get(effect)
    if p_deg is not None:
        p_freq = midi_freq(root + 12 + mode[p_deg % len(mode)])
        p_len = .095 if effect in (1, 2) else .24
        p_start = 0 if effect != 0 else int(.02 * RATE)
        for i in range(min(int(p_len * RATE), length - p_start)):
            t = i / RATE
            mix[p_start + i] += pulse_sample(pulse, p_freq, p_len, t, rng) * (.34 if effect in (1, 2) else .26)
        if effect == 2:
            second = int(.082 * RATE)
            for i in range(min(int(p_len * RATE), length - second)):
                t = i / RATE
                mix[second + i] += pulse_sample(pulse, p_freq * 1.125, p_len, t, rng) * .24
    # Thematic air/noise texture under the notes.
    tex = texture(texture_kind, total, rng)
    tex_gain = .65 if texture_kind in ("shimmer", "zap", "clock", "bell") else .45
    if texture_kind in ("rain", "wind", "wave", "fire"):
        tex_gain = .52
    for i in range(min(length, len(tex))):
        # Fade texture in/out slightly; never let it mask the transient.
        fade = min(1.0, i / (RATE * .02)) * min(1.0, (length - i) / (RATE * .04))
        mix[i] += tex[i] * tex_gain * fade
    normal = max(.00001, max(abs(x) for x in mix))
    target = (.56, .30, .43, .52, .58, .49)[effect]
    gain = target / normal
    # Soft clip is intentionally avoided to keep the timbral attack transparent.
    return b"".join(struct.pack("<h", int(max(-0.98, min(.98, x * gain)) * 32767)) for x in mix)


def write_wav(path, pcm):
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), "wb") as out:
        out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        out.writeframes(pcm)


def main():
    for theme in THEMES:
        mood = theme["mood"]
        cfg = MOODS[mood]
        bank = ROOT / f"set{theme['id']}"
        for effect, name in enumerate(NAMES):
            write_wav(bank / f"{name}.wav", make_cue(cfg, effect, theme["id"] * 17011))
        print("audio bank", theme["id"], theme["sound"], mood, flush=True)


if __name__ == "__main__":
    main()
