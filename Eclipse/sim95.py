# Verify the final function stream in memory, using solid below the base and air above.
from pathlib import Path as P
import sys, re
sys.path.insert(0,'.deps')
import numpy as np
s=P('Eclipse/check09.py').read_text()
exec(s[:s.index('def check')])
f=s[s.index(' w,h,l='):s.index('for p in sorted')].replace(' w,h,l=map(int,(s[\'Width\'],s[\'Height\'],s[\'Length\']))',' w,h,l=191,190,196').replace(" pal=s['Blocks']['Palette']",'').replace(" blocks=np.asarray(s['Blocks']['Data']).reshape(h,l,w)",'').replace(" print(path.stem"," print(path.stem")
f=f[:f.index(' data=np.asarray')]+f[f.index(' air=np.isin'):]
exec('def verify(path,blocks,pal):\n'+f)
root=P('Eclipse/dist095/overrides/config/paxi/datapacks/eclipse/data/sol/function/build')
for i,name in enumerate('thuy kim hoa moc tho bang hai earth nhat'.split()):
 a=np.zeros((190,196,191),dtype='uint16')
 pal={'minecraft:air':0,'minecraft:stone':1}
 a[:64]=1
 for file in sorted(root.glob(f'p{i}_*.mcfunction'),key=lambda p:int(p.stem.split('_')[1])):
  for line in file.read_text(encoding='utf8').splitlines():
   t=line.split()
   if t[0] not in ('fill','setblock'):continue
   coords=[int(v[1:] or '0') for v in t[1:-1]]
   x,y,z,X,Y,Z=coords if len(coords)==6 else coords*2
   val=pal.setdefault('minecraft:'+t[-1],len(pal))
   a[y+64:Y+65,z+175:Z+176,x+95:X+96]=val
 if i<8:verify(P(name),a,pal)
 print(name,len(pal),'blocks',np.count_nonzero(a>1))

