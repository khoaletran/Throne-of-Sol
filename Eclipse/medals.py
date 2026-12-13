from pathlib import Path
import struct,zlib,json,math
root=Path(__file__).resolve().parent/'bin/assets'
def png(p,pixels):
 def u(i):return struct.pack('>I',i)
 def part(k,b):return u(len(b))+k+b+u(zlib.crc32(k+b))
 p.parent.mkdir(exist_ok=True,parents=True)
 p.write_bytes(b'\x89PNG\r\n\x1a\n'+part(b'IHDR',u(32)+u(32)+bytes([8,6,0,0,0]))+part(b'IDAT',zlib.compress(b''.join(b'\0'+bytes(row) for row in pixels)))+part(b'IEND',b''))
def obj(path,data):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data))
def model(key):return dict(parent='minecraft:item/generated',textures=dict(layer0=key))
colors=[0xa19a91,0xffb542,0xdc5528,0xf7d5ac,0xe6b950,0x64f1f6,0x3774e9,0x3ea8de,0xffc534]
item=model('minecraft:item/echo_shard');item['overrides']=[]
for i,c in enumerate(colors):
 rows=[]
 for y in range(-16,16):
  row=[]
  for x in range(-16,16):
   d=math.hypot(x,y);r=9 if i in (4,5,8) else 12
   v=c;show=d<=r
   if i==0:
    if x>4:v=0xffac32
    if min(math.hypot(x+5,y+3),math.hypot(x,y-6))<3:v=0x595666
   if i in (1,3) and int(y+math.sin(x/4)*1.8)%6<3:v=0xb75122 if i==1 else 0xac5b42
   if i==2 and y<-8:v=0xffdeb4
   if i==3 and math.hypot((x-4)*.6,y-3)<3:v=0xde4822
   if i in (4,5):
    a,b=(x,y) if i==4 else (y,-x)
    if .73<(a/15)**2+((b+a*.33)/4)**2<1.25 and (d>r or b+a*.33>0):v=0xffecad if i==4 else 0xdbfcff;show=True
   if i==6 and abs(y-3*math.sin(x/4))<2:v=0x94ebff
   if i==7 and math.sin(x/3)+math.cos(y/2)+math.sin((x-y)/4)>.35:v=0x75c952
   if d<=r and d>r-1:v=0xffde8b
   if i==8:
    if d<6:show=False
    if 10<d<15 and abs(math.sin(math.atan2(y,x)*6))<.31:show=True
   k=max(.4,1-(x+y)*.026)
   row.extend([min(255,int(k*((v>>s)&255))) for s in (16,8,0)]+[255 if show else 0])
  rows.append(row)
 key=f'solrpg:item/m{i}'
 png(root/f'solrpg/textures/item/m{i}.png',rows)
 obj(root/f'solrpg/models/item/m{i}.json',model(key))
 item['overrides'].append(dict(predicate=dict(custom_model_data=801+i),model=key))
obj(root/'minecraft/models/item/echo_shard.json',item)
