#!/usr/bin/env python3
"""Add simple cube_all block assets: addblock.py <name> <src_texture_png> "<English Name>" """
import sys, shutil, os
name, src, eng = sys.argv[1:4]
A = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/rats')
w = lambda p, s: open(os.path.join(A, p), 'w').write(s)
w(f'blockstates/{name}.json', '{"variants": {"normal": {"model": "rats:%s"}}}\n' % name)
w(f'models/block/{name}.json', '{"parent": "block/cube_all", "textures": {"all": "rats:blocks/%s"}}\n' % name)
w(f'models/item/{name}.json', '{"parent": "rats:block/%s"}\n' % name)
shutil.copy(src, os.path.join(A, f'textures/blocks/{name}.png'))
if os.path.exists(src + '.mcmeta'):
    shutil.copy(src + '.mcmeta', os.path.join(A, f'textures/blocks/{name}.png.mcmeta'))
lang = os.path.join(A, 'lang/en_us.lang')
if f'tile.rats.{name}.name=' not in open(lang, encoding='utf-8').read():
    open(lang, 'a', encoding='utf-8').write(f'tile.rats.{name}.name={eng}\n')
