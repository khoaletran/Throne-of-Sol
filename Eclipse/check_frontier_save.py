from pathlib import Path
import sys,io,zlib
from collections import Counter
root=Path(__file__).resolve().parent
sys.path.insert(0,str(root/'__pycache__/landscape/lib'))
import nbtlib
def inspect(world,dim,xmin,xmax,zmin,zmax,ymin,ymax):
 path=root/'__pycache__/frontierQA/saves'/world/'dimensions/sol'/dim/'region'
 cells={}
 for cx in range(xmin//16,xmax//16+1):
  for cz in range(zmin//16,zmax//16+1):
   with (path/f'r.{cx//32}.{cz//32}.mca').open('rb') as f:
    f.seek(4*(cx%32+32*(cz%32)))
    sector=int.from_bytes(f.read(3),'big')
    if not sector:continue
    f.seek(sector*4096)
    size=int.from_bytes(f.read(4),'big')
    assert f.read(1)==b'\x02'
    t=nbtlib.File.parse(io.BytesIO(zlib.decompress(f.read(size-1))))
   for section in t['sections']:
    sy=int(section['Y'])*16
    if sy>ymax or sy+15<ymin or 'block_states' not in section:continue
    states=section['block_states']
    pal=[str(p['Name']).split(':')[-1] for p in states['palette']]
    if pal==['air']:continue
    bits=max(4,(len(pal)-1).bit_length())
    per=64//bits
    data=list(map(int,states.get('data',[])))
    for i in range(4096):
     x,y,z=cx*16+i%16,sy+i//256,cz*16+i//16%16
     if not (xmin<=x<=xmax and zmin<=z<=zmax and ymin<=y<=ymax):continue
     block=pal[(data[i//per]>>(i%per*bits))&((1<<bits)-1)] if data else pal[0]
     if block!='air':cells[x,y,z]=block
 return cells
if __name__=='__main__':
 if 'compare' in sys.argv:
  a,b=[inspect(w,'tuvien',-64,63,-68,63,70,190) for w in ['91873','AbbeyTest']]
  print('Abbey:',len(a),len(b),Counter((a.get(k),b.get(k)) for k in a.keys()|b.keys() if a.get(k)!=b.get(k)).most_common(12))
  assert a and a==b
 else:
  a=inspect('91873','thuy',733,803,733,803,-30,202)
  print(Counter(a.values()).most_common(28))
  print('Features:',[(pos,b) for pos,b in a.items() if b in ('spawner','chest','lightning_rod','jigsaw','cartography_table','crafting_table')][:18])
