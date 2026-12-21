"""Check all room pairs and build a texture-based reference sheet from the actual templates."""
import sys,struct,subprocess,os,json
from pathlib import Path
from PIL import Image,ImageDraw,ImageFont
import numpy as np
repo=Path.cwd()
assets=repo/'Eclipse/__pycache__/habitats/assets/data/solhab/structure'
dest=repo/'Eclipse/habitats/review'
work=repo/'Eclipse/__pycache__/habitats'
src=repo/'minecraft-builds/planet-bosses-v4'
os.chdir(src)
sys.path.insert(0,str(src))
from check import load,texture
jdk=Path.home()/'.jdks/ms-21.0.8/bin'
subprocess.run([jdk/'javac.exe','-d',work,'View.java'],check=True)
canvas=Image.new('RGB',(1850,2060),'#eeeae1')
draw=ImageDraw.Draw(canvas)
font=ImageFont.truetype('C:/Windows/Fonts/arialbd.ttf',25)
small=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',18)
titles=['Sao Thủy','Sao Kim','Sao Hỏa','Sao Mộc','Sao Thổ','Thiên Vương','Hải Vương','Trái Đất']
draw.text((25,15),'THRONE OF SOL    /    48 KIỂU NHÀ     •     PHƯƠNG ÁN NỘI THẤT A',font=font,fill='#373c39')
plans=Image.new('RGB',(2130,1360),'#faf8f3')
ink=ImageDraw.Draw(plans)
ink.text((20,20),'THRONE OF SOL    /    MẶT BẰNG BỎ MÁI     •     CẶP NỘI THẤT A / B',font=font,fill='#232626')
for j in range(6):
 ink.text((250+j*322,70),f'MẪU 0{j+1}    A / B',font=small,fill='#323639')
palettes={}
rows=[]
atlas=np.zeros((8*17,17,12*17),np.uint8)
for i in range(8):
 draw.text((18,172+245*i),titles[i],font=font,fill='#684027')
 ink.text((15,157+i*154),titles[i],font=font,fill='#232626')
 designs=set()
 for j in range(6):
  variants=[]
  for v in range(2):
   key=f'lot_{i}_{j}_{v}'
   a,p=load(assets/(key+'.nbt'))
   assert a.shape==(13,17,13) and a[6,0,:].all() and not a[6,1:4,:].any(),(key,a.shape,a[6,0,:],a[6,1:4,:])
   # Mirror the server's inner aisle placement before exporting the preview.
   spots=[]
   for dz in (-3,3,0,-1,1,4,-4):
    for dx in ((1,-1) if not v else (-1,1)):
     if len(spots)>=[1,2,3,2,4,2][j]:break
     if a[6+dx,0,6+dz] and not a[6+dx,1:3,6+dz].any() and all(abs(dx-u)+abs(dz-r)>1 for u,r in spots):
      spots.append((dx,dz))
   assert len(spots)==[1,2,3,2,4,2][j],(key,spots)
   blocks=[b['Name'].split(':')[1] for b in p]
   lut=[0]+[palettes.setdefault(b,len(palettes)+1) for b in blocks]
   a=np.array(lut,dtype=np.uint8)[a];variants.append(a)
   x,z=i*17,(2*j+v)*17;atlas[x:x+13,:,z:z+13]=a
   for u in range(13):
    for r in range(13):
     x0=192+j*322+v*149+10*u
     z0=104+i*154+10*r
     if a[u,0,r] or a[u,1,r]:
      color='#282b2a' if a[u,1,r] and a[u,3,r] else '#878b88' if a[u,1,r] else '#dcdedb'
      ink.rectangle((x0,z0,x0+9,z0+9),fill=color)
   if v==0:
    designs.add((a[:,0,:]>0).tobytes())
    img=work/(key+'.png')
    rows.append((img,i,j))
  assert not np.array_equal(*variants)
 assert len(designs)==6,(i,len(designs))
plans.save(dest/'mat-bang.png')
# Render each lot separately to avoid nearby structures obscuring the front.
for img,i,j in rows:
 sub=atlas[i*17:i*17+13,:,j*34:j*34+13]
 with (work/'piece.bin').open('wb') as f:
  f.write(struct.pack('>4i',*sub.shape,len(palettes)))
  for b in palettes:f.write(bytes([int('light' in b or 'lantern' in b)])+texture(b)[0].tobytes())
  f.write(sub.tobytes())
 (work/'piece.txt').write_text(f'{img.name} 2 552 464 26 20 32 6 5 6 21 1000')
 subprocess.run([jdk/'java.exe','-XX:ActiveProcessorCount=2','-cp','.','View','piece.bin','piece.txt'],cwd=work,check=True)
 canvas.paste(Image.open(img).resize((276,232)),(165+278*j,59+i*245))
canvas.save(dest/'houses.jpg',quality=94)
canvas.resize((740,824)).save(work/'small.jpg')
print('96 templates, 48 distinct footprints within the 8 families, all centre lanes open')
