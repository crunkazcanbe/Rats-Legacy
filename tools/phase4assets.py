#!/usr/bin/env python3
"""Rats Legacy pass #11 assets: mount upgrades, quarry, ratbot (+barrels), rattling gun, blue cheese cauldron, potted sapling."""
import json, os, shutil
U = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/main/resources/assets/rats')
GEN = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/generated/resources/assets/rats')
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/rats')
L = json.load(open(GEN + '/lang/en_us.json'))
def cp(src, dst):
    d = os.path.join(A, dst); os.makedirs(os.path.dirname(d), exist_ok=True); shutil.copy(os.path.join(U, src), d)
def w(p, d):
    p = os.path.join(A, p); os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(d, open(p, 'w'), indent=1)
lang = open(os.path.join(A, 'lang/en_us.lang'), encoding='utf-8').read(); add = []
def put(k, v):
    global lang
    if k + '=' not in lang: add.append(f'{k}={v}'); lang += f'{k}={v}\n'
items = {
 'rat_upgrade_chicken_mount': ['Rat summons a chicken to ride; it pecks what the rat fights and floats down slowly', 'A new mount comes 50 s after the old one dies'],
 'rat_upgrade_golem_mount': ['Rat rides a small iron golem (100 HP) that punches for 7-21 and tosses targets up', 'Feed it iron ingots to repair. New mount 50 s after one dies'],
 'rat_upgrade_beast_mount': ['Rat rides a feral Ratlantean beast (80 HP) that bites and slashes', 'A new mount comes 50 s after the old one dies'],
 'rat_upgrade_automaton_mount': ['Rat rides a Ratlantean automaton (250 HP): sawblade up close, laser beam from afar', 'A new mount comes 50 s after the old one dies'],
 'rat_upgrade_biplane_mount': ['Rat flies a biplane (300 HP) above you and strafes its targets with twin guns', 'A new mount comes 50 s after the old one dies'],
 'rat_upgrade_quarry': ['Harvest command + a Rat Quarry as deposit block: digs out the 5x5 pit below it, top-down', 'The quarry builds a staircase as it goes. Rat is immune to suffocation, drowning and falls'],
 'ratbot_barrel': None, 'charged_ratbot_barrel': None,
 'rattling_gun': ['Place it, then right-click it while a tamed rat rides your shoulder; the rat fires at its target and nearby monsters'],
}
for n, desc in items.items():
    cp(f'textures/item/{n}.png', f'textures/items/{n}.png')
    w(f'models/item/{n}.json', {'parent': 'item/generated', 'textures': {'layer0': f'rats:items/{n}'}})
    put(f'item.rats.{n}.name', L.get(f'item.rats.{n}', n.replace('_', ' ').title()))
    for i, d in enumerate(desc or []):
        put(f'item.rats.{n}.desc{i}' if not n.startswith('rat_upgrade') else f'item.rats.{n}{i}.desc', d)
for f in ['rat/mounts/biplane_mount.png', 'rat/mounts/golem_mount.png', 'rattling_gun/rattling_gun.png', 'rattling_gun/rattling_gun_firing.png',
          'ratlantean_ratbot/ratlantean_ratbot.png'] + [f'ratlantean_ratbot/ratlantean_ratbot_eyes_{i}.png' for i in range(4)]:
    cp('textures/entity/' + f, 'textures/entity/' + f)
for n, v in {'rat_mount_chicken': 'Rat Chicken Mount', 'rat_mount_golem': 'Rat Golem Mount', 'rat_mount_beast': 'Rat Beast Mount',
             'rat_mount_automaton': 'Rat Automaton Mount', 'rat_mount_biplane': 'Rat Biplane', 'ratlantean_ratbot': 'Ratlantean Ratbot', 'rattling_gun': 'Rattling Gun'}.items():
    put(f'entity.{n}.name', v); put(f'entity.rats.{n}.name', v)
# blocks
for t in ['rat_quarry_top', 'rat_quarry_side', 'rat_quarry_bottom', 'rat_platform']:
    cp(f'textures/block/{t}.png', f'textures/blocks/{t}.png')
w('blockstates/rat_quarry.json', {'variants': {'normal': {'model': 'rats:rat_quarry'}}})
w('models/block/rat_quarry.json', {'parent': 'block/cube_bottom_top', 'textures': {'top': 'rats:blocks/rat_quarry_top', 'side': 'rats:blocks/rat_quarry_side', 'bottom': 'rats:blocks/rat_quarry_bottom'}})
w('models/item/rat_quarry.json', {'parent': 'rats:block/rat_quarry'})
pm = json.load(open(U + '/models/block/rat_quarry_platform.json'))
pm.pop('render_type', None); pm['parent'] = 'block/block'
pm['textures'] = {'0': 'rats:blocks/block_of_blue_cheese', '1': 'rats:blocks/rat_platform', 'particle': 'rats:blocks/block_of_blue_cheese'}
w('models/block/rat_quarry_platform.json', pm)
w('blockstates/rat_quarry_platform.json', {'variants': {'normal': {'model': 'rats:rat_quarry_platform'}}})
w('models/item/rat_quarry_platform.json', {'parent': 'rats:block/rat_quarry_platform'})
cm = json.load(open(os.path.join(A, 'models/block/cauldron_cheese.json'))); cm['textures']['water'] = 'rats:blocks/block_of_blue_cheese'
w('models/block/cauldron_blue_cheese.json', cm)
w('blockstates/cauldron_blue_cheese.json', {'variants': {'normal': {'model': 'rats:cauldron_blue_cheese'}}})
w('models/item/cauldron_blue_cheese.json', {'parent': 'rats:block/cauldron_blue_cheese'})
w('models/block/potted_pirat_sapling.json', {'parent': 'block/flower_pot_cross', 'textures': {'plant': 'rats:blocks/pirat_sapling'}})
w('blockstates/potted_pirat_sapling.json', {'variants': {'normal': {'model': 'rats:potted_pirat_sapling'}}})
w('models/item/potted_pirat_sapling.json', {'parent': 'item/generated', 'textures': {'layer0': 'items/flower_pot'}})
for n, v in {'rat_quarry': 'Rat Quarry', 'rat_quarry_platform': 'Rat Quarry Platform', 'cauldron_blue_cheese': 'Blue Cheese Cauldron', 'potted_pirat_sapling': 'Potted Ghost Pirat Sapling'}.items():
    put(f'tile.rats.{n}.name', v)
# sounds
sj = json.load(open(os.path.join(A, 'sounds.json')))
for i in range(3):
    shutil.copy(f'{U}/sounds/entity/ratbot/idle{i}.ogg', os.path.join(A, f'sounds/ratbot_idle_{i}.ogg'))
sj['ratbot_idle'] = {'category': 'hostile', 'sounds': [f'rats:ratbot_idle_{i}' for i in range(3)], 'subtitle': 'subtitles.rats.ratbot_idle'}
json.dump(sj, open(os.path.join(A, 'sounds.json'), 'w'), indent=1)
put('subtitles.rats.ratbot_idle', 'Ratbot whirs')
# loot + recipes
def item(n, c=(0, 1), w_=1, looting=True):
    e = {'type': 'item', 'name': n, 'weight': w_, 'functions': [{'function': 'set_count', 'count': {'min': c[0], 'max': c[1]}}]}
    if looting: e['functions'].append({'function': 'looting_enchant', 'count': {'min': 0, 'max': 1}})
    return e
w('loot_tables/ratlantean_ratbot.json', {'pools': [{'name': 'parts', 'rolls': 1, 'entries': [item('minecraft:iron_ingot'), item('rats:oratchalcum_nugget'), item('rats:ratbot_barrel')]}]})
R = 'recipes/'
def shaped(name, pat, key, res, cnt=1):
    w(R + name + '.json', {'type': 'forge:ore_shaped', 'pattern': pat, 'key': key, 'result': {'item': res, 'count': cnt}})
I = lambda n: {'item': n}; O = lambda n: {'type': 'forge:ore_dict', 'ore': n}
shaped('chicken_mount_upgrade', ['SSS', 'WUW', 'CEC'], {'S': I('minecraft:wheat_seeds'), 'W': I('rats:feathery_wing'), 'U': I('rats:rat_upgrade_basic_mount'), 'C': I('minecraft:chicken'), 'E': I('minecraft:egg')}, 'rats:rat_upgrade_chicken_mount')
shaped('golem_mount_upgrade', ['PGP', 'IUI', 'IEI'], {'P': I('minecraft:pumpkin'), 'G': O('blockGlass'), 'I': O('blockIron'), 'U': I('rats:rat_upgrade_basic_mount'), 'E': O('blockEmerald')}, 'rats:rat_upgrade_golem_mount')
shaped('beast_mount_upgrade', ['LSL', 'FUF', 'LEL'], {'L': I('rats:plague_leech'), 'S': I('rats:rat_skull'), 'F': I('rats:filth'), 'U': I('rats:rat_upgrade_basic_mount'), 'E': I('rats:plague_essence')}, 'rats:rat_upgrade_beast_mount')
shaped('automaton_mount_upgrade', ['HSH', 'CUC', 'ACA'], {'H': I('rats:marbled_cheese_rat_head'), 'S': I('rats:ancient_sawblade'), 'C': I('rats:marbled_cheese_golem_core'), 'U': I('rats:rat_upgrade_basic_mount'), 'A': I('rats:arcane_technology')}, 'rats:rat_upgrade_automaton_mount')
shaped('biplane_mount_upgrade', ['IAI', 'BUB', 'IWI'], {'I': O('blockIron'), 'A': I('rats:aviator_hat'), 'B': I('rats:ratbot_barrel'), 'U': I('rats:rat_upgrade_basic_mount'), 'W': I('rats:biplane_wing')}, 'rats:rat_upgrade_biplane_mount')
shaped('quarry_upgrade', ['PFP', 'FUF', 'CCC'], {'P': I('rats:rat_paw'), 'F': I('rats:filth'), 'U': I('rats:rat_upgrade_basic'), 'C': I('rats:block_of_blue_cheese')}, 'rats:rat_upgrade_quarry', 3)
shaped('rat_quarry', ['BDB', 'BCB', 'BBB'], {'B': I('rats:block_of_blue_cheese'), 'D': O('gemDiamond'), 'C': I('minecraft:crafting_table')}, 'rats:rat_quarry')
shaped('charged_ratbot_barrel', ['RRR', 'RBR', 'RRR'], {'R': O('blockRedstone'), 'B': I('rats:ratbot_barrel')}, 'rats:charged_ratbot_barrel')
shaped('rattling_gun', ['I  ', 'IBC', 'SSS'], {'I': O('ingotIron'), 'B': O('blockIron'), 'C': I('rats:charged_ratbot_barrel'), 'S': O('stickWood')}, 'rats:rattling_gun')
open(os.path.join(A, 'lang/en_us.lang'), 'a', encoding='utf-8').write(''.join(a + '\n' for a in add))
print(len(add), 'lang lines')
