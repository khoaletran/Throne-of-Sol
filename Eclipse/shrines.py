"""V2 shrine geometry. All offsets use the surveyed floor, south (+Z) faces the entrance."""
from math import cos,sin,pi,hypot,radians
from collections import defaultdict
from itertools import groupby
import json

def design(i):
    blocks={}
    walk={}
    nodes=[]
    stone='polished_blackstone_bricks oxidized_cut_copper red_sandstone deepslate_tiles sandstone blue_ice dark_prismarine mossy_stone_bricks'.split()[i]
    trim='smooth_basalt waxed_cut_copper red_terracotta polished_tuff cut_sandstone calcite prismarine_bricks dark_oak_wood'.split()[i]
    light='shroomlight ochre_froglight glowstone pearlescent_froglight ochre_froglight sea_lantern sea_lantern verdant_froglight'.split()[i]
    gold='waxed_cut_copper' if i==1 else 'chiseled_polished_blackstone' if i==0 else 'gold_block'
    def put(x,y,z,m):
        blocks[round(x),round(y),round(z)]=m
    def post(x,z,a,b,m):
        for h in range(a,b+1):put(x,h,z,m)
    def pad(x,z,y,m=None):
        walk[x,z]=(y,m or stone)
    def disk(x,z,r,y,m=None,octagon=False):
        for a in range(-r,r+1):
            for b in range(-r,r+1):
                if (abs(a)+abs(b)<=r*1.42 if octagon else hypot(a,b)<=r+.2):
                    pad(x+a,z+b,y,m or (trim if hypot(a,b)>r-1 else stone))
    def line(x,z,X,Z,w=2,y=0,m=None):
        n=max(abs(X-x),abs(Z-z),1)*2
        for k in range(n+1):
            a,b=round(x+(X-x)*k/n),round(z+(Z-z)*k/n)
            disk(a,b,w,y,m or stone)
    def ring(x,y,z,r,m,tilt=0,gap=0):
        for j in range(gap,360-gap):
            a=radians(j)
            put(x+r*cos(a),y+r*sin(a)*sin(tilt),z+r*sin(a)*cos(tilt),m)
    def spire(x,z,h,y=0):
        for k in range(h):
            w=2 if k<2 else 1 if k<h-4 else 0
            for a in range(-w,w+1):
                for b in range(-w,w+1):
                    if abs(a)+abs(b)<=w:
                        put(x+a,y+k,z+b,light if k==h-5 else trim if k%5==1 else stone)
        put(x,y+h,z,'lightning_rod' if i==3 else 'polished_blackstone_wall')
    def device(x,y,z,title,m='chiseled_copper'):
        put(x,y-1,z,light)
        put(x,y,z,m)
        nodes.append((x,y,z,title))
    base=(0,0,0,3,0,0,-5,0)[i]
    if i==0:
        for x,z in [(4,16),(13,4)]:
            for a in range(-x,x+1):
                for b in range(-z,z+1):pad(a,b,0,trim if abs(a)==x or abs(b)==z else stone)
        disk(0,0,9,0,octagon=True)
        for s in (-1,1):
            x=s*15
            line(0,-3,x,-6)
            disk(x,-6,6,0,octagon=True)
            for a in (-4,4):
                for b in (-4,4):spire(x+a,-6+b,8)
            for k in range(5):
                ring(x,7+k,-6,5-k,trim)
            post(x,-6,12,16,'polished_basalt')
            ring(x,1,-6,2,'polished_blackstone_brick_slab')
            device(x,1,-6,'Nhóm lò '+('Tây' if s<0 else 'Đông'),'campfire[lit=false]')
            for t in (-1,1):
                spire(s*6,t*6,21)
                post(s*2,t*2,8,18,'chain')
                for a in range(-6,7):
                    h=13+5-abs(a)
                    put(a,h,t*6,trim);put(s*6,h,a,trim)
                    put(a,18,t*2,stone)
        for h in range(19,29):
            ring(0,h,0,(28-h)*.74,stone if h%3 else 'waxed_cut_copper')
        for h,r in [(5,3),(6,3),(7,2.6),(8,2.3),(9,1.4)]:
            ring(0,h,0,r,'waxed_cut_copper' if h%2 else 'waxed_copper_block')
        post(0,0,5,9,'chain')
        put(0,4,0,'waxed_copper_block')
        device(0,3,0,'Gõ chuông đồng','bell[attachment=ceiling]')
    elif i==1:
        disk(0,0,12,0)
        for x,z in list(walk):
            if hypot(x,z)>9:pad(x,z,1,trim)
        for j,(x,z,h) in enumerate([(-19,8,18),(0,-20,22),(19,8,25)]):
            line(0,0,x,z,2,1,trim)
            disk(x,z,5,1)
            a=x+(3 if x>0 else -3 if x<0 else 0)
            b=z if x else z-3
            for k in range(2,h+1):
                ring(a,k,b,1.6 if k<h-1 else 2.2,light if k==h-2 else trim if k%4==0 else stone)
            put(a,h,b,'campfire')
            for k in range(1,10):
                put(round(x*k/10),2,round(z*k/10),'oxidized_copper_grate')
            device(x,2,z,'Van '+['Thấp','Trung','Cao'][j])
        for s in [-1,1]:
            for a in range(-6,7):
                put(s*8,6-abs(a)//3,a,'waxed_cut_copper')
                if abs(a)==6:post(s*8,a,1,4,'waxed_cut_copper')
        # Keep the floor immediately around the lodestone clear.
        disk(0,0,5,0)
    elif i==2:
        for x in range(-19,20):
            for z in range(-19+abs(x),20-abs(x)):
                d=abs(x)+abs(z)
                split=abs(x-z-4)<=1 and abs(z)>3 and abs(z)<14
                pad(x,z,-1 if split else 0,'magma_block' if split else trim if d>16 else stone)
                if d==19 and abs(x)>3 and abs(z)>3:post(x,z,1,1+(x-z)%3,trim)
        for j,(x,z,y) in enumerate([(-22,6,3),(20,-10,5),(0,-15,0)]):
            if j!=2:
                line(0,0,x,z)
                disk(x,z,5,y,octagon=True)
                line(0,0,x+(6+y)*(1 if x<0 else -1),z,1)
                for step in range(y):
                    for w in range(-1,2):pad(x+(6+step)*(1 if x<0 else -1),z+w,y-step-1,trim)
                # Breach the old diamond rampart exactly where the raised stair passes through.
                for x0 in range(min(x,0),max(x,0)+1):
                    for z0 in range(z-1,z+2):
                        for height in range(1,4):blocks.pop((x0,height,z0),None)
            for h in range(1,13):
                a=x+2+h//5
                put(a,y+h,z,trim)
                if h>=9:
                    for n in range(1,6):
                        if h>9+(n%3) or n<3:put(a-n,y+h,z,'red_wool')
            device(x,1+y,z,'Kéo cờ '+str(j+1),'chiseled_red_sandstone')
    elif i==3:
        disk(0,0,12,3,octagon=True)
        for s in [-1,1]:
            line(0,0,s*24,s*10,2,3,'purple_stained_glass')
            disk(s*24,s*10,5,3,octagon=True)
            for j in range(4):
                ring(s*24,2-j,s*10,4-j,trim)
            device(s*24,4,s*10,'Nối mạch '+('1' if s<0 else '2'),'amethyst_block')
            for t in [-1,1]:
                for h in range(4,29):
                    r=8-(h-4)**2/80
                    put(s*r,h,t*r,light if h%6==0 else trim)
                    put(s*(r+1),h,t*r,'amethyst_block')
                post(s*8,t*8,4,11,stone)
        put(0,28,0,'sea_lantern')
        for z in range(13,18):
            for x in range(-2,3):pad(x,z,max(0,15-z),trim)
        disk(0,0,6,3)
    elif i==4:
        disk(0,0,14,0)
        for r in (8,12,14):ring(0,0,0,r,trim if r!=12 else gold)
        for a in range(0,360,30):
            x,z=round(12*cos(radians(a))),round(12*sin(radians(a)))
            put(x,0,z,light)
            if x!=12 and z!=12:post(x,z,1,3,'chiseled_sandstone')
        for s in [-1,1]:
            for k in range(25):
                x=s*k;z=round(-14*(k/24)**2)
                disk(x,z,2,0,trim)
            disk(s*24,-14,4,0)
            device(s*24,1,-14,'Vòng '+('Ngoài' if s<0 else 'Trong'),'chiseled_sandstone')
            ring(0,18,0,17 if s<0 else 13,trim if s<0 else gold,s*radians(25),15)
        for x in range(2,15):put(x,0,0,light if x%2 else gold)
    elif i==5:
        disk(0,0,10,0)
        for j in range(6):
            a=radians(60*j)
            for k in range(6,28):
                for t in range(-6,7):
                    if abs(t)>(30-k)/4:continue
                    x=round(k*cos(a)-t*sin(a));z=round(k*sin(a)+t*cos(a))
                    pad(x,z,0,stone if x<0 else trim)
            for s in [-1,1]:
                for h in range(1,17):
                    r=17+h*.577
                    x=r*cos(a)-s*4*sin(a);z=r*sin(a)+s*4*cos(a)
                    put(x,h,z,'packed_ice' if x<0 else trim)
                    if h<10:put(x,h,z+1,'blue_ice')
        for x in range(-26,27):
            y=17+round(3*sin(.24*x))
            for n in range(4):put(x,y+n,5*sin(x*.21),['cyan_stained_glass','lime_stained_glass','light_blue_stained_glass','purple_stained_glass'][n])
        for s in [-1,1]:
            disk(s*26,0,3,0,stone if s<0 else trim)
            device(s*26,1,0,'Lửa Lam' if s<0 else 'Lửa Ấm','soul_lantern' if s<0 else 'lantern')
            device(s*5,1,0,'Đài Lam' if s<0 else 'Đài Bình Minh','chiseled_quartz_block')
    elif i==6:
        for s in [-1,1]:
            for k in range(110):
                a=radians(k-84)
                r=11+17*k/109
                disk(round(s*r*cos(a)),round(s*r*sin(a)),3,0,trim)
            line(15*s,0,25*s,12*s,2)
            disk(25*s,12*s,4,0)
            for j in [-1,0,1]:
                for h in range(15):
                    x=s*(12-(h/5)**2)
                    put(x,h,j*6,'bone_block')
                    put(x,h,j*6+1,'bone_block')
        disk(0,0,16,0)
        for x,z in list(walk):
            r=hypot(x,z)
            if r<=14:pad(x,z,max(-5,int(r)-14),stone if r<9 else trim)
        for j,(x,z) in enumerate([(-25,-12),(0,-15),(25,12),(0,15)]):
            device(x,1,z,'Cửa xả '+str(j+1),'chiseled_tuff')
            put(x,0,z,'dark_prismarine')
        for s in [-1,1]:
            for t in [-1,1]:
                x,z=s*5,t*5
                post(x+s,z,-4,5,trim)
                put(x+s,6,z,'dark_prismarine')
                put(x,7,z,trim)
    else:
        for j,(x,z) in enumerate([(-28,-14),(28,-14),(-23,17),(23,17),(0,-26)]):
            line(0,0,x,z,2,0,'dark_oak_wood')
            disk(x,z,3,0)
            for k in range(9,25):
                a,b=x*k/25,z*k/25
                put(a+2,1+(24-k)//5,b,'dark_oak_wood')
                put(a+2,1,b,'rooted_dirt')
            if j in (0,3,4):device(x,1,z,'Chém Lõi Rễ','verdant_froglight')
        disk(0,0,12,0)
        for h in range(1,33):
            for j in range(10):
                a=j*pi/5+.042*h
                r=10+sin(j+h*.2)*1.4-3*sin(pi*h/32)
                x,z=r*cos(a),r*sin(a)
                if h>5 or all(abs(sin(a-q))>.24 for q in [-2.68,-.46,2.5,.64,-pi/2,pi/2]):
                    for t in [-1,0,1]:
                        put(x+t*cos(a),h,z+t*sin(a),'dark_oak_wood' if j%3 else 'stripped_dark_oak_wood')
            if h>6:put(0,h,0,light if h%4==0 else 'dark_oak_wood')
        for j in range(14):
            a=j*pi/7
            x,z=round(12*cos(a)),round(12*sin(a))
            for n in range(14):put(n*cos(a),19+j%6+n*.4,n*sin(a),'dark_oak_wood')
            for dx in range(-7,8):
                for dz in range(-7,8):
                    if hypot(dx,dz)>7:continue
                    y=26+j%6-round(hypot(dx,dz)*.6)
                    put(x+dx,y,z+dz,('flowering_' if (dx*3+dz+j)%7==0 else '')+'azalea_leaves[persistent=true]')
        for s in [-1,1]:
            for n in range(-2,3):
                post(s*2,n,1,4,trim);post(n,s*2,1,4,trim)
        for x in range(-2,3):
            for z in range(-2,3):put(x,5,z,trim)
    # Keep the route from the south above the surveyed terrain and at most one step per block.
    end=[16,13,20,17,15,11,17,13][i]
    for z in range(end,end+3):
        for x in range(-2,3):pad(x,z,0,trim)
    for s in [-1,1]:
        put(s*6,base,0,light)
    put(0,base+1,0,'lodestone')
    return walk,blocks,nodes,base,end+2

def emit(i,write,name):
    walk,blocks,nodes,base,entry=design(i)
    # Compress horizontal runs. The clearing pass precedes all masonry and details.
    commands=[]
    def runs(rows):
        for (z,low,high,m),xs in sorted(rows.items()):
            for _,items in groupby(enumerate(sorted(xs)),lambda p:p[1]-p[0]):
                a=[v for _,v in items]
                if a[0]==a[-1] and low==high:commands.append(f'setblock ~{a[0]} ~{low} ~{z} {m}')
                else:commands.append(f'fill ~{a[0]} ~{low} ~{z} ~{a[-1]} ~{high} ~{z} {m}')
    clear,found,detail=defaultdict(list),defaultdict(list),defaultdict(list)
    for (x,z),(y,m) in walk.items():
        if i!=3 or y==0 or hypot(x,z)<12:found[z,-9,y-1,('deepslate_bricks' if i!=5 else 'packed_ice')].append(x)
        suspended=i==3 and y>0 and hypot(x,z)>=12
        clear[z,-4 if suspended else y+1,14,'air'].append(x)
        blocks.setdefault((x,y,z),m)
    for (x,y,z),m in blocks.items():
        assert max(abs(x),abs(z))<=31 and -9<=y<=33,(i,x,y,z)
        detail[z,y,y,m].append(x)
    runs(clear);runs(found);runs(detail)
    for k,(x,y,z,title) in enumerate(nodes):
        assert blocks[x,y,z]!='air'
        label=json.dumps(dict(text=title,color='gold'),ensure_ascii=False)
        commands.append(f'summon text_display ~{x+.5} ~{y+1.35} ~{z+.5} {{Tags:["sigil_{i}_{k}"],billboard:"center",text:\'{label}\'}}')
    # Save batch index only after the section has been placed.
    chunks=[commands[k:k+210] for k in range(0,len(commands),210)]
    for k,cmd in enumerate(chunks):
        write(f'conquest/v2/r{i}_{k}', '\n'.join(cmd))
    y=base+1
    write(f'conquest/v2/r{i}_{len(chunks)}',f"""summon marker ~ ~{y} ~ {{Tags:["td","ruin{i}","sol_v2"]}}
summon interaction ~ ~{y} ~ {{Tags:["td","call{i}"],width:1.25f,height:1.25f,response:1b}}
scoreboard players set #r{i} td 1""")
    print('V2',name,len(walk),'columns',len(chunks),'batches',entry,'entrance')
