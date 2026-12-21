"""Bake SOL's beam falloff from original patterns."""
from pathlib import Path
from PIL import Image
import json
root=Path(__file__).resolve().parents[1]/'resources'
out=root/'assets/solrpg/textures/solmagic/sigils'
out.mkdir(exist_ok=True)
beam=Image.new('RGBA',(64,32))
for y in range(32):
    d=abs(y-15.5)/15.5
    for x in range(64):
        a=(.72*max(0,1-d*7)+.28*(1-d)**2)*min(1,(x+1)/4,(64-x)/4)
        beam.putpixel((x,y),(255,255,255,int(255*a)))
beam.save(out/'filament.png')
