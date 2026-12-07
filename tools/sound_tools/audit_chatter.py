"""Audit how often every animal makes VOICE sounds (calls, grunts, roars) - the "it keeps screaming" check.

Usage (from the repository root):
    python3 tools/sound_tools/audit_chatter.py              the table, worst offenders first
    python3 tools/sound_tools/audit_chatter.py lystrosaurus  one animal in detail (mapping, every call site)
    python3 tools/sound_tools/audit_chatter.py --sites      every voice call site that sits on a timer (loop risks)
    python3 tools/sound_tools/audit_chatter.py --check      exit 1 if an animal is over the targets
    python3 tools/sound_tools/audit_chatter.py --acoustic   each ambient's recordings against the animal's loud call
    python3 tools/sound_tools/audit_chatter.py --json       the table as JSON (to compare two versions)

It reads the Java (it does not run the game) and models the shared schedulers with the numbers it finds in them:

- ambient sound: vanilla Mob.baseTick plays it when random.nextInt(1000) < ambientSoundTime++, then sets
  ambientSoundTime = -getAmbientSoundInterval(): mean gap = interval + E[wait] (E[wait] ~ 40 ticks, computed below).
  With the voice gate (entity/sound/VoiceGate.java) the interval, the volume and the herd damping come from there.
- IndominusIdleActionGoal (standing idle): its cooldown, its 1-in-N start chance and its pick() pool (16 actions).
- IndominusSocialGoal (greetings: CHIRP, the other's CHIRP, RUMBLE), IndominusRestGoal (RUMBLE / YAWN),
  the feeding cycle (FeedingCycle: per 100-tick meal 2 TEAR, 7 CHEW, 1 SWALLOW), the hadrosaurs' contact calls and
  the sauropods' herd song.
- soundFor(IndominusAction): which action makes which sound, resolved up the class chain; a sound is a VOICE unless
  it is a footfall, a dig, a crunch, a sniff, a breath ... (NON_VOICE below; vanilla minecraft: sounds are not voices).
- every other playSound / playLocalSound / playAction call site, with the condition and the timer that drives it
  (tickCount % N, nextInt(N) == 0, cooldown = A + nextInt(B)) - an upper bound for the ones in tick methods.

Scenarios (voice sounds per minute for ONE adult unless said):
  idle   standing about, nothing to do          graze  feeding continuously (plants / a carcass)
  herd   per animal in a herd of 10 (ambient damped by the herd rule; social greetings; contact calls; songs)
  herd10 the herd of 10 together                sleep  asleep (ambient + rest-goal noises)
"""
import json
import math
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
JAVA = os.path.join(ROOT, 'versions', '1.21.1', 'common', 'src', 'main', 'java', 'com', 'prehistoricreborn')
ENT = os.path.join(JAVA, 'entity')
SOUNDS_JSON = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'sounds.json')

# the last part of an event name that is not a voice (kept in step with VoiceGate.NON_VOICE in the Java)
NON_VOICE = {'step', 'step_far', 'step_run', 'dig', 'crunch', 'sniff', 'snuffle', 'breath', 'pant', 'snort', 'gulp',
             'lick', 'peck', 'clack', 'click', 'claw_tap', 'scrape', 'flap', 'swim', 'dive', 'blow', 'spray', 'tongue',
             'heartbeat', 'sneeze', 'rattle', 'spine', 'armour', 'club', 'ram', 'stab', 'grip', 'lash', 'shove',
             'headslap', 'snap', 'spit', 'pin', 'spar', 'stand', 'feed', 'beep', 'cough', 'death_roll', 'charge'}
# soft voices: allowed for idle actions? no - but counted separately ("soft") from the loud calls
LOUD = {'call', 'roar', 'alarm', 'bellow', 'screech', 'trumpet', 'mate_call', 'mate', 'warcry', 'water_call',
        'display', 'threat', 'hiss', 'snarl', 'infrasound', 'thunder', 'colony', 'contact', 'bray', 'croak', 'mourn'}

TICKS_PER_MIN = 1200.0


# ============================================================================================== java reading

def read(path):
    with open(path, encoding='utf-8') as f:
        return f.read()


def strip_comments(t):
    t = re.sub(r'/\*.*?\*/', lambda m: '\n' * m.group(0).count('\n'), t, flags=re.S)
    return re.sub(r'//[^\n]*', '', t)


class JClass:
    def __init__(self, name, path):
        self.name, self.path = name, path
        self.raw = read(path)
        self.text = strip_comments(self.raw)
        m = re.search(r'\bclass\s+' + name + r'\b[^{]*?\bextends\s+([\w.]+)', self.text)
        self.parent = m.group(1).split('.')[-1] if m else None

    def method(self, name, params=r'[^)]*'):
        """(body, start line) of the method, or None."""
        m = re.search(r'\b' + name + r'\s*\(' + params + r'\)\s*(?:throws [\w, .]+)?\{', self.text)
        if not m:
            return None
        i, depth = m.end(), 1
        while depth and i < len(self.text):
            depth += {'{': 1, '}': -1}.get(self.text[i], 0)
            i += 1
        return self.text[m.end():i - 1], self.text.count('\n', 0, m.start()) + 1

    def methods(self):
        """(name, body, first line, last line) of every method-like block."""
        out = []
        for m in re.finditer(r'\n\s+(?:@\w+\s+)*(?:(?:public|protected|private|static|final|synchronized)\s+)*'
                             r'(?:<[^>]+>\s*)?[\w.<>\[\], ?]+\s+(\w+)\s*\([^;{)]*\)\s*(?:throws [\w, .]+)?\{', self.text):
            i, depth = m.end(), 1
            while depth and i < len(self.text):
                depth += {'{': 1, '}': -1}.get(self.text[i], 0)
                i += 1
            out.append((m.group(1), self.text[m.end():i - 1], self.text.count('\n', 0, m.start()) + 2,
                        self.text.count('\n', 0, i) + 1))
        return out


def load_classes():
    classes = {}
    for d, _, files in os.walk(ENT):
        for f in files:
            if f.endswith('.java'):
                classes[f[:-5]] = JClass(f[:-5], os.path.join(d, f))
    return classes


def mod_sounds():
    t = read(os.path.join(JAVA, 'registry', 'ModSounds.java'))
    return dict(re.findall(r'\b([A-Z0-9_]+)\s*=\s*register\("([^"]+)"\)', t))


def vanilla_sounds():
    t = read(os.path.join(JAVA, 'registry', 'VanillaSounds.java'))
    return {k: 'minecraft:' + v for k, v in re.findall(r'\b([A-Z0-9_]+)\s*=\s*"([^"]+)"', t)}


def entities():
    """entity id -> (class, width)"""
    t = read(os.path.join(JAVA, 'registry', 'ModEntities.java'))
    out = {}
    for m in re.finditer(r'register\("([a-z_]+)",\s*\(\)\s*->\s*EntityType\.Builder\.of\(([\w.]+)::new.*?\.sized\(([\d.]+)F?,\s*([\d.]+)F?\)',
                         t, re.S):
        out[m.group(1)] = (m.group(2).split('.')[-1], float(m.group(3)))
    return out


# ============================================================================================== the model

class World:
    def __init__(self):
        self.cls = load_classes()
        self.ms = mod_sounds()
        self.vs = vanilla_sounds()
        self.actions = re.findall(r'^\s{4}([A-Z_]+)\(', read(os.path.join(ENT, 'IndominusAction.java')), re.M)
        self.gate = self.read_gate()
        self.idle = self.read_idle_goal()
        self.social = self.read_social_goal()
        self.rest = self.read_rest_goal()
        self.meal = self.read_meal()
        self.song = self.read_song()
        self.contact = self.read_contact()

    # ---- the shared schedulers, numbers read from their code

    def read_gate(self):
        p = os.path.join(ENT, 'sound', 'VoiceGate.java')
        if not os.path.exists(p):
            return None
        t = strip_comments(read(p))
        g = {k: float(v) for k, v in re.findall(r'static final (?:int|float|double|long) ([A-Z_]+)\s*=\s*([\d.]+)', t)}
        g['QUIET'] = set(re.findall(r'IndominusAction\.([A-Z_]+)', re.search(r'QUIET_ACTIONS[^;]*;', t, re.S).group(0)))
        g['CALL'] = set(re.findall(r'IndominusAction\.([A-Z_]+)', re.search(r'CALL_ACTIONS[^;]*;', t, re.S).group(0)))
        return g

    def read_idle_goal(self):
        c = self.cls['IndominusIdleActionGoal']
        cu = c.method('canUse')[0]
        chance = int(re.search(r'nextInt\((\d+)\)\s*==\s*0', cu).group(1))
        st = c.method('stop')[0]
        a, b = map(int, re.search(r'cooldown\s*=\s*(\d+)\s*\+[^;]*nextInt\((\d+)\)', st).groups())
        pick = c.method('pick')[0]
        pool = re.search(r'\{(.*?)\};', pick, re.S).group(1)
        entries = [e.strip() for e in pool.split(',') if e.strip()]

        def resolve(e, baby, night):
            m = re.match(r'(baby|night)\s*\?\s*IndominusAction\.(\w+)\s*:\s*IndominusAction\.(\w+)', e)
            if m:
                flag = baby if m.group(1) == 'baby' else night
                return m.group(2) if flag else m.group(3)
            return re.search(r'IndominusAction\.(\w+)', e).group(1)
        return {'chance': chance, 'cooldown': a + b / 2.0, 'pool': entries, 'resolve': resolve}

    def read_social_goal(self):
        c = self.cls['IndominusSocialGoal']
        a, b = map(int, re.search(r'cooldown\s*=\s*(\d+)\s*\+[^;]*nextInt\((\d+)\)', c.method('stop')[0]).groups())
        chance = int(re.search(r'nextInt\((\d+)\)\s*!=\s*0', c.method('canUse')[0]).group(1))
        return {'period': a + b / 2.0 + chance}

    def read_rest_goal(self):
        c = self.cls['IndominusRestGoal']
        tk = c.method('tick')[0]
        n = int(re.search(r'ticks\s*%\s*(\d+)', tk).group(1))
        ch = re.search(r'nextInt\((\d+)\)\s*==\s*0', tk)
        return {'period': n * (int(ch.group(1)) if ch else 1)}

    def read_meal(self):
        t = strip_comments(read(os.path.join(ENT, 'herbivore', 'FeedingCycle.java')))
        length = int(re.search(r'LENGTH\s*=\s*(\d+)', t).group(1))
        bites = len(re.search(r'BITES\s*=\s*\{([^}]*)\}', t).group(1).split(','))
        chews = len(re.search(r'CHEWS\s*=\s*\{([^}]*)\}', t).group(1).split(','))
        return {'length': length, 'TEAR': bites, 'CHEW': chews, 'SWALLOW': 1}

    def read_song(self):
        c = self.cls['SauropodDinosaur']
        a, b = map(int, re.search(r'songCooldown\s*=\s*(\d+)\s*\+[^;]*nextInt\((\d+)\)', c.method('sing')[0]).groups())
        ts = c.method('tickSong')[0]
        m = re.search(r'nextInt\(twilight \? (\d+) : (\d+)\)', ts)
        day = int(m.group(2))
        ans = re.search(r'MAX_ANSWERS\s*=\s*(\d+)', c.text)
        hush = re.search(r'HERD_SONG_GAP\s*=\s*(\d+)', c.text)
        return {'cooldown': a + b / 2.0, 'day_chance': day, 'answers': int(ans.group(1)) if ans else None,
                'herd_gap': int(hush.group(1)) if hush else 0}

    def read_contact(self):
        c = self.cls['HadrosaurDinosaur']
        tc = c.method('tickCalls')[0]
        a, b = map(int, re.search(r'contactCooldown\s*=\s*(\d+)\s*\+[^;]*nextInt\((\d+)\)', tc).groups())
        ch = re.search(r'random\.nextInt\((\d+)\)\s*==\s*0', tc)
        return {'period': a + b / 2.0, 'chance': 1.0 / int(ch.group(1)) if ch else 1.0,
                'answers': 'answerIn' in tc}

    # ---- classes

    def chain(self, name):
        out = []
        while name in self.cls:
            out.append(self.cls[name])
            name = self.cls[name].parent
        return out

    def find(self, chain, method, params=r'[^)]*'):
        for c in chain:
            m = c.method(method, params)
            if m:
                return c, m[0], m[1]
        return None, None, None

    # ---- sounds

    def events_in(self, expr, chain, depth=0):
        """Sound event names an expression can give: ModSounds.X, VanillaSounds.X, this.someSound() resolved."""
        evs = []
        for f in re.findall(r'ModSounds\.([A-Z0-9_]+)', expr):
            evs.append(self.ms.get(f, f))
        for f in re.findall(r'VanillaSounds\.([A-Z0-9_]+)', expr):
            evs.append(self.vs.get(f, f))
        for f in re.findall(r'SoundEvents\.([A-Z0-9_]+)', expr):
            evs.append('minecraft:' + f.lower())
        if depth < 3:
            for f in re.findall(r'this\.(\w+Sound)\(\)', expr):
                c, body, _ = self.find(chain, f, r'')
                if body:
                    evs += self.events_in(body, chain, depth + 1)
        return list(dict.fromkeys(evs))

    @staticmethod
    def is_voice(ev):
        if ev.startswith('minecraft:') or ':' in ev and not ev.startswith('prehistoricreborn'):
            return False
        return ev.split('.')[-1] not in NON_VOICE

    @staticmethod
    def is_loud(ev):
        return World.is_voice(ev) and ev.split('.')[-1] in LOUD

    def sound_for(self, chain):
        """action -> (events, adult events) resolved up the chain."""
        out = {}
        for a in self.actions:
            for c in chain:
                m = c.method('soundFor', r'IndominusAction action')
                if not m:
                    continue
                body = m[0]
                hit = None
                for cm in re.finditer(r'case\s+([A-Z_,\s]+?)\s*->\s*(.*?);\s*\n', body, re.S):
                    if a in [x.strip() for x in cm.group(1).split(',')]:
                        hit = cm.group(2)
                        break
                if hit is None:
                    d = re.search(r'default\s*->\s*(.*?);', body, re.S)
                    if d and 'super.soundFor' in d.group(1):
                        continue
                    hit = d.group(1) if d else 'null'
                out[a] = (self.events_in(hit, chain), self.adult_events(hit, chain))
                break
            else:
                out[a] = ([], [])
        return out

    def adult_events(self, expr, chain):
        """The events an adult gets: drop the `isBaby() ? X :` branch."""
        e = re.sub(r'this\.isBaby\(\)\s*\?\s*[^:]+:', '', expr)
        return self.events_in(e, chain)


# ============================================================================================== per animal

def mean_ambient_gap(interval):
    """E[ticks between ambient sounds]: interval ticks, then each tick t (0, 1, ...) a chance (t+1)/1000."""
    e, surv, t = 0.0, 1.0, 0
    while surv > 1e-9 and t < 1000:
        p = min(1.0, (t + 1) / 1000.0)
        e += surv * p * (t + 1)
        surv *= 1 - p
        t += 1
    return interval + e


def literal_ints(body):
    return [int(x) for x in re.findall(r'\breturn\b[^;]*?(\d+)', body)] + \
           [int(x) for x in re.findall(r'\?\s*(\d+)\s*:\s*(\d+)', body) for x in x]


def gate_interval(w, eid, width, chain, baby=False):
    g = w.gate
    names = [c.name for c in chain]
    herb = 'SmallPetDinosaur' in names or eats_plants(chain)              # (VoiceGate: SmallPetDinosaur || isHerbivore())
    if 'SauropodDinosaur' in names or width >= g['GIANT_WIDTH']:
        base = g['GIANT_INTERVAL']
    elif 'MarineAnimal' in names or 'SeaMountAnimal' in names:
        base = g['MARINE_INTERVAL']
    elif width < g['SMALL_WIDTH']:
        base = g['SMALL_INTERVAL'] if herb else g['SMALL_PREDATOR_INTERVAL']
    else:
        base = g['HERBIVORE_INTERVAL'] if herb else g['PREDATOR_INTERVAL']
    return base * (g['BABY_SCALE'] if baby else 1.0)


def eats_plants(chain):
    for c in chain:
        m = c.method('isHerbivore', r'')
        if m:
            return 'true' in m[0]
    return False


def herb_like(chain):
    names = [c.name for c in chain]
    return any(n in ('HerbivoreDinosaur', 'SmallPetDinosaur', 'SauropodDinosaur') for n in names)


def analyse(w, eid, cname, width):
    chain = w.chain(cname)
    names = [c.name for c in chain]
    r = {'id': eid, 'class': cname, 'chain': names, 'width': width}

    # ---- ambient interval
    c, body, line = w.find(chain, 'getAmbientSoundInterval', r'')
    gated = w.gate is not None and 'VoiceGate' in (body or '')
    if gated:
        scale_c, scale_b, _ = w.find(chain, 'chattiness', r'')
        scale = 1.0
        if scale_b and scale_c.name != 'IndominusRex':
            nums = [float(x) for x in re.findall(r'(\d+(?:\.\d+)?)F', scale_b)]
            scale = max(nums) if nums else 1.0           # the chattiest case
        r['interval'] = gate_interval(w, eid, width, chain) / scale
        r['interval_src'] = 'VoiceGate' + (f' / chattiness {scale:g} ({scale_c.name})' if scale != 1.0 else '')
    else:
        nums = literal_ints(body)
        r['interval'] = float(min(nums)) if nums else 80.0      # the chattiest case
        r['interval_src'] = f'{c.name}:{line}' + (f' ({"/".join(map(str, nums))})' if len(nums) > 1 else '')
    r['ambient_gap'] = mean_ambient_gap(r['interval'])

    # ---- ambient sound
    c, body, line = w.find(chain, 'getAmbientSound', r'')
    r['ambient_events'] = w.events_in(body or '', chain)
    r['ambient_adult'] = w.adult_events(body or '', chain)
    r['ambient_src'] = f'{c.name}:{line}'
    # does it stay quiet asleep? (the base returns null in SLEEP; an override that never asks super may not)
    sleep_voice = False
    for cc in chain:
        m = cc.method('getAmbientSound', r'')
        if not m:
            continue
        b = m[0]
        sl = re.search(r'if\s*\(this\.isSleeping\(\)[^;]*;', b)
        if sl:
            sleep_voice = any(w.is_voice(e) for e in w.events_in(sl.group(0), chain))
            break
        if 'super.getAmbientSound()' in b:
            continue
        if cc.name == 'IndominusRex':
            sleep_voice = False
        else:
            sleep_voice = 'SLEEP' not in b and 'isSleeping' not in b
        break
    r['sleep_ambient_voice'] = sleep_voice
    r['ambient_voice'] = any(w.is_voice(e) for e in r['ambient_adult'])
    # the softer everyday sound (a breath, a low growl / rumble) played instead of the ambient call most times
    c, body, line = w.find(chain, 'softAmbientSound', r'')
    r['soft'], r['soft_share'] = [], 0.0
    if body:
        if c.name == 'IndominusRex':
            soft = w.events_in(body, chain) if cname == 'IndominusRex' else []
        else:
            soft = w.events_in(body, chain)
        if soft:
            _, sb, _ = w.find(chain, 'softAmbientShare', r'')
            r['soft'] = soft
            r['soft_share'] = float(re.search(r'([\d.]+)F', sb).group(1)) if sb else 0.0

    # ---- volume
    c, body, line = w.find(chain, 'getSoundVolume', r'')
    vols = [float(x) for x in re.findall(r'(\d+(?:\.\d+)?)F', body or '')]
    r['volume'] = max(vols) if vols else 1.0
    c2, body2, _ = w.find(chain, 'playAmbientSound', r'')
    r['ambient_volume'] = r['volume']
    if body2 and 'VoiceGate' in body2:
        r['ambient_volume'] = ambient_volume(w, width, chain)

    # ---- the action -> sound map
    sf = w.sound_for(chain)
    r['sound_for'] = sf

    def voice(a, adult=True):
        evs = sf.get(a, ([], []))[1 if adult else 0]
        v = any(w.is_voice(e) for e in evs)
        if v and w.gate is not None:
            if a in w.gate['QUIET']:
                return False                                   # idle actions make no voice sound
        return v
    r['voice_actions'] = sorted(a for a in sf if voice(a))
    r['raw_voice_actions'] = sorted(a for a in sf if any(w.is_voice(e) for e in sf[a][1]))

    # ---- the scenarios
    amb = TICKS_PER_MIN / r['ambient_gap'] if r['ambient_voice'] else 0.0
    if r['soft'] and not any(w.is_voice(e) for e in r['soft']):
        amb *= 1.0 - r['soft_share']                              # a breath most times: not a voice
    g = w.gate
    # the calm-call budget (VoiceGate.callGap): after any voice sound no calm call for `gap` ticks - a dead time,
    # so attempts at rate x a minute give x / (1 + x * gap) calls
    gap = max(g['CALL_GAP_IDLE'], r['interval'] * g['CALL_GAP_SHARE']) / TICKS_PER_MIN if g else 0.0

    def budget(calm, free=0.0):
        """calls a minute: `calm` attempts rationed by the gap (the ambient counts in it), `free` ones not."""
        return calm / (1.0 + calm * gap) + free

    # standing idle: the idle-action goal (cooldown, 1 in N start, its pool of 16)
    ig = w.idle
    period = ig['cooldown'] + ig['chance'] + 40.0                 # (+ the action itself, ~40 ticks)
    pool = [ig['resolve'](e, False, False) for e in ig['pool']]
    idle_calls = TICKS_PER_MIN / period * sum(1 for a in pool if voice(a)) / len(pool)
    r['idle'] = budget(amb + idle_calls)
    # grazing / eating continuously: the meal cycle's TEAR, CHEW, SWALLOW
    m = w.meal
    graze_voice = TICKS_PER_MIN / m['length'] * sum(m[a] for a in ('TEAR', 'CHEW', 'SWALLOW') if voice(a))
    r['graze'] = budget(amb, graze_voice) if g else amb + graze_voice
    r['graze_detail'] = [a for a in ('TEAR', 'CHEW', 'SWALLOW') if voice(a)]
    # resting (IndominusRestGoal: RUMBLE / YAWN now and then) and asleep (the ambient is silent in SLEEP unless a
    # species' getAmbientSound says otherwise; calm calls are never made asleep with the gate)
    rest_calls = TICKS_PER_MIN / w.rest['period'] * ((voice('RUMBLE') + voice('YAWN')) / 2.0)
    r['rest'] = budget(amb + rest_calls)
    r['sleep'] = TICKS_PER_MIN / r['ambient_gap'] if r['sleep_ambient_voice'] else 0.0
    # in a herd of 10: the ambient damped by the herd rule; greetings; contact calls; songs
    n = 9
    damp = 1.0 / (1.0 + g['HERD_DAMPING'] * n) if g else 1.0
    greet = voice('CHIRP') + voice('RUMBLE') + voice('CHIRP')
    if g:
        greet = min(greet, 1)                                     # the answers fall inside the herd hush
    social = TICKS_PER_MIN / w.social['period'] * (2.0 / 3.0) * greet
    calm = amb * damp + idle_calls * (damp if g else 1.0) + social
    free = 0.0
    if 'HadrosaurDinosaur' in names:
        ct = w.contact
        calls = TICKS_PER_MIN / ct['period'] * ct['chance']
        calm += calls
        free += calls if ct['answers'] else 0.0                   # the leader answers (urgent)
    if 'SauropodDinosaur' in names:
        s = w.song
        answers = n if s['answers'] is None else min(n, s['answers'])
        # rounds: the herd is on cooldown after each; then any of the 10 may start (1 in day_chance a tick each)
        sgap = max(s['cooldown'], s['herd_gap']) + s['day_chance'] / 10.0
        free += TICKS_PER_MIN / sgap * (1 + answers) / 10.0
    per = budget(calm) if g else calm
    herd_calm = per * 10
    if g:                                                         # the herd hush: one calm call per HERD_HUSH ticks
        tau = g['HERD_HUSH'] / TICKS_PER_MIN
        herd_calm = herd_calm / (1.0 + herd_calm * tau)
    r['herd10'] = herd_calm + free * 10
    r['herd'] = r['herd10'] / 10

    # ---- every other call site
    r['sites'] = call_sites(w, chain)
    return r


def ambient_volume(w, width, chain):
    g = w.gate
    names = [c.name for c in chain]
    if 'SauropodDinosaur' in names or width >= g['GIANT_WIDTH']:
        return g['GIANT_AMBIENT_VOLUME']
    if width < g['SMALL_WIDTH']:
        return g['SMALL_AMBIENT_VOLUME']
    if width < g['LARGE_WIDTH']:
        return g['MEDIUM_AMBIENT_VOLUME']
    return g['LARGE_AMBIENT_VOLUME']


# methods that only run during an event (a fight, a display, being flipped, a hunt...): their timers are not idle loops
EVENT_METHODS = re.compile(r'fight|duel|contest|spar|courtship|display|standoff|flipped|grip|hold|threat|mob|pack|pride|'
                           r'lava|stumble|squabble|roaroff|ram|snap|leap|pounce|lure|mark|scatter|kin|sizeup|bluff|'
                           r'cornered|giveway|nest|carrion|glide|insects|forage|fishing|sprint|twilight|territory|dusk|'
                           r'kill|penram|music|musth|trek|mud|steal|snatch|guard|defend|play|stampede|thief|flee|alarm|'
                           r'bleat|carcass|rival|answer|scent|pairing|mood|chorus|herd|clan|hatchling', re.I)


def timer_of(lines, i):
    """(description, period in ticks, chance) of the timer driving the call site on line i (1-based)."""
    own = lines[i - 1]
    before = ' '.join(l.strip() for l in lines[max(0, i - 3):i - 1])
    after = ' '.join(l.strip() for l in lines[i:i + 3])
    before6 = ' '.join(l.strip() for l in lines[max(0, i - 7):i - 1])
    period, chance, desc = None, 1.0, []
    for ctx in (own, before):
        m = re.search(r'%\s*(\d+)\s*==', ctx)
        if m:
            period = float(m.group(1))
            desc.append(f'every {m.group(1)} ticks')
            break
    if period is None:
        for ctx in (own, before6, after):
            m = re.search(r'(?:[Cc]ooldown|In|Check)\s*=\s*(\d+)\s*\+[^;]*nextInt\((\d+)\)', ctx)
            if m:
                period = float(m.group(1)) + float(m.group(2)) / 2.0
                desc.append(f'cooldown {m.group(1)}+{m.group(2)}')
                break
    for ctx in (own, before):
        m = re.search(r'nextInt\((\d+)\)\s*(==|!=)\s*0', ctx)
        if m:
            n = float(m.group(1))
            chance = 1.0 / n if m.group(2) == '==' else 1.0 - 1.0 / n
            desc.append(f'1 in {m.group(1)}' if m.group(2) == '==' else f'{m.group(1) - 1 if False else int(n) - 1} in {m.group(1)}')
            break
        m = re.search(r'nextFloat\(\)\s*<\s*(0?\.\d+)F?', ctx)
        if m:
            chance = float(m.group(1))
            desc.append(f'chance {m.group(1)}')
            break
    if period is None and chance < 1.0:
        period = 1.0                                              # a chance every tick
    return ', '.join(desc), period, chance


def call_sites(w, chain, include_base=False):
    """Every playSound / playLocalSound / playAction in the animal's own classes: event, voice?, method, timer."""
    out = []
    for c in chain:
        if c.name in ('IndominusRex', 'MultipartAnimal') and not include_base:
            continue
        lines = c.text.split('\n')
        meths = c.methods()
        for i, ln in enumerate(lines, 1):
            if not re.search(r'\b(playSound|playLocalSound|playAction)\s*\(', ln):
                continue
            meth = next((m for m in reversed(meths) if m[2] <= i <= m[3]), None)
            mname = meth[0] if meth else '?'
            evs = w.events_in(ln, chain)
            act = re.search(r'IndominusAction\.([A-Z_]+)', ln)
            kind = 'action ' + act.group(1) if 'playAction' in ln and act else 'sound'
            gated = False
            if 'playAction' in ln and act:
                evs = w.sound_for(chain).get(act.group(1), ([], []))[1]
                if w.gate and act.group(1) in w.gate['QUIET']:
                    evs = [e for e in evs if not w.is_voice(e)]
                gated = bool(w.gate) and act.group(1) in w.gate['CALL'] and ', true)' not in ln
            voice = any(w.is_voice(e) for e in evs)
            timer, period, chance = timer_of(lines, i)
            ticky = bool(re.search(r'tick|aiStep', mname, re.I))
            rate = TICKS_PER_MIN / period * chance if ticky and period else None
            if rate is not None and gated:
                rate = min(rate, TICKS_PER_MIN / w.gate['CALL_GAP_IDLE'])
                timer += ' (VoiceGate)'
            inner = [re.search(r'class (\w+)', l).group(1) for l in lines[:i] if re.match(r'\s+(?:\w+ )*class \w+', l)]
            event = bool(EVENT_METHODS.search(mname) or inner and EVENT_METHODS.search(inner[-1]) or 'answerIn' in ln)
            out.append({'class': c.name, 'line': i, 'method': mname, 'kind': kind, 'events': evs, 'voice': voice,
                        'timer': timer, 'rate': rate, 'tick': ticky, 'event': event, 'gated': gated, 'code': ln.strip()[:140]})
    return out


# ============================================================================================== targets

def targets(w, r):
    """(idle, herd10, sleep) voice sounds a minute at most."""
    names = r['chain']
    width = r['width']
    if 'SauropodDinosaur' in names or width >= 3.5:
        idle = 1.3
    elif width < 0.9:
        idle = 3.0
    elif herb_like(w.chain(r['class'])):
        idle = 2.0
    else:
        idle = 1.6
    return idle, 8.0, 0.5


def flags(w, r):
    idle_t, herd_t, sleep_t = targets(w, r)
    f = []
    if r['idle'] > idle_t:
        f.append(f'idle {r["idle"]:.1f}>{idle_t:g}')
    if r['graze'] > idle_t:
        f.append(f'graze {r["graze"]:.1f}>{idle_t:g}')
    if r['herd10'] > herd_t:
        f.append(f'herd10 {r["herd10"]:.1f}>{herd_t:g}')
    if r['rest'] > idle_t:
        f.append(f'rest {r["rest"]:.1f}>{idle_t:g}')
    if r['sleep'] > sleep_t:
        f.append(f'sleep {r["sleep"]:.1f}')
    loud_idle = [a for a in r['voice_actions'] if w.gate is None and a in ('CHEW', 'TEAR', 'SWALLOW', 'LAP', 'NUZZLE', 'YAWN',
                                                                           'EGG_NUDGE', 'SCRATCH', 'SNIFF', 'GROOM')]
    if loud_idle:
        f.append('idle actions voiced: ' + ','.join(loud_idle))
    if r['ambient_volume'] > 1.5 and r['interval'] < 900:
        f.append(f'ambient vol {r["ambient_volume"]:g}')
    # (a calm chirp / rumble through the VoiceGate can't beat its call gap: not a loop)
    loops = [s for s in r['sites'] if s['voice'] and s['rate'] and s['rate'] > 2 and not s['event'] and not s['gated']]
    if loops:
        f.append(f'{len(loops)} idle timer site(s) over 2/min (--sites)')
    return f


def score(w, r):
    idle_t, herd_t, _ = targets(w, r)
    return max(r['idle'] / idle_t, r['graze'] / idle_t, r['rest'] / idle_t, r['herd10'] / herd_t)


def run(only=None, sites=False, check=False, as_json=False):
    w = World()
    rows = []
    for eid, (cname, width) in sorted(entities().items()):
        if cname not in w.cls or 'IndominusRex' not in [c.name for c in w.chain(cname)]:
            continue
        if only and eid != only:
            continue
        rows.append(analyse(w, eid, cname, width))
    if only:
        detail(w, rows[0])
        return 0
    rows.sort(key=lambda r: -score(w, r))
    if as_json:
        keys = ('id', 'ambient_gap', 'ambient_volume', 'idle', 'graze', 'rest', 'herd10', 'sleep')
        print(json.dumps([dict({k: r[k] for k in keys}, score=score(w, r), flags=flags(w, r)) for r in rows], indent=1))
        return 0
    print(f'voice gate: {"ON" if w.gate else "off"}   animals: {len(rows)}   (voice sounds per minute; herd10 = a herd of 10 together)')
    print(f'{"animal":22} {"amb s":>6} {"vol":>4} {"idle":>5} {"graze":>6} {"rest":>5} {"herd10":>7} {"sleep":>5}  voiced idle actions / flags')
    bad = 0
    for r in rows:
        f = flags(w, r)
        bad += bool([x for x in f if not x.startswith('ambient vol')])
        idle_voiced = [a for a in r['voice_actions'] if a in ('CHEW', 'TEAR', 'SWALLOW', 'LAP', 'NUZZLE', 'YAWN', 'EGG_NUDGE',
                                                              'SCRATCH', 'SNIFF', 'GROOM', 'SHAKE', 'LOOK_AROUND')]
        print(f'{r["id"]:22} {r["ambient_gap"] / 20:6.0f} {r["ambient_volume"]:4.1f} {r["idle"]:5.1f} {r["graze"]:6.1f} '
              f'{r["rest"]:5.1f} {r["herd10"]:7.1f} {r["sleep"]:5.1f}  {",".join(idle_voiced) or "-"}  {"; ".join(f)}')
    print(f'\n{bad} animal(s) over the targets')
    if sites:
        print('\nvoice call sites on a timer (an upper bound, per minute, assuming the condition holds):')
        for r in rows:
            for s in r['sites']:
                if s['voice'] and s['tick']:
                    rate = '' if s['rate'] is None else f'  ~{s["rate"]:.1f}/min'
                    rate += '  [event]' if s['event'] else ''
                    print(f'  {r["id"]:20} {s["class"]}:{s["line"]} {s["method"]}  {s["kind"]}  {s["timer"] or "?"}{rate}'
                          f'  {s["code"][:90]}')
    return 1 if check and bad else 0


# ============================================================================================== the recordings

def acoustic(eids):
    """Each animal's ambient event against its loud calls: mean length (s), loudness (RMS dBFS) and brightness
    (spectral centroid, Hz) of the recordings. An ambient that is as long, loud and bright as the call is a call."""
    import subprocess
    import numpy as np
    sounds = json.load(open(SOUNDS_JSON))
    base = os.path.join(os.path.dirname(SOUNDS_JSON), 'sounds')
    cache = {}

    def measure(name, vol=1.0):
        if name not in cache:
            path = os.path.join(base, name.split(':', 1)[1] + '.ogg')
            raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', '1', '-ar', '22050', '-f', 'f32le', '-'],
                                 capture_output=True, check=True).stdout
            x = np.frombuffer(raw, dtype=np.float32).astype(np.float64)
            a = np.abs(x)
            loud = x[a > a.max() * 0.03] if len(x) else x                 # the sounding part
            rms = 20 * math.log10(max(1e-9, float(np.sqrt(np.mean(loud ** 2))))) if len(loud) else -99
            spec = np.abs(np.fft.rfft(x[:22050 * 4])) if len(x) else np.zeros(2)
            freqs = np.fft.rfftfreq(min(len(x), 22050 * 4), 1 / 22050) if len(x) else np.zeros(2)
            cen = float((spec * freqs).sum() / max(1e-9, spec.sum()))
            cache[name] = (len(x) / 22050, rms, cen)
        d, rms, cen = cache[name]
        return d, rms + 20 * math.log10(vol), cen

    def event(ev):
        e = sounds.get(ev)
        if not e:
            return None
        ms = [measure(s if isinstance(s, str) else s['name'], 1.0 if isinstance(s, str) else s.get('volume', 1.0))
              for s in e['sounds']]
        return tuple(sum(m[i] for m in ms) / len(ms) for i in range(3))

    print(f'{"animal":22} {"ambient: len s / dB / Hz":>28} {"loudest call: len / dB / Hz":>34}  verdict')
    for eid in eids:
        amb = event(f'entity.{eid}.ambient')
        idle = event(f'entity.{eid}.idle')
        calls = [(k, event(f'entity.{eid}.{k}')) for k in ('call', 'roar', 'alarm', 'bellow')]
        calls = [(k, c) for k, c in calls if c]
        if not amb:
            continue
        k, c = max(calls, key=lambda kc: kc[1][1]) if calls else ('-', (0, -99, 0))
        callish = amb[1] > c[1] - 3 and amb[0] > 0.8 * c[0] if calls else amb[1] > -14 and amb[0] > 2.0
        used = idle or amb
        print(f'{eid:22} {amb[0]:9.1f} {amb[1]:6.1f} {amb[2]:7.0f}   {k:>7} {c[0]:5.1f} {c[1]:6.1f} {c[2]:7.0f}  '
              f'{"CALL-LIKE" if callish else "ok"}{"  (idle event: %.1f s, %.1f dB)" % (used[0], used[1]) if idle else ""}')


def detail(w, r):
    print(f'{r["id"]} ({" < ".join(r["chain"])}), width {r["width"]}')
    print(f'  ambient interval {r["interval"]:.0f} ticks [{r["interval_src"]}] -> one every {r["ambient_gap"] / 20:.1f} s')
    print(f'  ambient events {r["ambient_events"]} (adult {r["ambient_adult"]}) [{r["ambient_src"]}], volume {r["ambient_volume"]:g}'
          f' (other sounds {r["volume"]:g}); voices asleep: {r["sleep_ambient_voice"]}')
    if r['soft']:
        print(f'  soft idle sound {r["soft"]} instead of the ambient {r["soft_share"]:.0%} of the time')
    print(f'  voice sounds/min: idle {r["idle"]:.2f}  graze {r["graze"]:.2f} ({r["graze_detail"]})  rest {r["rest"]:.2f}  '
          f'herd {r["herd"]:.2f} (x10 {r["herd10"]:.1f})  sleep {r["sleep"]:.2f}')
    print('  soundFor (adult):')
    for a, (evs, adult) in r['sound_for'].items():
        if evs:
            tag = 'VOICE' if a in r['voice_actions'] else ('voice, gated' if a in r['raw_voice_actions'] else '')
            print(f'    {a:14} {", ".join(adult) or "-":60} {tag}')
    print('  call sites:')
    for s in r['sites']:
        print(f'    {s["class"]}:{s["line"]:<5} {s["method"]:22} {s["kind"]:22} {"VOICE" if s["voice"] else "     "} '
              f'{s["timer"]:18} {s["code"][:80]}')


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if '--acoustic' in sys.argv:
        acoustic([args[0]] if args else sorted(entities()))
        sys.exit(0)
    sys.exit(run(args[0] if args else None, '--sites' in sys.argv, '--check' in sys.argv, '--json' in sys.argv))
