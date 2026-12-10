#!/usr/bin/env python3
"""Convert Rats 1.20 structure .nbt (dutchrat_ship, baron_runway) to the 1.12 Template palette (names/props mapped)."""
import nbtlib, sys, os
from nbtlib import String, Compound, Int
SRC = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/main/resources/data/rats/structures')
DST = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/rats/structures')
KEEP = {'rats:pirat_door': ['facing', 'half', 'hinge', 'open'], 'rats:pirat_stairs': ['facing', 'half', 'shape'], 'rats:pirat_trapdoor': ['facing', 'half', 'open'],
        'rats:pirat_log': ['axis'], 'rats:pirat_wood': ['axis'], 'rats:stripped_pirat_wood': ['axis'], 'rats:stripped_pirat_log': ['axis'], 'rats:dutchrat_bell': ['facing']}
def conv(name, props):
    p = dict(props)
    if name == 'minecraft:barrel' or name == 'minecraft:chest':
        f = p.get('facing', 'north'); f = 'north' if f in ('up', 'down') else f
        return 'minecraft:chest', {'facing': f}
    if name == 'minecraft:dried_kelp_block': return 'minecraft:concrete', {'color': 'green'}
    if name == 'minecraft:green_carpet': return 'minecraft:carpet', {'color': 'green'}
    if name == 'minecraft:lime_bed': return 'minecraft:carpet', {'color': 'lime'}
    if name.endswith('_stained_glass'): return 'minecraft:stained_glass', {'color': name.split(':')[1][:-len('_stained_glass')]}
    if name == 'minecraft:oak_fence': return 'minecraft:fence', {}
    if name == 'minecraft:oak_planks': return 'minecraft:planks', {'variant': 'oak'}
    if name == 'minecraft:iron_bars': return name, {}
    if name == 'rats:pirat_slab':
        t = p.get('type', 'bottom')
        return ('rats:pirat_slab_double', {}) if t == 'double' else ('rats:pirat_slab', {'half': t})
    if name in KEEP: return name, {k: p[k] for k in KEEP[name] if k in p}
    if name.startswith('rats:') or name == 'minecraft:air': return name, {}
    raise SystemExit('unmapped ' + name)
for f in sys.argv[1:]:
    t = nbtlib.load(os.path.join(SRC, f + '.nbt'))
    for pe in t['palette']:
        n, pr = conv(str(pe['Name']), {str(k): str(v) for k, v in pe.get('Properties', {}).items()})
        pe['Name'] = String(n)
        if pr: pe['Properties'] = Compound({k: String(v) for k, v in pr.items()})
        elif 'Properties' in pe: del pe['Properties']
    for b in t['blocks']:
        if 'nbt' in b:
            nb = b['nbt']
            if str(nb.get('id', '')) == 'minecraft:barrel': nb['id'] = String('minecraft:chest')
            if 'LootTable' in nb: nb['LootTable'] = String('rats:chests/dutchrat_ship')
    t['DataVersion'] = Int(1343)
    t.save(os.path.join(DST, f + '.nbt'), gzipped=True)
    print('ok', f, list(t['size']))
