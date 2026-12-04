#!/usr/bin/env python3
"""Add generated item assets: additem.py <name> <src_texture_png> "<English Name>" [handheld]"""
import sys, shutil, os
name, src, eng = sys.argv[1:4]
parent = 'item/handheld' if len(sys.argv) > 4 else 'item/generated'
A = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/rats')
open(os.path.join(A, f'models/item/{name}.json'), 'w').write('{"parent": "%s", "textures": {"layer0": "rats:items/%s"}}\n' % (parent, name))
shutil.copy(src, os.path.join(A, f'textures/items/{name}.png'))
if os.path.exists(src + '.mcmeta'):
    shutil.copy(src + '.mcmeta', os.path.join(A, f'textures/items/{name}.png.mcmeta'))
lang = os.path.join(A, 'lang/en_us.lang')
if f'item.rats.{name}.name=' not in open(lang, encoding='utf-8').read():
    open(lang, 'a', encoding='utf-8').write(f'item.rats.{name}.name={eng}\n')
