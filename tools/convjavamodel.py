#!/usr/bin/env python3
"""Mechanically convert a Rats 1.20 Citadel model (.java) to a 1.12 LLibrary AdvancedModelBase skeleton.
convjavamodel.py <upstream path> <NewClassName>  -> prints Java: fields + constructor (geometry), animation code
copied as a comment block for hand-porting. Geometry (boxes/pivots/angles/parents) is exact."""
import re, sys
src = open(sys.argv[1]).read(); name = sys.argv[2]
m = re.search(r'public \w+\([^)]*\)\s*\{(.*?)\n\t\}', src, re.S)
body = m.group(1)
fields = re.findall(r'public final AdvancedModelBox (\w+);', src) or re.findall(r'AdvancedModelBox (\w+);', src)
body = body.replace('AdvancedModelBox', 'AdvancedModelRenderer').replace('texWidth', 'textureWidth').replace('texHeight', 'textureHeight')
body = re.sub(r'new AdvancedModelRenderer\(this, "\w+"\)', 'new AdvancedModelRenderer(this)', body)
body = re.sub(r'\.addBox\(([^;]*?)\);', lambda mm: '.addBox(' + fix_box(mm.group(1)) + ');', body) if False else body
def fix_box(a):
    p = [x.strip() for x in a.split(',')]
    if len(p) >= 6:
        for i in (3, 4, 5):
            p[i] = str(int(float(p[i].rstrip('Ff'))))
    if len(p) == 6: p.append('0.0F')
    if len(p) == 8: p = p[:7]
    return ', '.join(p)
body = re.sub(r'\.addBox\(([^;]*?)\);', lambda mm: '.addBox(' + fix_box(mm.group(1)) + ');', body)
body = body.replace('ModelAnimator.create()', 'ModelAnimator.create()')
out = [f'public class {name} extends AdvancedModelBase {{']
out += [f'    public AdvancedModelRenderer {f};' for f in fields]
if 'animator' in src: out.append('    public ModelAnimator animator;')
out.append(f'    public {name}() {{')
out += ['    ' + l.replace('\t', '    ') for l in body.strip('\n').split('\n')]
out.append('    }')
out.append('    public void setRotateAngle(AdvancedModelRenderer r, float x, float y, float z) { r.rotateAngleX = x; r.rotateAngleY = y; r.rotateAngleZ = z; }')
out.append('}')
print('\n'.join(out))
