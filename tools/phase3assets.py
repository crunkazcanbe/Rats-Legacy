#!/usr/bin/env python3
"""Rats Legacy pass #7 batch 3 assets: upgrades, skulls, flute, blue cheese, garbage variants, manhole, slabs/stairs, decor blocks."""
import json, os, shutil
U = os.path.expanduser('~/mc-mods/research/src-rats/rats/src/main/resources/assets/rats')
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/rats')
L = json.load(open(os.path.expanduser('~/mc-mods/research/src-rats/rats/src/generated/resources/assets/rats/lang/en_us.json')))
def cp(src, dst):
    d = os.path.join(A, dst); os.makedirs(os.path.dirname(d), exist_ok=True); shutil.copy(os.path.join(U, src), d)
    if os.path.exists(os.path.join(U, src) + '.mcmeta'): shutil.copy(os.path.join(U, src) + '.mcmeta', d + '.mcmeta')
def w(p, d):
    p = os.path.join(A, p); os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(d, open(p, 'w'), indent=1)
lang = open(os.path.join(A, 'lang/en_us.lang'), encoding='utf-8').read(); add = []
def put(k, v):
    global lang
    if k + '=' not in lang: add.append(f'{k}={v}'); lang += f'{k}={v}\n'
ups = {'rat_upgrade_ethereal': 2, 'rat_upgrade_idol': 2, 'rat_upgrade_bow': 1, 'rat_upgrade_crossbow': 2, 'rat_upgrade_gardener': 1, 'rat_upgrade_bottler': 1, 'rat_upgrade_pickpocket': 2, 'rat_upgrade_miner_ore': 1, 'rat_upgrade_basic_mount': 1}
for n, cnt in ups.items():
    cp(f'textures/item/{n}.png', f'textures/items/{n}.png')
    w(f'models/item/{n}.json', {'parent': 'item/generated', 'textures': {'layer0': f'rats:items/{n}'}})
    put(f'item.rats.{n}.name', L.get(f'item.rats.{n}', n.replace('rat_upgrade_', 'Rat Upgrade: ').replace('_', ' ').title()))
    for i in range(cnt):
        d = L.get(f'item.rats.{n}.desc{i}', L.get(f'item.rats.{n}.desc', ''))
        if n == 'rat_upgrade_miner_ore': d = 'Rat with the Harvest command mines every ore (ore dictionary "ore*") in its radius and brings it home'
        if n == 'rat_upgrade_idol' and i == 1: d = 'Zombie Pigmen will not target or attack this rat'
        put(f'item.rats.{n}{i}.desc', d)
cp('textures/item/rat_upgrade_mob_filter.png', 'textures/items/rat_upgrade_mob_filter.png')
w('models/item/rat_upgrade_mob_filter.json', {'parent': 'item/generated', 'textures': {'layer0': 'rats:items/rat_upgrade_mob_filter'}})
put('item.rats.rat_upgrade_mob_filter.name', L['item.rats.rat_upgrade_mob_filter'])
put('item.rats.rat_upgrade_mob_filter.desc0', 'Rats will only target mobs that are on this list (or never them in blacklist mode)')
put('item.rats.rat_upgrade_mob_filter.desc1', 'Right-click a mob to add/remove it, sneak-right-click the air to switch whitelist/blacklist')
for k in ['mode', 'whitelist', 'blacklist', 'selected_mobs']: put(f'item.rats.rat_upgrade_mob_filter.{k}', L[f'item.rats.rat_upgrade_mob_filter.{k}'])
for n in ['rat_paw', 'golden_rat_skull', 'corrupt_rat_skull', 'ratlantis_rat_skull', 'gilded_rat_flute', 'blue_cheese']:
    cp(f'textures/item/{n}.png', f'textures/items/{n}.png')
    w(f'models/item/{n}.json', {'parent': 'item/generated', 'textures': {'layer0': f'rats:items/{n}'}})
    put(f'item.rats.{n}.name', L[f'item.rats.{n}'])
put('item.rats.gilded_rat_flute.desc0', L['item.rats.gilded_rat_flute.desc'])
cube = ['cursed_garbage', 'purified_garbage', 'pied_garbage', 'pied_wool', 'block_of_blue_cheese', 'cheese_ore', 'rat_upgrade_block', 'ratlantis_upgrade_block', 'ratlantis_reactor']
for n in cube:
    cp(f'textures/block/{n}.png', f'textures/blocks/{n}.png')
    w(f'blockstates/{n}.json', {'variants': {'normal': {'model': f'rats:{n}'}}})
    w(f'models/block/{n}.json', {'parent': 'block/cube_all', 'textures': {'all': f'rats:blocks/{n}'}})
    w(f'models/item/{n}.json', {'parent': f'rats:block/{n}'})
    put(f'tile.rats.{n}.name', L[f'block.rats.{n}'])
    if f'block.rats.{n}.desc' in L: put(f'tile.rats.{n}.desc', L[f'block.rats.{n}.desc'])
# garbage blocks are BlockFalling -> no variants beyond normal; fine.
# manhole = trapdoor shapes with manhole texture
cp('textures/block/manhole.png', 'textures/blocks/manhole.png')
V = '/tmp/claude-1000/-home-user/8683e465-6968-47d3-8b07-1bdd3b1b046c/scratchpad/vanilla/assets/minecraft'
bs = json.dumps(json.load(open(f'{V}/blockstates/iron_trapdoor.json')))
for m in ['iron_trapdoor_bottom', 'iron_trapdoor_top', 'iron_trapdoor_open']:
    md = json.load(open(f'{V}/models/block/{m}.json')); md['textures'] = {'texture': 'rats:blocks/manhole'}
    nm = m.replace('iron_trapdoor', 'manhole'); w(f'models/block/{nm}.json', md)
    bs = bs.replace(f'"model": "{m}"', f'"model": "rats:{nm}"')
w('blockstates/manhole.json', json.loads(bs)); w('models/item/manhole.json', {'parent': 'rats:block/manhole_bottom'})
put('tile.rats.manhole.name', L['block.rats.manhole'])
# cracked/mossy slabs + stairs from the vanilla stone brick shapes
for v in ['cracked', 'mossy']:
    T = f'rats:blocks/marbled_cheese_brick_{v}'
    st = json.dumps(json.load(open(f'{V}/blockstates/stone_brick_stairs.json')))
    for m in ['stone_brick_stairs', 'stone_brick_inner_stairs', 'stone_brick_outer_stairs']:
        md = json.load(open(f'{V}/models/block/{m}.json')); md['textures'] = {'bottom': T, 'top': T, 'side': T}
        nm = m.replace('stone_brick', f'marbled_cheese_brick_{v}'); w(f'models/block/{nm}.json', md)
        st = st.replace(f'"model": "{m}"', f'"model": "rats:{nm}"')
    w(f'blockstates/marbled_cheese_brick_{v}_stairs.json', json.loads(st))
    w(f'models/item/marbled_cheese_brick_{v}_stairs.json', {'parent': f'rats:block/marbled_cheese_brick_{v}_stairs'})
    n = f'marbled_cheese_brick_{v}_slab'
    w(f'models/block/{n}.json', {'parent': 'block/half_slab', 'textures': {'bottom': T, 'top': T, 'side': T}})
    w(f'models/block/{n}_upper.json', {'parent': 'block/upper_slab', 'textures': {'bottom': T, 'top': T, 'side': T}})
    w(f'models/item/{n}.json', {'parent': f'rats:block/{n}'})
    w(f'models/item/{n}_double.json', {'parent': f'rats:block/marbled_cheese_brick_{v}'})
    w(f'blockstates/{n}.json', {'variants': {'inventory': {'model': f'rats:{n}'}, 'half=bottom': {'model': f'rats:{n}'}, 'half=top': {'model': f'rats:{n}_upper'}}})
    w(f'blockstates/{n}_double.json', {'variants': {'normal': {'model': f'rats:marbled_cheese_brick_{v}'}}})
    put(f'tile.rats.{n}.name', L[f'block.rats.{n}']); put(f'tile.rats.{n}_double.name', L[f'block.rats.{n}'])
    put(f'tile.rats.marbled_cheese_brick_{v}_stairs.name', L[f'block.rats.marbled_cheese_brick_{v}_stairs'])
open(os.path.join(A, 'lang/en_us.lang'), 'a', encoding='utf-8').write('\n'.join(add) + '\n')
# recipes
R = os.path.join(A, 'recipes')
def shaped(name, pattern, key, result, count=1, data=None):
    r = {'item': result, 'count': count}
    if data is not None: r['data'] = data
    json.dump({'type': 'forge:ore_shaped', 'pattern': pattern, 'key': key, 'result': r}, open(f'{R}/{name}.json', 'w'), indent=1)
def shapeless(name, ings, result, count=1):
    json.dump({'type': 'forge:ore_shapeless', 'ingredients': ings, 'result': {'item': result, 'count': count}}, open(f'{R}/{name}.json', 'w'), indent=1)
I = lambda x: {'item': x}; O = lambda x: {'type': 'forge:ore_dict', 'ore': x}; UB = I('rats:rat_upgrade_basic'); UM = I('rats:rat_upgrade_basic_mount')
shaped('ethereal_upgrade', ['HEC', 'EUE', 'MEM'], {'C': I('rats:ghost_pirat_cutlass'), 'E': I('rats:ghost_pirat_ectoplasm'), 'H': I('rats:ghost_pirat_hat'), 'M': I('minecraft:ghast_tear'), 'U': I('rats:rat_upgrade_basic_ratlantean')}, 'rats:rat_upgrade_ethereal')
shaped('idol_upgrade', ['GCG', 'SUS', 'GRG'], {'C': I('rats:rat_king_crown'), 'G': O('blockGold'), 'R': {'item': 'minecraft:golden_apple', 'data': 0}, 'S': I('rats:golden_rat_skull'), 'U': UB}, 'rats:rat_upgrade_idol')
shaped('bow_upgrade', ['ABA', 'AUA', 'AAA'], {'A': I('minecraft:arrow'), 'B': I('minecraft:bow'), 'U': UB}, 'rats:rat_upgrade_bow')
shaped('crossbow_upgrade', ['ACA', 'IUI', 'AAA'], {'A': I('minecraft:arrow'), 'C': I('rats:rat_upgrade_bow'), 'I': O('ingotIron'), 'U': UB}, 'rats:rat_upgrade_crossbow')
shaped('gardener_upgrade', ['SFS', 'FUF', 'SFS'], {'F': {'item': 'minecraft:red_flower', 'data': 32767}, 'S': O('seed'), 'U': UB}, 'rats:rat_upgrade_gardener')
shaped('bottler_upgrade', ['SBS', 'BUB', 'SBS'], {'B': O('string'), 'S': I('minecraft:glass_bottle'), 'U': UB}, 'rats:rat_upgrade_bottler')
shaped('pickpocket_upgrade', ['EGE', 'PUP', 'EBE'], {'B': O('blockEmerald'), 'E': O('gemEmerald'), 'G': I('rats:golden_rat_skull'), 'P': I('rats:rat_paw'), 'U': UB}, 'rats:rat_upgrade_pickpocket')
shaped('mob_filter_upgrade', ['RBR', 'BUB', 'RBR'], {'R': I('minecraft:rotten_flesh'), 'B': I('minecraft:bone'), 'U': UB}, 'rats:rat_upgrade_mob_filter')
shaped('miner_ore_upgrade', ['ODO', 'IUI', 'OGO'], {'O': O('oreIron'), 'D': O('gemDiamond'), 'I': O('ingotGold'), 'G': O('ingotIron'), 'U': I('rats:rat_upgrade_miner')}, 'rats:rat_upgrade_miner_ore')
shaped('basic_mount_upgrade', ['CCC', 'CSC', 'CCC'], {'C': I('rats:cheese'), 'S': I('minecraft:saddle')}, 'rats:rat_upgrade_basic_mount')
shaped('golden_rat_skull', ['GGG', 'GSG', 'GGG'], {'G': O('ingotGold'), 'S': I('rats:rat_skull')}, 'rats:golden_rat_skull')
shapeless('corrupt_rat_skull', [I('rats:plague_scythe'), I('rats:tangled_rat_tails'), I('rats:golden_rat_skull')], 'rats:corrupt_rat_skull')
shaped('ratlantis_rat_skull', ['OGO', 'GSG', 'OGO'], {'O': I('rats:oratchalcum_nugget'), 'G': I('rats:gem_of_ratlantis'), 'S': I('rats:golden_rat_skull')}, 'rats:ratlantis_rat_skull')
shaped('gilded_rat_flute', ['  S', ' F ', 'T  '], {'F': I('rats:rat_flute'), 'S': I('rats:golden_rat_skull'), 'T': I('rats:tangled_rat_tails')}, 'rats:gilded_rat_flute')
shapeless('block_of_blue_cheese', [I('rats:block_of_cheese'), I('minecraft:sugar'), I('minecraft:brown_mushroom')], 'rats:block_of_blue_cheese')
shaped('block_of_blue_cheese_from_cheese', ['CC', 'CC'], {'C': I('rats:blue_cheese')}, 'rats:block_of_blue_cheese')
shapeless('blue_cheese', [I('rats:block_of_blue_cheese')], 'rats:blue_cheese', 4)
shaped('cursed_garbage', ['GGG', 'GPG', 'GGG'], {'G': I('rats:garbage_pile'), 'P': I('rats:plague_essence')}, 'rats:cursed_garbage', 8)
shaped('purified_garbage', ['GGG', 'GPG', 'GGG'], {'G': I('rats:garbage_pile'), 'P': I('rats:purifying_liquid')}, 'rats:purified_garbage', 8)
shaped('pied_garbage', ['PPP', 'PGP', 'PPP'], {'G': I('rats:compressed_garbage'), 'P': I('rats:pied_wool')}, 'rats:pied_garbage')
shaped('pied_wool', ['WY', 'YW'], {'W': {'item': 'minecraft:wool', 'data': 0}, 'Y': {'item': 'minecraft:wool', 'data': 4}}, 'rats:pied_wool', 4)
shaped('manhole', ['BBB', 'TTT'], {'B': I('minecraft:iron_bars'), 'T': I('minecraft:iron_trapdoor')}, 'rats:manhole')
shaped('rat_upgrade_block', ['UU', 'UU'], {'U': UB}, 'rats:rat_upgrade_block')
shapeless('rat_upgrade_basic_from_block', [I('rats:rat_upgrade_block')], 'rats:rat_upgrade_basic', 4)
shaped('ratlantis_upgrade_block', ['UU', 'UU'], {'U': I('rats:rat_upgrade_basic_ratlantean')}, 'rats:ratlantis_upgrade_block')
shapeless('rat_upgrade_basic_ratlantean_from_block', [I('rats:ratlantis_upgrade_block')], 'rats:rat_upgrade_basic_ratlantean', 4)
shaped('ratlantis_reactor', ['OGO', 'GAG', 'OGO'], {'O': I('rats:oratchalcum_ingot'), 'G': I('rats:gem_of_ratlantis'), 'A': I('rats:arcane_technology')}, 'rats:ratlantis_reactor')
for v in ['cracked', 'mossy']:
    b = I(f'rats:marbled_cheese_brick_{v}')
    shaped(f'marbled_cheese_brick_{v}_slab', ['BBB'], {'B': b}, f'rats:marbled_cheese_brick_{v}_slab', 6, 0)
    shaped(f'marbled_cheese_brick_{v}_stairs', ['B  ', 'BB ', 'BBB'], {'B': b}, f'rats:marbled_cheese_brick_{v}_stairs', 4)
print('ok', len(add), 'lang')
