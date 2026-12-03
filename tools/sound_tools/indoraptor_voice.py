"""Indoraptor voice cut from the user-supplied clips (indoraptor-sounds.zip; five unique clips, three duplicates)."""
import subprocess, numpy as np, wave
SR=44100; D='/home/claude/indo_upload/x/'; OUT='/home/claude/indo_upload/out/'
SRC={'A':'indoraptor-roar.mp3','B':'indoraptor-roar-02.mp3','C':'indoraptor-roar-03.mp3','D':'indoraptor-roar_iHtaWCw.mp3','E':'indoraptor.mp3'}

def load(k, st=0.0, en=None, pf=1.0, flt=''):
    dur=f"-t {en-st:.3f}" if en else ""
    subprocess.run(f"ffmpeg -v error -y -ss {st} {dur} -i '{D+SRC[k]}' -af '{flt}asetrate={int(SR*pf)},aresample={SR}' -ac 1 /tmp/_iv.wav",shell=True,check=True)
    w=wave.open('/tmp/_iv.wav'); a=np.frombuffer(w.readframes(w.getnframes()),np.int16).astype(float)/32768; w.close()
    # trim leading / trailing near-silence
    idx=np.where(np.abs(a)>0.01)[0]
    return a[max(0,idx[0]-200):idx[-1]+200] if len(idx) else a

def save(a, name, fo=0.15, peak=-1.0):
    fi=int(0.008*SR); a=a.copy(); a[:fi]*=np.linspace(0,1,fi)
    n=min(len(a)-1,int(fo*SR)); a[-n:]*=np.linspace(1,0,n)**1.5
    a*=10**(peak/20)/max(1e-6,np.abs(a).max())
    w=wave.open('/tmp/_ivo.wav','w'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((a*32767).astype(np.int16).tobytes()); w.close()
    subprocess.run(f"ffmpeg -v error -y -i /tmp/_ivo.wav -c:a libvorbis -q:a 6 {OUT}{name}.ogg",shell=True,check=True)
    print(name, f"{len(a)/SR:.2f}s")

save(load('A'),'roar1',0.3); save(load('B'),'roar2',0.3); save(load('C',0,1.9),'roar3',0.4); save(load('D'),'roar4',0.3)
save(load('E'),'snarl1',0.15); save(load('D',0,1.1,0.95),'snarl2',0.3)
save(load('E',0.08,0.55),'attack1',0.1); save(load('C',0.08,0.6),'attack2',0.12); save(load('A',0.08,0.6),'attack3',0.12)
save(load('E',0.1,0.75,1.12),'hurt1',0.12); save(load('B',0.1,0.7,1.1),'hurt2',0.12); save(load('D',0,0.6,1.12),'hurt3',0.12)
save(load('C',0,None,0.88),'death1',0.8)
save(load('D',0,None,0.78,'lowpass=f=2500,'),'growl1',0.4,-4.0); save(load('A',1.3,2.5,0.8,'lowpass=f=2500,'),'growl2',0.4,-4.0)
save(load('B',1.2,2.4,0.82,'lowpass=f=2500,'),'growl3',0.4,-4.0)
save(load('E',0,None,1.75,'highpass=f=300,'),'chirp1',0.1,-3.0); save(load('D',0,0.8,1.8,'highpass=f=300,'),'chirp2',0.1,-3.0)
