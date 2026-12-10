#!/usr/bin/env python3
"""Generate 1.12 assets for the Ghost Pirat wood set from vanilla 1.12 oak models (names/textures swapped) + 1.20 Rats textures."""
import json, os, shutil, re, sys
V = sys.argv[1]  # extracted vanilla assets/minecraft
U = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/main/resources/assets/rats/textures')
A = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/rats')
def w(p, d):
    p = os.path.join(A, p); os.makedirs(os.path.dirname(p), exist_ok=True)
    json.dump(d, open(p, 'w'), indent=1)
def tex(src, dst):
    shutil.copy(os.path.join(U, src), os.path.join(A, 'textures', dst))
for t in ['pirat_planks', 'pirat_log', 'pirat_log_top', 'stripped_pirat_log', 'stripped_pirat_log_top', 'pirat_leaves', 'pirat_sapling', 'pirat_door_bottom', 'pirat_door_top', 'pirat_trapdoor']:
    tex(f'block/{t}.png', f'blocks/{t}.png')
tex('item/pirat_door.png', 'items/pirat_door.png')
PL = 'rats:blocks/pirat_planks'
def clone(bs, newbs, ren):
    d = json.load(open(f'{V}/blockstates/{bs}.json'))
    s = json.dumps(d)
    models = set(re.findall(r'"model": "([a-z_]+)"', s))
    for m in models:
        nm = ren(m)
        md = json.load(open(f'{V}/models/block/{m}.json'))
        mt = json.dumps(md).replace('"blocks/planks_oak"', f'"{PL}"').replace('"blocks/door_wood_lower"', '"rats:blocks/pirat_door_bottom"').replace('"blocks/door_wood_upper"', '"rats:blocks/pirat_door_top"').replace('"blocks/trapdoor"', '"rats:blocks/pirat_trapdoor"')
        w(f'models/block/{nm}.json', json.loads(mt))
        s = s.replace(f'"model": "{m}"', f'"model": "rats:{nm}"')
    w(f'blockstates/{newbs}.json', json.loads(s))
clone('oak_stairs', 'pirat_stairs', lambda m: m.replace('oak', 'pirat'))
clone('fence', 'pirat_fence', lambda m: m.replace('oak', 'pirat'))
clone('fence_gate', 'pirat_fence_gate', lambda m: m.replace('oak', 'pirat'))
clone('wooden_door', 'pirat_door', lambda m: m.replace('wooden', 'pirat'))
clone('trapdoor', 'pirat_trapdoor', lambda m: m.replace('wooden', 'pirat'))
clone('wooden_button', 'pirat_button', lambda m: m.replace('wooden', 'pirat'))
clone('wooden_pressure_plate', 'pirat_pressure_plate', lambda m: m.replace('wooden', 'pirat'))
# item models
w('models/item/pirat_stairs.json', {'parent': 'rats:block/pirat_stairs'})
w('models/item/pirat_fence.json', {'parent': 'block/fence_inventory', 'textures': {'texture': PL}})
w('models/item/pirat_fence_gate.json', {'parent': 'rats:block/pirat_fence_gate_closed'})
w('models/item/pirat_door.json', {'parent': 'item/generated', 'textures': {'layer0': 'rats:items/pirat_door'}})
w('models/item/pirat_trapdoor.json', {'parent': 'rats:block/pirat_trapdoor_bottom'})
w('models/item/pirat_button.json', {'parent': 'block/button_inventory', 'textures': {'texture': PL}})
w('models/item/pirat_pressure_plate.json', {'parent': 'rats:block/pirat_pressure_plate_up'})
# simple blocks
for n, m in [('pirat_planks', {'parent': 'block/cube_all', 'textures': {'all': PL}}),
             ('pirat_wood', {'parent': 'block/cube_all', 'textures': {'all': 'rats:blocks/pirat_log'}}),
             ('stripped_pirat_wood', {'parent': 'block/cube_all', 'textures': {'all': 'rats:blocks/stripped_pirat_log'}}),
             ('pirat_leaves', {'parent': 'block/leaves', 'textures': {'all': 'rats:blocks/pirat_leaves'}}),
             ('pirat_sapling', {'parent': 'block/cross', 'textures': {'cross': 'rats:blocks/pirat_sapling'}})]:
    w(f'models/block/{n}.json', m)
    w(f'models/item/{n}.json', {'parent': f'rats:block/{n}'} if n != 'pirat_sapling' else {'parent': 'item/generated', 'textures': {'layer0': 'rats:blocks/pirat_sapling'}})
    w(f'blockstates/{n}.json', {'variants': {'normal': {'model': f'rats:{n}'}}} if n not in ('pirat_leaves', 'pirat_sapling') else {'variants': {'normal': {'model': f'rats:{n}'}, 'inventory': {'model': f'rats:{n}'}}})
for n in ['pirat_log', 'stripped_pirat_log']:
    w(f'models/block/{n}.json', {'parent': 'block/cube_column', 'textures': {'end': f'rats:blocks/{n}_top', 'side': f'rats:blocks/{n}'}})
    w(f'models/item/{n}.json', {'parent': f'rats:block/{n}'})
    w(f'blockstates/{n}.json', {'variants': {'axis=y': {'model': f'rats:{n}'}, 'axis=z': {'model': f'rats:{n}', 'x': 90}, 'axis=x': {'model': f'rats:{n}', 'x': 90, 'y': 90}}})
# slab
w('models/block/pirat_slab.json', {'parent': 'block/half_slab', 'textures': {'bottom': PL, 'top': PL, 'side': PL}})
w('models/block/pirat_slab_upper.json', {'parent': 'block/upper_slab', 'textures': {'bottom': PL, 'top': PL, 'side': PL}})
w('models/item/pirat_slab.json', {'parent': 'rats:block/pirat_slab'})
w('blockstates/pirat_slab.json', {'variants': {'inventory': {'model': 'rats:pirat_slab'}, 'half=bottom': {'model': 'rats:pirat_slab'}, 'half=top': {'model': 'rats:pirat_slab_upper'}}})
w('blockstates/pirat_slab_double.json', {'variants': {'normal': {'model': 'rats:pirat_planks'}}})
print('ok')
