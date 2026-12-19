"""Build six original, theme-matched cue banks; stdlib only, no speech or sampled music."""
import math, struct, wave
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / 'app/src/main/assets/glow'
RATE = 44100
# root note (MIDI), scale degrees, tempo, partials, decay, detune in cents
BANKS = [
    (76, (0,4,7,12), .076, (1,.38,.18,.06), 10, 3),   # gilded music box
    (69, (0,3,7,10), .088, (1,.23,.12,.03), 13, 1),   # felt piano
    (74, (0,2,7,9), .071, (1,.52,.18,.12), 18, 6),    # plucked strings
    (81, (0,7,12,16), .057, (1,.15,.12,.05), 12, 8),  # bright crystal
    (67, (0,5,9,12), .097, (1,.10,.04,.02), 8, 4),    # underwater glass
    (72, (0,3,7,12), .067, (1,.36,.16,.08), 11, 5),   # velvet minor
]
NAMES = ('inspection_start','inspection_tick','inspection_urgent','inspection_timeout','timer_start','timer_stop')

def synth(bank, effect):
    key, chord, step, partials, decay, cents = bank
    score = ((0,1,2), (0,), (2,2), (-1,-1), (0,2,3), (2,0))[effect]
    duration = (.30, .062, .083, .145, .265, .31)[effect]
    beat = (step, step, .111, .185, step*.87, step*1.25)[effect]
    mix = [0.] * int(RATE * (duration + (len(score)-1)*beat + .012))
    for j, degree in enumerate(score):
        midi = key + (chord[degree] if degree >= 0 else -12)
        freq = 440*2**((midi-69)/12)
        for i in range(int(duration*RATE)):
            t = i/RATE
            pitch = freq * (1 - (.28*t/duration if effect == 3 else 0))
            p = math.tau*pitch*t
            env = min(1,t/.004) * math.exp(-decay*t) * min(1,(duration-t)/.031)
            parts = sum(a*math.sin(p*(k+1))*math.exp(-k*6*t) for k,a in enumerate(partials))
            mix[int(RATE*beat*j)+i] += env*(parts+.25*math.sin(p*2**(cents/1200)))
    gain = (.54,.35,.54,.54,.61,.52)[effect]/max(abs(x) for x in mix)
    return b''.join(struct.pack('<h',round(x*gain*32767)) for x in mix)

def write(path, pcm):
    path.parent.mkdir(exist_ok=True,parents=True)
    with wave.open(str(path),'wb') as w:
        w.setparams((1,2,RATE,0,'NONE','not compressed'))
        w.writeframes(pcm)

if __name__ == '__main__':
    for index, bank in enumerate(BANKS,1):
        for k, name in enumerate(NAMES):
            write(ASSETS/('set%d'%index)/(name+'.wav'), synth(bank,k))
