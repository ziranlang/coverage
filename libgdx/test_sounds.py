#!/usr/bin/env python3
"""Checks that a libGDX game really plays and records sound.

The coverage compares the silent audio of a headless application. Here an ordinary
application plays on a sound card that writes what would be heard to a file."""
import argparse
import math
import os
from pathlib import Path
import struct
import subprocess
import sys
from tempfile import TemporaryDirectory
import wave

ROOT = Path(__file__).resolve().parents[3]
SOURCE = Path(__file__).resolve().parent / 'sounds'
CARD = ROOT / 'modules/audio/tests/sound-card.c'
RATE = 48000
TEXT = '''true true true
-1
false 1.0 false 0.0
true true
true true 0.5
false true
false 0.0
IllegalArgumentException: volume cannot be negative: -1.0
true true true
recorded true
IllegalArgumentException: file cannot be null.
GdxRuntimeException: Couldn't load file: none.png
GdxRuntimeException: Unknown file extension for sound: tone.txt
GdxRuntimeException: File not found: none.ogg (Local)
GdxRuntimeException: Error reading WAV file: broken.wav
1 true false
end true false 0.0
end true false 0.0
end true false 0.0
frames true
'''
# Seconds, loudness on the left and on the right, and waves in a second.
HEARD = [
    (0.5, 0.25, 0.25, 480),     # play(0.5)
    (0.25, 0, 0.5, 960),        # play(1, 2, 1)
    (1, 0.5, 0.25, 240),        # play(1, 0.5, -0.5)
    (0.6, 0.125, 0.125, 480),   # loop(0), setVolume(0.25), stopped
    (0.35, 0.5, 0, 960),        # setPitch, setPan and setLooping, paused
    (0.15, 0.5, 0, 960),        # resumed, stopped
    (0.2, 0.5, 0.5, 480),       # music from 0.3 s on
    (0.6, 0, 0.25, 480),        # looping music on the right, paused
    (0.5, 0.5, 0.5, 500),       # 16-bit samples at 24000 Hz
    (0.1, 0.25, 1, 400),        # float samples on two sides
    (0.1, 0.5, 0.5, 480),       # three times to the end, with a frame between them
    (0.1, 0.5, 0.5, 480),
    (0.1, 0.5, 0.5, 480),
]


def write_tone(path, seconds):
    with wave.open(str(path), 'wb') as file:
        file.setnchannels(1)
        file.setsampwidth(2)
        file.setframerate(RATE)
        file.writeframes(b''.join(
            struct.pack('<h', round(16383 * math.sin(2 * math.pi * 480 * i / RATE)))
            for i in range(round(RATE * seconds))))


def heard(path):
    """Gives the parts between silence, as HEARD describes them."""
    data = path.read_bytes()
    count = len(data) // 8
    samples = struct.unpack(f'<{count * 2}f', data[:count * 8])
    loud = [i for i in range(count) if abs(samples[2 * i]) + abs(samples[2 * i + 1]) > 1e-4]
    parts, first = [], 0
    for at in range(1, len(loud) + 1):
        if at == len(loud) or loud[at] - loud[at - 1] > RATE // 400:
            parts.append((loud[first], loud[at - 1] + 1))
            first = at
    for start, end in parts:
        left, right = samples[2 * start:2 * end:2], samples[2 * start + 1:2 * end:2]
        peaks = max(map(abs, left)), max(map(abs, right))
        side = left if peaks[0] > peaks[1] else right
        rises = sum(a <= 0 < b for a, b in zip(side, side[1:]))
        seconds = (end - start) / RATE
        yield seconds, *peaks, rises / seconds


def check(options, directory):
    write_tone(directory / 'tone.wav', 0.5)
    write_tone(directory / 'tick.wav', 0.1)
    (directory / 'broken.wav').write_bytes(b'RIFF')
    (directory / 'tone.txt').write_text('no sound')
    card = directory / 'sound-card.so'
    subprocess.run(['cc', '-std=c11', '-D_POSIX_C_SOURCE=200809L', '-Wall', '-Wextra', '-Werror',
                    '-shared', '-fPIC', CARD, '-o', card], check=True)
    image, sound = directory / 'sounds.zx', directory / 'heard.f32'
    env = dict(os.environ, ZIRAN_ROOT=str(ROOT))
    subprocess.run([options.compiler, 'build', SOURCE / 'main.ts', '-o', image], env=env,
                   stdout=subprocess.DEVNULL, check=True)
    env.update(LD_PRELOAD=str(card), SOUND_CARD=str(sound))
    ran = subprocess.run([options.runner, image], cwd=directory, env=env, text=True,
                         capture_output=True, timeout=120)
    if ran.returncode or ran.stdout != TEXT:
        sys.exit(f'The game wrote:\n{ran.stdout}{ran.stderr}\nbut should write:\n{TEXT}')
    parts = list(heard(sound))
    for number, part in enumerate(parts):
        print('{:.3f} s, left {:.3f}, right {:.3f}, {:.0f} Hz'.format(*part))
        wanted = HEARD[number] if number < len(HEARD) else (0, 0, 0, 0)
        # The clock of the program stops loops and pauses, so those ends can vary.
        if (abs(part[0] - wanted[0]) > 0.06 or abs(part[1] - wanted[1]) > 0.02
                or abs(part[2] - wanted[2]) > 0.02 or abs(part[3] / wanted[3] - 1) > 0.06):
            sys.exit(f'part {number + 1} should be {wanted}')
    if len(parts) != len(HEARD):
        sys.exit(f'{len(parts)} parts were heard, not {len(HEARD)}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--compiler', default=ROOT / 'build/ziran-compile')
    parser.add_argument('--runner', default=ROOT / 'build/ziran-run')
    options = parser.parse_args()
    with TemporaryDirectory(prefix='ziran-sounds-') as directory:
        check(options, Path(directory))
    print(f'{len(HEARD)} sounds of a libGDX game are right')


if __name__ == '__main__':
    main()
