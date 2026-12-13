import wave
import math
import struct
from pathlib import Path

sample_rate = 44100
duration = 5
music_dir = Path("music")
music_dir.mkdir(exist_ok=True)

audio_files = [
    ("ilahi.wav", 440),
    ("love_you_zindagi.wav", 460),
    ("uptown_funk.wav", 480),
    ("channa_mereya.wav", 500),
    ("agar_tum_saath_ho.wav", 520),
    ("someone_like_you.wav", 540),
    ("zinda.wav", 560),
    ("believer.wav", 580),
    ("hall_of_fame.wav", 600),
    ("kun_faya_kun.wav", 620),
    ("perfect.wav", 640),
    ("photograph.wav", 660),
    ("tum_hi_ho.wav", 680),
    ("raataan_lambiyan.wav", 700),
    ("perfect_duet.wav", 720),
]

for file_name, frequency in audio_files:
    with wave.open(str(music_dir / file_name), "w") as audio:
        audio.setnchannels(1)
        audio.setsampwidth(2)
        audio.setframerate(sample_rate)

        for i in range(sample_rate * duration):
            value = int(
                12000 * math.sin(
                    2 * math.pi * frequency * i / sample_rate
                )
            )
            audio.writeframesraw(struct.pack("<h", value))

print("15 WAV files created successfully!")