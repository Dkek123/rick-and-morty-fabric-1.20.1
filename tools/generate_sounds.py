"""Create original synthetic sci-fi SFX and non-actor Meeseeks voice cues."""
from pathlib import Path
import math, random, subprocess, tempfile, wave
import numpy as np

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/rick_and_morty/sounds"
OUT.mkdir(parents=True, exist_ok=True)
SR = 44100


def write_wav(path: Path, audio: np.ndarray):
    audio = np.clip(audio, -1.0, 1.0)
    pcm = (audio * 32767).astype(np.int16)
    with wave.open(str(path), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(pcm.tobytes())


def synth(name: str, duration: float, start_hz: float, end_hz: float,
          noise_mix: float, wobble: float, seed: int):
    rng = np.random.default_rng(seed)
    n = int(SR * duration)
    t = np.arange(n) / SR
    progress = t / max(duration, 0.001)
    # Exponential pitch sweep and vibrato, with a bright harmonic stack.
    freq = start_hz * (end_hz / start_hz) ** progress
    phase = 2 * np.pi * np.cumsum(freq) / SR
    tone = (np.sin(phase) + 0.38*np.sin(phase*2.01+0.2) + 0.16*np.sin(phase*3.97+0.7)) / 1.54
    tone *= (1.0 + wobble*np.sin(2*np.pi*(3.0+2.0*progress)*t))
    noise = rng.normal(0, 1, n)
    # Simple moving-average low pass to remove harsh digital noise.
    kernel = np.ones(33) / 33
    soft_noise = np.convolve(noise, kernel, mode="same")
    noise = (noise * 0.28 + soft_noise * 2.2)
    attack = np.minimum(1.0, t / 0.035)
    release = np.minimum(1.0, (duration - t) / 0.14)
    envelope = np.clip(attack, 0, 1) * np.clip(release, 0, 1)
    trem = 0.78 + 0.22*np.sin(2*np.pi*7.0*t)
    audio = (tone*(1-noise_mix) + noise*noise_mix*0.15) * envelope * trem * 0.65
    if "portal" in name:
        # A low resonant pulse under the bright swirl.
        audio += 0.22*np.sin(2*np.pi*(48+26*np.sin(2*np.pi*1.1*t))*t)*envelope
    elif "freeze" in name:
        audio += 0.18*np.sin(2*np.pi*(1100-520*progress)*t)*envelope
    elif "plumbus" in name:
        audio += 0.15*np.sin(2*np.pi*(240+90*np.sin(2*np.pi*3*t))*t)*envelope
    elif "cable" in name:
        pulses = (np.sin(2*np.pi*19*t) > 0.35).astype(float)
        audio *= (0.25 + 0.75*pulses)
    write_wav(OUT / f"{name}.wav", audio)


def convert(name: str):
    wav_path = OUT / f"{name}.wav"
    ogg_path = OUT / f"{name}.ogg"
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav_path),
                    "-c:a", "libvorbis", "-q:a", "4", str(ogg_path)], check=True)
    wav_path.unlink()

# Original synthesised portal, beam and gadget sounds; none are ripped from the show.
synth("portal_open", 0.82, 120, 940, 0.24, 0.12, 12)
synth("portal_travel", 0.62, 740, 95, 0.32, 0.08, 13)
synth("freeze_beam", 0.38, 1250, 260, 0.42, 0.2, 14)
synth("plumbus_use", 0.55, 190, 560, 0.25, 0.23, 15)
synth("cable_remote", 0.32, 600, 160, 0.74, 0.32, 16)

# eSpeak voice is an original synthetic voice, not the actor's recording or a voice clone.
voice_lines = {
    "meeseeks_spawn": "Hello! I'm Mr. Meeseeks. What can I help you with?",
    "meeseeks_finish": "All done! Your request is complete. Have a wonderful day!",
    "butter_robot_voice": "What is my purpose? You pass butter.",
    "portal_voice": "Destination locked. Please step through the portal.",
}
with tempfile.TemporaryDirectory() as tmp:
    for name, line in voice_lines.items():
        wav_path = Path(tmp) / f"{name}.wav"
        subprocess.run(["espeak", "-v", "en-us+f3", "-s", "196", "-p", "88", "-a", "165",
                        "-w", str(wav_path), line], check=True)
        # Convert voice to a lightly compressed, slightly pitch-raised comic radio tone.
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav_path),
                        "-af", "highpass=f=130,lowpass=f=5200,aecho=0.7:0.35:45:0.18",
                        "-c:a", "libvorbis", "-q:a", "4", str(OUT / f"{name}.ogg")], check=True)

for name in ["portal_open", "portal_travel", "freeze_beam", "plumbus_use", "cable_remote"]:
    convert(name)
print("Generated original sound cues:", ", ".join(p.name for p in sorted(OUT.glob('*.ogg'))))
