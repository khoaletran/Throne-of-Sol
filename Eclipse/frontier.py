"""Bake the optional Sol outposts. Uses local house exports and the Lodestone plaza."""
import sys,io,gzip,json
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
root=Path(__file__).resolve().parent
sys.path.insert(0,str(root/'__pycache__/landscape/lib'))
import nbtlib as n
from nbtlib import String as S,Int as I,Compound as C,List as L
assets=root.parent/'minecraft-builds/sol-worldgen'
files={}
def add(folder,name,obj):
    files[f'data/sol/{folder}/frontier/{name}.json']=json.dumps(obj,separators=(',',':')).encode()
def block(t,x,y,z,name,props=None,extra=None):
    pal=t['palette']
    state=C({'Name':S('minecraft:'+name)})
    if props:state['Properties']=C({k:S(v) for k,v in props.items()})
    if state not in pal:pal.append(state)
    cell=C({'pos':L[I]([x,y,z]),'state':I(pal.index(state))})
    if extra:cell['nbt']=extra
    t['blocks'].append(cell)
def joint(t,x,z,face,pool=None):
    tag=C({k:S(v) for k,v in dict(id='minecraft:jigsaw',name='sol:door',target='sol:door',pool='sol:frontier/'+pool if pool else 'minecraft:empty',joint='aligned',final_state='minecraft:air').items()})
    t['blocks'][:]=[b for b in t['blocks'] if tuple(b['pos'])!=(x,1,z)]
    block(t,x,1,z,'jigsaw',{'orientation':face+'_up'},tag)
def template(name,t):
    out=io.BytesIO()
    t.write(out)
    files['data/sol/structure/frontier/'+name+'.nbt']=gzip.compress(out.getvalue(),mtime=0)
def pool(name,entries):
    add('worldgen/template_pool',name,dict(name='sol:frontier/'+name,fallback='minecraft:empty',elements=[dict(weight=1,element=dict(element_type='minecraft:single_pool_element',location='sol:frontier/'+item,processors='minecraft:empty',projection='rigid')) for item in entries]))
def structure(name,biomes,alt,terrain,spacing,salt):
    info=dict(type='minecraft:jigsaw',biomes=biomes,step='surface_structures' if alt>=0 else 'underground_structures',terrain_adaptation=terrain,spawn_overrides={},start_pool='sol:frontier/'+name,size=1,start_height={'absolute':alt},max_distance_from_center=48,use_expansion_hack=False)
    if alt==0:info['project_start_to_heightmap']='WORLD_SURFACE_WG'
    add('worldgen/structure',name,info)
    add('worldgen/structure_set',name,dict(structures=[dict(structure='sol:frontier/'+name,weight=1)],placement=dict(type='minecraft:random_spread',spacing=spacing,separation=spacing//2,salt=salt)))
directions=[(6,0,'north'),(6,12,'south'),(0,6,'west'),(12,6,'east')]
worlds=['sol:'+s for s in 'thuy kim hoa moc tho bang hai'.split()]
with ZipFile(next((root/'Throne-Of-Sol-1.1.4').glob('*Balance-test-LOCAL.zip'))) as pack:
 with ZipFile(io.BytesIO(pack.read(next(k for k in pack.namelist() if 'sol-habitats' in k)))) as houses:
    for i,world in enumerate(worlds):
        name='station_'+str(i)
        t=n.load(assets/'plaza.nbt')
        for x,z,d in directions:joint(t,x,z,d,'houses_'+str(i))
        template(name,t);pool(name,[name])
        lots=[]
        for j in range(6):
            for v in range(2):
                lot=f'lot_{i}_{j}_{v}'
                house=n.File.parse(io.BytesIO(gzip.decompress(houses.read('data/solhab/structure/'+lot+'.nbt'))))
                joint(house,6,0,'north')
                template(lot,house);lots.append(lot)
        pool('houses_'+str(i),lots)
        structure(name,[world],0,'beard_box',48,786800+i)
for kind in ['vault','crypt','library']:
    t=n.File({'size':L[I]([13,9,13]),'palette':L[C](),'blocks':L[C](),'entities':L[C](),'DataVersion':I(3955)})
    for x in range(13):
        for z in range(13):
            a,b=abs(x-6),abs(z-6)
            for y in range(9):
                wall=max(a,b)==6
                material='air'
                if y in (0,8):material='chiseled_tuff_bricks' if a==b else 'deepslate_tiles'
                elif wall:
                    material='cracked_deepslate_bricks' if (x+y+z)%7==0 else 'deepslate_bricks'
                    if min(a,b)<2 and y<5 and (kind=='vault' or z==0):material='air'
                elif a==b==4:material='ochre_froglight' if y==5 else 'polished_basalt'
                elif kind=='library' and a==5 and b<4 and y<5:material='bookshelf'
                elif kind=='crypt' and a==3 and b<=3 and y==1:material='chiseled_deepslate'
                elif kind=='vault' and x==z==6 and y==1:
                    block(t,x,y,z,'spawner',extra=C({'id':S('minecraft:mob_spawner'),'SpawnData':C({'entity':C({'id':S('minecraft:zombie')})})}));continue
                elif x==z==6 and y==7:material='shroomlight'
                elif x==z==6 and y==1 and kind!='vault':
                    block(t,x,y,z,'chest',extra=C({'id':S('minecraft:chest'),'LootTable':S('minecraft:chests/simple_dungeon')}));continue
                block(t,x,y,z,material)
    if kind=='vault':
        for x,z,d in directions:joint(t,x,z,d,'rooms')
    else:joint(t,6,0,'north')
    template(kind,t)
pool('vault',['vault']);pool('rooms',['crypt','library'])
structure('vault',worlds,-24,'bury',36,786815)
t=n.load(assets/'plaza.nbt')
for cell in t['blocks']:cell['pos'][1]=I(cell['pos'][1]+6)
t['size'][1]=I(17)
for x in range(13):
    for z in range(13):
        for dy in range(6-max(abs(x-6),abs(z-6))):
            block(t,x,5-dy,z,'basalt' if dy%2 else 'tuff')
template('sky',t);pool('sky',['sky'])
structure('sky',worlds,184,'none',56,786816)
with ZipFile(root/'resources/sol/frontier.zip','w',ZIP_DEFLATED) as out:
    for key,data in files.items():out.writestr(key,data)
print('Baked',len(files),'resources')
