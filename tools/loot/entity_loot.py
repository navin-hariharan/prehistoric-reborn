"""Writes data/prehistoricreborn/loot_table/entities/<id>.json for the animals listed here (the ones that had no drop
table before 2.0.0), in the same format as the hand-written tables: one pool per item, uniform counts, meat cooked
when the animal dies burning. Sized like the existing tables (T. rex: beef 7-14, bone 4-8, leather 2-5).

    python3 tools/loot/entity_loot.py          (re-run after editing DROPS; it never touches the other tables)
"""
import json
import os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..',
                   'shared/resources/data/prehistoricreborn/loot_table/entities')
MEAT = {'beef', 'chicken', 'cod', 'salmon', 'mutton', 'porkchop', 'rabbit'}

SAUROPOD_XL = [('beef', 16, 32), ('bone', 6, 12), ('bone_block', 0, 2)]
SAUROPOD_L = [('beef', 12, 24), ('bone', 5, 10), ('bone_block', 0, 1)]
HADROSAUR = [('beef', 6, 12), ('bone', 3, 6), ('leather', 1, 3)]

DROPS = {
    # sauropods
    'patagotitan': SAUROPOD_XL, 'dreadnoughtus': SAUROPOD_XL,
    'brachiosaurus': SAUROPOD_L, 'brontosaurus': SAUROPOD_L, 'apatosaurus': SAUROPOD_L, 'diplodocus': SAUROPOD_L,
    'mamenchisaurus': SAUROPOD_L, 'camarasaurus': [('beef', 10, 20), ('bone', 5, 9), ('bone_block', 0, 1)],
    'nigersaurus': [('beef', 6, 12), ('bone', 3, 6)],
    # big hunters
    'giganotosaurus': [('beef', 8, 15), ('bone', 4, 9), ('leather', 2, 5)],
    'spinosaurus': [('beef', 6, 12), ('bone', 4, 8), ('leather', 2, 4), ('cod', 0, 2), ('salmon', 0, 2)],
    'suchomimus': [('beef', 4, 9), ('bone', 3, 6), ('leather', 1, 3), ('cod', 0, 2), ('salmon', 0, 2)],
    'allosaurus': [('beef', 5, 10), ('bone', 3, 7), ('leather', 2, 4)],
    'metriacanthosaurus': [('beef', 4, 9), ('bone', 3, 6), ('leather', 1, 3)],
    'carnotaurus': [('beef', 4, 8), ('bone', 2, 5), ('leather', 1, 3)],
    'majungasaurus': [('beef', 4, 8), ('bone', 2, 5), ('leather', 1, 3)],
    'ceratosaurus': [('beef', 3, 7), ('bone', 2, 5), ('leather', 1, 3)],
    'therizinosaurus': [('beef', 5, 10), ('bone', 3, 6), ('feather', 2, 5)],
    'herrerasaurus': [('beef', 1, 3), ('bone', 1, 2), ('leather', 0, 1)],
    # small hunters
    'velociraptor': [('chicken', 1, 2), ('bone', 0, 2), ('feather', 0, 2)],
    'microraptor': [('feather', 1, 3), ('bone', 0, 1)],
    'compsognathus': [('chicken', 0, 1), ('bone', 0, 1)],
    'gallimimus': [('chicken', 1, 3), ('feather', 0, 2), ('bone', 0, 2)],
    'hypsilophodon': [('chicken', 0, 1), ('bone', 0, 1)],
    # horned and armoured
    'triceratops': [('beef', 8, 16), ('bone', 4, 8), ('leather', 2, 4)],
    'styracosaurus': [('beef', 6, 12), ('bone', 3, 7), ('leather', 1, 3)],
    'chasmosaurus': [('beef', 6, 12), ('bone', 3, 7), ('leather', 1, 3)],
    'sinoceratops': [('beef', 6, 12), ('bone', 3, 7), ('leather', 1, 3)],
    'protoceratops': [('beef', 1, 2), ('bone', 0, 2)],
    'microceratus': [('beef', 0, 1), ('bone', 0, 1)],
    'pachycephalosaurus': [('beef', 2, 5), ('bone', 1, 3)],
    'stygimoloch': [('beef', 1, 3), ('bone', 1, 2)],
    'ankylosaurus': [('beef', 6, 12), ('bone', 3, 6), ('armadillo_scute', 1, 3)],
    'stegosaurus': [('beef', 8, 14), ('bone', 4, 7), ('leather', 1, 3)],
    # duckbills
    'edmontosaurus': HADROSAUR, 'parasaurolophus': HADROSAUR, 'corythosaurus': HADROSAUR,
    'lambeosaurus': HADROSAUR, 'iguanodon': HADROSAUR, 'maiasaura': [('beef', 5, 10), ('bone', 3, 6), ('leather', 1, 3)],
    # fliers
    'quetzalcoatlus': [('bone', 2, 5), ('leather', 1, 3)],
    'pteranodon': [('bone', 1, 2), ('leather', 0, 1), ('cod', 0, 1)],
    'cearadactylus': [('bone', 0, 2), ('cod', 0, 1)],
    'ludodactylus': [('bone', 0, 2), ('leather', 0, 1)],
    'dimorphodon': [('bone', 0, 1)],
    # Ice Age and other mammals, synapsids
    'mammoth': [('beef', 10, 18), ('leather', 4, 8), ('bone', 4, 8), ('white_wool', 2, 5)],
    'paraceratherium': [('beef', 12, 20), ('leather', 4, 8), ('bone', 4, 8)],
    'deinotherium': [('beef', 10, 16), ('leather', 4, 7), ('bone', 4, 7)],
    'elasmotherium': [('beef', 6, 12), ('leather', 3, 6), ('bone', 2, 5)],
    'arsinoitherium': [('beef', 6, 12), ('leather', 3, 5), ('bone', 2, 5)],
    'megatherium': [('beef', 6, 12), ('leather', 3, 6), ('bone', 3, 6)],
    'smilodon': [('beef', 2, 4), ('leather', 1, 3), ('bone', 1, 3)],
    'dimetrodon': [('beef', 1, 3), ('leather', 0, 2), ('bone', 1, 2)],
    # sea
    'mosasaurus': [('cod', 3, 7), ('salmon', 1, 3), ('bone', 3, 7)],
    'livyatan': [('cod', 4, 8), ('salmon', 2, 4), ('bone', 5, 10), ('bone_block', 0, 1)],
    'dunkleosteus': [('cod', 2, 5), ('bone', 1, 3), ('prismarine_shard', 0, 2)],
}


def pool(item, lo, hi):
    e = {'type': 'minecraft:item', 'name': 'minecraft:' + item,
         'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}]}
    if item in MEAT:
        e['functions'].append({'function': 'minecraft:furnace_smelt', 'conditions': [
            {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'flags': {'is_on_fire': True}}}]})
    return {'rolls': 1, 'entries': [e]}


def main():
    for sp, items in sorted(DROPS.items()):
        d = {'type': 'minecraft:entity', 'pools': [pool(*i) for i in items]}
        open(os.path.join(OUT, sp + '.json'), 'w').write(json.dumps(d, indent=2) + '\n')
    print(len(DROPS), 'tables written')


if __name__ == '__main__':
    main()
