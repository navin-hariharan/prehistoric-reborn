"""The guidebook's English text (lang keys guidebook.prehistoricreborn.*): the book's own labels and, for every
animal, the words in curated.py. tools/lab_art/data.py adds lang(DINOS) to en_us.json (so the lang file stays
generated), and gen.py uses the same keys in the per-animal data it writes.

Pure Python, no imports beyond curated.py, so data.py can load it cheaply.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import curated  # noqa: E402

NS = 'prehistoricreborn'
P = f'guidebook.{NS}'

UI = {
    'title': "The Paleontologist's Handbook",
    'diet.carnivore': 'Carnivore', 'diet.herbivore': 'Herbivore', 'diet.piscivore': 'Piscivore', 'diet.omnivore': 'Omnivore',
    'diet.insectivore': 'Insectivore',
    'temper.hostile': 'Hostile: attacks on sight', 'temper.wary': 'Wary: warns you off, or attacks when it has the upper hand',
    'temper.peaceful': 'Peaceful: only fights back', 'temper.skittish': 'Skittish: runs from you',
    'label.era': 'Era', 'label.drops': 'Drops', 'label.nothing': 'Nothing',
    'stat.health': 'Health: %s (%s hearts)', 'stat.attack': 'Attack damage: %s', 'stat.armor': 'Armour: %s',
    'stat.speed': 'Speed: %s', 'stat.speed.slow': 'slow', 'stat.speed.steady': 'steady', 'stat.speed.quick': 'quick',
    'stat.speed.fast': 'fast', 'stat.speed.very_fast': 'very fast',
    'size': '%s blocks long, %s tall', 'size.scale': 'To scale beside a player',
    'photo.tip': 'Click for a closer look',
    'page.profile': 'Profile', 'page.abilities': 'Abilities', 'page.skins': 'Skins', 'page.taming': 'Taming',
    'page.genetics': 'Genetics', 'page.formula': 'DNA Formula', 'page.reproduction': 'Reproduction', 'page.notes': 'Field Notes',
    'page.notes.more': 'The full chapter from the old handbook',
    'tame.no': 'Cannot be tamed.', 'tame.imprint': 'Cannot be tamed, but its young imprint on you.',
    'tame.partly': 'Imprints on you if you are close when it hatches.', 'tame.yes': 'Tameable.',
    'tame.ride': 'Tameable and rideable.', 'tame.carry': 'Cannot be tamed, but it carries those it trusts.',
    'badge.tameable': 'Tameable', 'badge.rideable': 'Rideable', 'badge.imprints': 'Imprints', 'badge.wild': 'Always wild',
    'tier.stage_1': 'Stage 1', 'tier.stage_2': 'Stage 2', 'tier.hybrid': 'Hybrid',
    'tier.stage_1.text': 'Minecraft animals only: the first things your lab can make.',
    'tier.stage_2.text': 'Needs the DNA of an animal you have hatched (sequence it first).',
    'tier.hybrid.text': 'A lab hybrid: mixes the DNA of animals you have already made.',
    'formula.discs': 'Mix 100 % DNA discs of each in the Hybridizer:',
    'formula.why': 'Why these genes:',
    'formula.lab': 'Extractor > Hybridizer > Synthesizer > Embryonic Machine > Calcification > Incubator',
    'repro.sexual': 'Males and females: a pair - one of each - breeds.',
    'repro.sex_changing': 'Males and females - and, with frog DNA in it, an all-female (or all-male) group can see one of them change sex.',
    'repro.asexual': 'No males or females: now and then an adult lays an egg on its own.',
    'repro.egg': 'The egg',
    'used_in': 'Its DNA is used for',
    'used_in.none': 'No other formula uses its DNA.',
    'parents': 'Made from',
    'index.page': '%s of %s',
    'search.title': 'Search', 'search.hint': 'Type a name...', 'search.none': 'Nothing found.', 'search.results': '%s found',
    'search.enter': 'Enter: open the first',
    'stamps.title': 'Stamps', 'stamps.hatched': 'Hatched', 'stamps.tamed': 'Tamed',
    'stamps.progress': 'Hatched %s of %s - tamed %s of %s',
    'stamps.help': 'Your advancements stamp this page: hatch every animal, tame every pet.',
    'stamps.unknown': 'Not yet recorded',
    'tab.lab': 'The Genetics Lab',
    'lab.title': 'The Genetics Lab', 'lab.chain': 'From blood to hatchling',
    'lab.formulas': 'Every Formula',
    'lab.step.1': 'DNA Extraction Syringe: a blood sample from a living creature.',
    'lab.step.2': 'DNA Extractor: blood sample + empty disc = a DNA disc.',
    'lab.step.3': 'DNA Sequencer: improve a disc to 100 %.',
    'lab.step.4': 'Hybridizer: the discs of a formula = the animal\'s DNA.',
    'lab.step.5': 'DNA Synthesizer: DNA disc + test tube + nucleotides = DNA.',
    'lab.step.6': 'Embryonic Machine: DNA + petri dish + syringe = an embryo.',
    'lab.step.7': 'Calcification Machine: embryo + egg = the animal\'s egg.',
    'lab.step.8': 'Incubator: up to five eggs on peat moss. Warm: male, cool: female.',
    'nav.back': 'Back', 'nav.next': 'Next', 'nav.close': 'Close', 'nav.contents': 'Contents',
    'tip.stamps': 'Stamps', 'tip.search': 'Search',
    'guide.intro': 'Pick a chapter. The tabs on the right open the animals, group by group; the ribbons below hold your stamps and a search.',
    'group.count': '%s animals',
}

VARIANT_NAMES = {   # skins that have no variant.prehistoricreborn.* name of their own
    'dilophosaurus.wild': 'Wild', 'distortus_rex.rebirth': 'Rebirth', 'indominus_rex.albino': 'Albino',
    'indominus_rex.black_edition': 'Black Edition', 'indominus_rex.classic_white': 'Classic White',
    'indominus_rex.desert': 'Desert', 'indominus_rex.jungle': 'Jungle', 'indominus_rex.jurassic_camo': 'Jurassic Camo',
    'indominus_rex.raven': 'Raven', 'indominus_rex.snow': 'Snow', 'indoraptor.prototype': 'Prototype',
    'moros.juvenile': 'Juvenile', 'mutadon.storm': 'Storm', 'oviraptor.female': 'Female', 'oviraptor.male': 'Male',
    'scorpios_rex.e750': 'E750', 'scorpios_rex.offspring': 'Offspring', 'tarbosaurus.juvenile': 'Juvenile',
    'tyrannosaurus_rex.adult_female': 'Adult Female', 'tyrannosaurus_rex.adult_male': 'Adult Male',
    'tyrannosaurus_rex.bite_marked': 'Bite-Marked', 'tyrannosaurus_rex.classic': 'Classic',
    'tyrannosaurus_rex.feathered': 'Feathered', 'tyrannosaurus_rex.juvenile': 'Juvenile',
    'vastatosaurus_rex.female': 'Female', 'vastatosaurus_rex.juvenile': 'Juvenile', 'vastatosaurus_rex.male': 'Male',
}

DIET_ICON = {'carnivore': 'diet_carnivore', 'herbivore': 'diet_herbivore', 'piscivore': 'diet_piscivore',
             'omnivore': 'diet_omnivore', 'insectivore': 'diet_carnivore'}


def tame_kind(id, tame_line):
    t = tame_line.lower()
    if id == 'titanosaurus':
        return 'carry'
    if t.startswith('cannot be tamed'):
        return 'imprint' if 'imprint' in t else 'no'
    if t.startswith('partly'):
        return 'partly'
    if 'saddle' in t or 'ride' in t:
        return 'ride'
    return 'yes'


def formula_why():
    """The comments after the formulas in genetics/HybridFormulas.java: why each animal's genes were chosen."""
    import re
    root = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
    src = open(os.path.join(root, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/genetics/HybridFormulas.java')).read()
    out = {}
    for m in re.finditer(r'add\("(\w+)", Tier\.\w+, [^;]+\);[ \t]*//([^\n]*)', src):
        w = m.group(2).strip()
        if not w or m.group(1) not in curated.ANIMALS:
            continue
        w = w[0].upper() + w[1:]
        out[m.group(1)] = w if w.endswith('.') else w + '.'
    return out


def lang(dinos, info=None):
    out = {f'{P}.ui.{k}': v for k, v in UI.items()}
    for k, v in VARIANT_NAMES.items():
        out[f'{P}.variant.{k}'] = v
    for id, a in curated.ANIMALS.items():
        k = f'{P}.{id}'
        out[f'{k}.summary'] = a['summary']
        out[f'{k}.era'] = a['era']
        out[f'{k}.when'] = a['when']
        out[f'{k}.where'] = a['where']
        out[f'{k}.flavour'] = a['flavour']
        taming = dinos[id][2]
        # the line above it already says "Cannot be tamed." / "Tameable..." - don't say it twice
        for lead in ('Cannot be tamed: ', 'Cannot be tamed - ', 'Cannot be tamed. '):
            if taming.startswith(lead) and len(taming) > len(lead):
                rest = taming[len(lead):]
                taming = rest[0].upper() + rest[1:]
        out[f'{k}.taming'] = taming
        egg = (info or {}).get(id + '_egg')
        out[f'{k}.egg'] = egg[0] if egg else 'Incubate it (Incubator, Peat Moss), or place it and let it hatch.'
        for i, f in enumerate(a['facts'], 1):
            out[f'{k}.fact.{i}'] = f
        for i, (_, name, text) in enumerate(a['abilities'], 1):
            out[f'{k}.ability.{i}.name'] = name
            out[f'{k}.ability.{i}.text'] = text
    for id, w in formula_why().items():
        out[f'{P}.{id}.why'] = w
    for id, w in formula_why().items():
        out[f'{P}.{id}.why'] = w
    return out
