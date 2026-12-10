#!/usr/bin/env python3
"""Rats Legacy completion pass #7 assets: bosses, ghost pirat, Ratlantis gear, trash can (textures/sounds from Rats 1.20, LGPL-3.0)."""
import json, os, shutil
U = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/main/resources/assets/rats')
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/rats')
def cp(src, dst):
    d = os.path.join(A, dst); os.makedirs(os.path.dirname(d), exist_ok=True)
    shutil.copy(os.path.join(U, src), d)
    if os.path.exists(os.path.join(U, src) + '.mcmeta'): shutil.copy(os.path.join(U, src) + '.mcmeta', d + '.mcmeta')
def w(p, d):
    p = os.path.join(A, p); os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(d, open(p, 'w'), indent=1)
# entity textures
for f in ['ghost_pirat/ghost_pirat.png', 'ghost_pirat/ghost_pirat_overlay.png', 'ghost_pirat/ghost_pirat_eyes.png', 'dutchrat/dutchrat.png', 'dutchrat/dutchrat_glow_1.png', 'dutchrat/dutchrat_glow_2.png', 'rat_baron_plane.png', 'rat_protector.png', 'rattling_gun/rattling_gun_bullet.png']:
    cp('textures/entity/' + f, 'textures/entity/' + f)
for h in ['ghost_pirat_hat', 'aviator_hat', 'exterminator_hat', 'military_hat']:
    cp(f'textures/model/hat/{h}.png', f'textures/model/{h}.png')
cp('textures/model/armor/ratlantis_armor_0.png', 'textures/model/armor/ratlantis_armor_0.png')
cp('textures/model/armor/ratlantis_armor_1.png', 'textures/model/armor/ratlantis_armor_1.png')
# items
gen = ['ghost_pirat_ectoplasm', 'ghost_pirat_hat', 'aviator_hat', 'exterminator_hat', 'military_hat', 'dutchrat_wheel', 'biplane_wing', 'raw_oratchalcum', 'oratchalcum_nugget', 'oratchalcum_ingot',
       'ratlantis_helmet', 'ratlantis_chestplate', 'ratlantis_leggings', 'ratlantis_boots']
hand = ['ghost_pirat_cutlass', 'ratlantis_sword', 'ratlantis_pickaxe', 'ratlantis_axe', 'ratlantis_shovel', 'ratlantis_hoe']
for n in gen + hand:
    cp(f'textures/item/{n}.png', f'textures/items/{n}.png')
    w(f'models/item/{n}.json', {'parent': 'item/handheld' if n in hand else 'item/generated', 'textures': {'layer0': f'rats:items/{n}'}})
for i in ['', '_pulling_0', '_pulling_1', '_pulling_2']:
    cp(f'textures/item/ratlantis_bow{i}.png', f'textures/items/ratlantis_bow{i}.png')
    if i: w(f'models/item/ratlantis_bow{i}.json', {'parent': 'rats:item/ratlantis_bow', 'textures': {'layer0': f'rats:items/ratlantis_bow{i}'}})
w('models/item/ratlantis_bow.json', {'parent': 'item/bow', 'textures': {'layer0': 'rats:items/ratlantis_bow'}, 'overrides': [
    {'predicate': {'pulling': 1}, 'model': 'rats:item/ratlantis_bow_pulling_0'},
    {'predicate': {'pulling': 1, 'pull': 0.65}, 'model': 'rats:item/ratlantis_bow_pulling_1'},
    {'predicate': {'pulling': 1, 'pull': 0.9}, 'model': 'rats:item/ratlantis_bow_pulling_2'}]})
# simple cube blocks
for n in ['oratchalcum_ore', 'oratchalcum_block', 'ratlantean_gem_ore', 'black_marbled_cheese']:
    cp(f'textures/block/{n}.png', f'textures/blocks/{n}.png')
    w(f'blockstates/{n}.json', {'variants': {'normal': {'model': f'rats:{n}'}}})
    w(f'models/block/{n}.json', {'parent': 'block/cube_all', 'textures': {'all': f'rats:blocks/{n}'}})
    w(f'models/item/{n}.json', {'parent': f'rats:block/{n}'})
# trash can (TESR) + bell + siren
cp('textures/block/trash_can.png', 'textures/blocks/trash_can.png')
cp('textures/block/trash_can_particle.png', 'textures/blocks/trash_can_particle.png')
w('blockstates/trash_can.json', {'variants': {'normal': {'model': 'rats:trash_can'}}})
w('models/block/trash_can.json', {'textures': {'particle': 'rats:blocks/trash_can_particle'}})
cp('textures/item/trash_can.png', 'textures/items/trash_can.png') if os.path.exists(os.path.join(U, 'textures/item/trash_can.png')) else None
cp('textures/block/dutchrat_bell.png', 'textures/blocks/dutchrat_bell_body.png')
cp('textures/item/dutchrat_bell.png', 'textures/items/dutchrat_bell.png')
w('models/item/dutchrat_bell.json', {'parent': 'item/generated', 'textures': {'layer0': 'rats:items/dutchrat_bell'}})
post = 'rats:blocks/pirat_log'
el = lambda f, t: {'from': f, 'to': t, 'faces': {k: {'texture': '#post'} for k in ['north', 'south', 'east', 'west', 'up', 'down']}}
w('models/block/dutchrat_bell.json', {'textures': {'post': post, 'particle': post}, 'elements': [el([0, 0, 6], [2, 16, 10]), el([14, 0, 6], [16, 16, 10]), el([2, 13, 7], [14, 15, 9])]})
w('blockstates/dutchrat_bell.json', {'variants': {'facing=north': {'model': 'rats:dutchrat_bell'}, 'facing=south': {'model': 'rats:dutchrat_bell'}, 'facing=east': {'model': 'rats:dutchrat_bell', 'y': 90}, 'facing=west': {'model': 'rats:dutchrat_bell', 'y': 90}}})
cp('textures/block/air_raid_siren.png', 'textures/blocks/air_raid_siren.png')
m = json.load(open(os.path.join(U, 'models/block/air_raid_siren.json')))
m.pop('render_type', None); m['parent'] = 'block/block'
m['textures'] = {'1': 'blocks/planks_oak', '2': 'rats:blocks/air_raid_siren', 'particle': 'rats:blocks/air_raid_siren'}
w('models/block/air_raid_siren.json', m)
w('blockstates/air_raid_siren.json', {'variants': {'normal': {'model': 'rats:air_raid_siren'}}})
w('models/item/air_raid_siren.json', {'parent': 'rats:block/air_raid_siren'})
# sounds
sj = os.path.join(A, 'sounds.json'); S = json.load(open(sj))
US = json.load(open(os.path.join(U, 'sounds.json')))
vanilla = {'block/composter/empty1': 'dig/gravel1', 'block/composter/empty2': 'dig/gravel2', 'block/composter/empty3': 'dig/gravel3',
           'block/rooted_dirt/break1': 'dig/grass1', 'block/rooted_dirt/break2': 'dig/grass2', 'block/rooted_dirt/break3': 'dig/grass3', 'block/rooted_dirt/break4': 'dig/grass4'}
mp = {'dutchrat_idle': 'entity.rats.dutchrat.ambient', 'dutchrat_hurt': 'entity.rats.dutchrat.hurt', 'dutchrat_die': 'entity.rats.dutchrat.death', 'dutchrat_laugh': 'entity.rats.dutchrat.laugh',
      'dutchrat_bell': 'block.rats.dutchrat_bell.ring', 'air_raid_siren': 'block.rats.air_raid.siren', 'biplane_loop': 'entity.rats.biplane.loop', 'biplane_shoot': 'entity.rats.biplane.shoot',
      'biplane_hurt': 'entity.rats.biplane.hurt', 'biplane_death': 'entity.rats.biplane.death', 'trash_can_open': 'block.rats.trash_can.open', 'trash_can_fill': 'block.rats.trash_can.fill', 'trash_can_empty': 'block.rats.trash_can.empty'}
for k, uk in mp.items():
    e = dict(US[uk]); out = []
    for snd in e['sounds']:
        name = snd if isinstance(snd, str) else snd['name']
        if name.startswith('rats:'):
            cp('sounds/' + name[5:] + '.ogg', 'sounds/' + name[5:] + '.ogg')
        else:
            name = vanilla.get(name, name)
        out.append(name if isinstance(snd, str) else dict(snd, name=name))
    e['sounds'] = out; e['subtitle'] = 'subtitles.rats.' + k
    e.setdefault('category', 'hostile')
    S[k] = e
json.dump(S, open(sj, 'w'), indent=1)
print('ok')
