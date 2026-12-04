#!/usr/bin/env python3
"""Copy 1.20 Rats block models into 1.12 layout: convmodel.py <model name>...
rewrites rats:block/x -> rats:blocks/x, minecraft:block/x -> blocks/x (1.12 names may differ!), drops render_type,
copies the referenced rats textures (+ .mcmeta)."""
import sys, json, os, shutil
SRC = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/main/resources/assets/rats')
DST = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/rats')
def fix(t):
    if t.startswith('#'): return t
    ns, _, path = t.partition(':') if ':' in t else ('minecraft', '', t)
    if path.startswith('block/'): path = 'blocks/' + path[6:]
    elif path.startswith('item/'): path = 'items/' + path[5:]
    if ns == 'rats':
        for ext in ('.png', '.png.mcmeta'):
            sp = os.path.join(SRC, 'textures', t.split(':')[1] + ext)
            if os.path.exists(sp):
                dp = os.path.join(DST, 'textures', path + ext)
                os.makedirs(os.path.dirname(dp), exist_ok=True)
                shutil.copy(sp, dp)
        return 'rats:' + path
    return path
for name in sys.argv[1:]:
    d = json.load(open(os.path.join(SRC, 'models/block', name + '.json')))
    d.pop('render_type', None)
    d.pop('credit', None)
    if 'textures' in d:
        d['textures'] = {k: fix(v) for k, v in d['textures'].items()}
    if isinstance(d.get('parent'), str) and d['parent'].startswith('rats:block/'):
        pass
    elif isinstance(d.get('parent'), str) and d['parent'].startswith('minecraft:block/'):
        d['parent'] = 'block/' + d['parent'][16:]
    json.dump(d, open(os.path.join(DST, 'models/block', name + '.json'), 'w'), indent=1)
    print('ok', name)
