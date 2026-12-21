from build import *
from PIL import Image
from zipfile import ZipFile
from collections import deque
jar=ZipFile(Path.home()/'curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar')
def texture(b):
 prefix='assets/minecraft/textures/block/'
 b=b.split(':')[-1]
 alt={'waxed_cut_copper':'cut_copper','waxed_exposed_copper':'exposed_copper','waxed_oxidized_copper':'oxidized_copper','dark_oak_wood':'dark_oak_log','spruce_wood':'spruce_log','stripped_spruce_wood':'stripped_spruce_log','stripped_dark_oak_wood':'stripped_dark_oak_log','water':'water_still','lava':'lava_still','campfire':'campfire_log','tall_grass':'grass_block_top','lectern':'lectern_front','stone_brick_wall':'stone_bricks','iron_bars':'iron_bars','chain':'chain','spruce_fence':'spruce_planks','anvil':'anvil','soul_campfire':'soul_campfire_log'}
 q=alt.get(b,b.removeprefix('waxed_'))
 for k in (q,q+'_side',q+'_front',q+'_top',q.replace('_wall','s'),q.replace('_slab','s'),q.replace('_stairs','s'),q.replace('_wall',''),q.replace('_slab',''),q.replace('_stairs',''),'stone'):
  file=prefix+k+'.png'
  if file in jar.namelist():break
 a=np.array(Image.open(io.BytesIO(jar.read(file))).convert('RGBA').crop((0,0,16,16)),float)
 rgb=a[:,:,:3];alpha=a[:,:,3:]/255
 if b in ['oak_leaves','dark_oak_leaves','grass_block','vine']:rgb*=([.35,.61,.22] if 'dark' in b else [.53,.76,.29])
 if b=='water':rgb*=[.24,.56,.88]
 avg=(rgb*alpha).sum((0,1))/max(1,alpha.sum())
 rgb=rgb*alpha+avg*(1-alpha)
 return rgb.astype('uint8'),k
def load(path):
 d=gzip.decompress(path.read_bytes());p,s,start=read(d)
 root=nb.File.parse(io.BytesIO(d[:start-4]+bytes(5)))
 a=np.zeros(tuple(root['size']),np.uint8);a[tuple(p.T)]=s+1
 assert np.count_nonzero(a)==len(p)
 return a,root['palette']
def prep(name,populate=None):
 plan=json.loads((out/(name+'.json')).read_text())
 a,pal=load(out/(name+'.nbt'));old,vpal=load(Path('../planet-bosses')/plan['v1'])
 region=a[tuple(slice(v,v+d) for v,d in zip(plan['v1offset'],old.shape))]
 assert np.all(region[old>0]==old[old>0]) and pal[:len(vpal)]==vpal
 colors=[];lut=np.zeros(256,'uint8');mapping={}
 for j,entry in enumerate(pal,1):
  b=entry['Name'].split(':')[-1];tex,k=texture(b);mapping[b]=k
  lut[j]=0 if b in ['air','structure_void','cave_air'] else j
  colors.append(bytes([int(any(u in b for u in ['lantern','froglight','shroomlight','glowstone','lava','campfire','torch']))])+tex.tobytes())
 for label,w in [(name,a),(name+'-v1',old)]:
  with (tmp/(label+'.bin')).open('wb') as f:
   f.write(struct.pack('>4i',*w.shape,len(pal)));f.write(b''.join(colors));f.write(lut[w].tobytes())
 (tmp/(name+'.textures')).write_text(json.dumps(mapping))
 for j,entry in enumerate(pal,1):
  if entry['Name'].split(':')[-1] in ['water','lava','chain','torch','campfire','iron_bars']:lut[j]=0
 g=lut[a]>0
 walk=g&~np.roll(g,-1,1)&~np.roll(g,-2,1)
 off=np.array(plan['courtFloorLocal'])
 q=deque([tuple(map(int,off))]);seen=set(q)
 X,Y,Z=g.shape
 while q:
  x,y,z=q.popleft()
  for u,v in ((x+1,z),(x-1,z),(x,z+1),(x,z-1)):
   if 0<=u<X and 0<=v<Z:
    for h in (y,y+1,y-1):
     if 0<=h<Y-2 and walk[u,h,v] and (u,h,v) not in seen and (h<=y or not g[x,y+3,z]) and (h>=y or not g[u,h+3,v]):
      seen.add((u,h,v));q.append((u,h,v))
 if populate:populate(name,plan,a,pal,seen,walk)
 bad=[]
 for route in plan['routesRelativeToCourt']:
  for p in route:
   u,h,v=map(int,off+p)
   if not any((u+l,h+k,v+r) in seen for l in range(-3,4) for r in range(-3,4) for k in [-1,0,1]):bad.append(p)
 print(name,len(seen),len(bad),bad[:5],flush=True)
 (tmp/(name+'.check')).write_text(json.dumps(bad))
if __name__=='__main__':
 for name in sys.argv[1:] or names:prep(name)
