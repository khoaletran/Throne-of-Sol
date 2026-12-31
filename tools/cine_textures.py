"""Deterministic film assets for 22 powers. Run from the project root."""
from pathlib import Path
import json,math,random
from math import sin,cos,pi
import numpy as np
from PIL import Image,ImageDraw,ImageFilter
root=Path(__file__).resolve().parents[1]/'Eclipse/resources'
W,H,S=512,288,3
schools={
'hoa':'450905 ff5319 fff18a','loi':'091543 446be4 ecffff','thuy':'022745 17b8ec dffffc',
'bong_toi':'080314 50258a e08bff','anh_sang':'603909 ffe477 ffffff','bang':'102853 89dfff f5ffff',
'gio':'053943 79eed1 f1fff6','moc':'112a0d 55bc31 f5ffac','thach':'2c1511 997357 ff9231',
'cat_khong_gian':'0d0c1c c5c3dc ffffff','trong_luc':'12072f 9052ee fbb1ff','khe_gio':'412009 ef9b2a fff7aa',
'dich_chuyen':'04294b 14eced e7fffd','phan_than':'111a36 719acb eafaff','to_tuyen':'221436 a59dc7 f9fcff',
'ho_linh':'10264a 48f6ca ffe9ff','fenrir':'101830 5484b5 cbfaff','roc':'102942 47b5d5 fdf7d8',
'nemea':'401904 dc9520 fff6a3','cu_the':'261916 8f8175 ffd491','hat_nhan':'061d63 44baff ffffff','kiem_linh':'121e32 77a4ca fff4ce'}
assert set(schools)=={p['slug'] for p in json.loads((root/'data/solrpg/solmagic/registry.json').read_text(encoding='utf8'))['powers']}
def smooth(x):
    v=np.clip(x,0,1);return v*v*(3-2*v)
def mix(a,b,t):return tuple(round(i+(j-i)*t) for i,j in zip(a,b))
def build(key,index):
    dest=root/'assets/solrpg/textures/cine40'/key;dest.mkdir(parents=True,exist_ok=True)
    R=random.Random(index+1247);U=R.uniform
    D,M,L=[tuple(bytes.fromhex(s)) for s in schools[key].split()]
    shade=mix(D,M,.42);pale=mix(M,L,.56)
    def save(im,name):
        val=np.array(im);val[val[:,:,3]==0]=0
        Image.fromarray(val).save(dest/(name+'.png'))
        (dest/(name+'.png.mcmeta')).write_text('{"texture":{"blur":true,"clamp":true}}\n')
    Y,X=np.mgrid[:H,:W];x=np.minimum(X+.5,W-X-.5)/W;y=np.minimum(Y+.5,H-Y-.5)/H
    mask=1-smooth((np.minimum(x,y)-.064)/.025)
    def noise(n):return np.asarray(Image.fromarray(np.random.default_rng(100*index+n).random((n,n*2)).astype('f')).resize((W,H),Image.Resampling.BICUBIC))
    z=.5*noise(8)+.32*noise(21)+.18*noise(77)
    depth=.010+.08*np.exp(-np.maximum(x,y)*9)
    if key in ('hoa','thuy','moc'):depth=depth+.021*(Y/H)**6
    if key in ('loi','fenrir'):depth=depth+.016*(1-Y/H)**5
    v=np.minimum(x,y)/(depth*(.45+z))
    if key in ('bong_toi','loi','hoa','gio','thuy'):v+=.23*np.sin(z*23+v*4+X*.018)
    w=smooth((v-.02)/.74)
    rgb=np.array(D)+(np.array(M)-D)*w[:,:,None]
    alpha=(.62+.31*(1-w))*(1-smooth((v-.48)/.73))
    bg=Image.fromarray(np.clip(np.dstack((rgb,alpha*255)),0,255).astype('uint8'))
    def line(ps,col,width=1,op=215):
        pen.line([(round(a*S),round(b*S)) for a,b in ps],(*col,op),width=max(1,round(width*S)),joint='curve')
    def poly(ps,col,op=178):pen.polygon([(round(a*S),round(b*S)) for a,b in ps],(*col,op))
    def dot(p,r,col,op=222):
        x,y=p;pen.ellipse(((x-r)*S,(y-r)*S,(x+r)*S,(y+r)*S),(*col,op))
    def arc(p,rx,ry,rot,c,width=1,start=0,end=2*pi):
        line([(p[0]+rx*cos(t)*cos(rot)-ry*sin(t)*sin(rot),p[1]+rx*cos(t)*sin(rot)+ry*sin(t)*cos(rot)) for t in np.linspace(start,end,53)],c,width)
    def bend(p,q,r):return [tuple((1-t)**2*i+2*t*(1-t)*j+t*t*k for i,j,k in zip(p,q,r)) for t in np.linspace(0,1,25)]
    def bolt(p,q,level=2):
        a,b=p;c,d=q;path=[p]
        for i in range(1,10):
            t=i/10;u=U(-.1,.1)
            v=(a+(c-a)*t-(d-b)*u,b+(d-b)*t+(c-a)*u)
            if level and R.random()<.22:bolt(v,(v[0]+(c-a)*.25+(d-b)*.17,v[1]+(d-b)*.25-(c-a)*.17),level-1)
            path.append(v)
        line(path+[q],M,level+.9,171);line(path+[q],L,.45+.32*level)
    def motif(p,angle,l,b,k):
        def P(x,y):return p[0]+cos(angle)*x*b-sin(angle)*y*l,p[1]+sin(angle)*x*b+cos(angle)*y*l
        def path(*v):return [P(*q) for q in v]
        off=U(-.28,.28);tip=P(off,1)
        if k in ('hoa','bong_toi','ho_linh','thuy','gio','moc','roc','fenrir','khe_gio','nemea'):
            lean={'hoa':-.48,'bong_toi':.71,'ho_linh':.41,'thuy':-.08,'gio':-.32,'moc':.03,'roc':-.16,'fenrir':.38,'khe_gio':-.58,'nemea':.34}[k]
            thick={'thuy':.86,'gio':.27,'moc':.68,'roc':.44,'fenrir':.36,'khe_gio':.18}.get(k,.56)
            pos={'thuy':.04,'ho_linh':.68,'fenrir':.27,'nemea':.48}.get(k,.48)
            left=bend(P(-.17,0),P(lean-thick,pos),tip)
            right=bend(tip,P(lean+thick,pos),P(.18,0))
            mid=bend(P(0,0),P(lean,pos),tip)
            poly(left+right,M if k!='bong_toi' else D,194)
            poly(mid+right,shade if k not in ('hoa','thuy','fenrir') else pale,154)
            line(left,L,.024*l);line(right,M,.02*l)
            if k in ('moc','roc','gio','nemea'):
                line(mid,L,.018*l)
                for j in range(4,21,2 if k=='roc' else 5):
                    line([mid[j-3],left[j]],pale,l*.019)
                    line([mid[j-3],right[24-j]],D,l*.014)
            if k in ('hoa','ho_linh','nemea'):poly(mid[:17]+right[10:21],L,212)
            if k=='thuy':dot(P(-.14,.22),.065*l,L)
            if k=='bong_toi':line(mid,M,l*.044)
        elif k=='loi':
            v=path((.17,0),(-.36,.57),(.04,.48),(off,1),(.34,.31),(.03,.41))
            poly(v,M,212);line(v[:4],L,.057*l)
        elif k in ('thach','cu_the','cat_khong_gian','anh_sang','bang'):
            if k=='thach':v=path((-.5,.15),(-.31,.83),(off,1),(.6,.62),(.49,.19),(.03,0))
            elif k=='cu_the':v=path((-.31,0),(-.42,.67),(-.22,.95),(.16,1),(.42,.76),(.34,.05))
            elif k=='cat_khong_gian':v=path((-.48,.01),(off,1),(.41,.47),(.26,.31))
            elif k=='anh_sang':v=path((0,0),(-.38,.54),(off,1),(.36,.48))
            else:v=path((-.21,0),(-.34,.39),(off,1),(.36,.38),(.27,.18))
            hub=P(off,.47)
            for i in range(len(v)):poly([v[i-1],v[i],hub],mix(D,M,U(.23,.98)) if i%2 else mix(M,L,U(.06,.64)))
            line(v[:4],L,l*.02)
            if k in ('cu_the','thach'):line(path((-.35,.31),(.18,.42),(-.16,.58),(.33,.71)),L,l*.028)
            if k=='anh_sang':line([hub,tip],(247,173,255),l*.046)
        elif k=='kiem_linh':
            poly(path((-.13,.21),(-.12,.86),(0,1),(.13,.86),(.12,.21)),M,227)
            line(path((-.12,.23),(-.12,.86),(0,1)),L,.028*l)
            line(path((0,0),(0,.87)),shade,l*.047)
            line(path((-.42,.29),(-.21,.22),(.21,.22),(.42,.29)),L,.052*l);dot(P(0,.19),l*.055,L)
        elif k=='phan_than':
            dot(P(0,.16),l*.13,pale)
            poly(path((-.49,.38),(-.14,.28),(.2,.28),(.49,.4),(.22,.78),(off,1),(-.28,.69)),M,163)
            line(path((-.34,.71),(-.48,.39),(-.1,.28)),L,l*.019)
        elif k=='to_tuyen':
            for j in range(3):line(bend(P(-.43,.04*j),P(U(-.2,.2),.64),P(.35,.85+j*.06)),pale,l*.016)
            dot(P(0,.52),.067*l,L)
        else:
            for j in range(3):
                arc(P(0,.47),b*.46,l*(.15 if k=='hat_nhan' else .28),angle+j*(1.05 if k=='hat_nhan' else .27),L if j==0 else M,l*.026,0,(4.5 if k=='dich_chuyen' else 6.28))
            if k!='dich_chuyen':dot(P(0,.47),l*.13,D if k=='trong_luc' else L)
    def snow(p,r):
        for i in range(6):
            theta=i*pi/3
            def ray(t,s):return p[0]+t*r*cos(theta)+s*r*sin(theta),p[1]+t*r*sin(theta)-s*r*cos(theta)
            line([p,ray(1,0)],pale,r*.084)
            for t in [.35,.65]:line([ray(t+.19,-.18),ray(t,0),ray(t+.19,.18)],L,r*.045)
    for stage in ['base','flow','break','shards']:
        layer=Image.new('RGBA',(W*S,H*S));pen=ImageDraw.Draw(layer)
        if stage=='shards':
            for i in range(6):
                p=86+170*(i%3),24+144*(i//3)
                if key=='bang' and i%2:snow((p[0],p[1]+47),U(33,53))
                else:motif(p,U(-.17,.17),U(76,100),U(49,79),key)
            save(layer.resize((W,H),Image.Resampling.LANCZOS),stage);continue
        base=stage=='base';flow=stage=='flow';br=stage=='break'
        for j in range(4):
            sx=1 if j%2==0 else -1;sy=1 if j<2 else -1
            def P(u,v):return (u if sx>0 else W-u,v if sy>0 else H-v)
            def mark(u,v,angle,l,b,k=key):motif(P(u,v),-angle*sx*sy+(pi if sy<0 else 0),l,b,k)
            def filament(u,v,c,w):line(bend(P(1,v),P(U(-4,16),U(-4,12)),P(u,3)),c,w)
            if key=='hoa':
                for i in range(40 if base else 19):
                    u=U(1,200)
                    if flow:dot(P(u,U(1,24)),U(.32,1.47),L)
                    else:mark(u,-2,U(-.3,.54),U(10,30)*(1 if sy<0 else .56),U(5,18))
                for i in range(9):mark(3,U(0,112),U(.07,.45),U(18,49),U(5,16))
            elif key=='loi':
                if base:
                    for i in range(42):dot(P(U(0,227),U(0,9)),U(4,15)*(1 if j<2 else .51),mix(D,M,U(.05,.42)),173)
                for i in range(2 if base else 5 if br else 1):
                    bolt(P(U(0,100),2),P(U(101,246),U(3,16)))
                    bolt(P(7,U(1,23)),P(U(8,37),U(40,126)))
            elif key=='thuy':
                for i in range(3):
                    q=[P(t,(13 if sy<0 else 5)+3*sin(t*.059+i)+3*sin(t*.1+i)+2*i) for t in range(257)]
                    if base:poly([P(0,0)]+q+[P(256,0)],M,148)
                    line(q,L if br else pale,U(.55,1.6))
                for i in range(13):mark(U(1,26),U(3,130),U(0,1),U(6,20),U(4,12))
            elif key=='bong_toi':
                for i in range(17 if base else 6):
                    z=U(10,118)
                    q=[P(U(6,11)+sin(t*.15+z)*6+t*.12,z-t*.65) for t in range(64)]
                    line(q,D if base else M, U(3,7) if base else 1.4)
                    arc(q[-1],8,5,z,M if base else pale,1.44,0,4.93)
                for i in range(6):mark(U(0,140),0,1.2,U(25,92),U(6,23))
            elif key=='anh_sang':
                for i in range(19 if base else 7):
                    t=U(.02,1.55);l=U(24,174)
                    poly([P(2,2),P(l*cos(t),l*sin(t)),P(5,6)],pale if base else L,112)
                for i in range(4):mark(U(3,70),U(2,10),U(.1,1.4),U(10,24),12)
                arc(P(11,9),U(9,22),11,.3,L,1.3)
            elif key=='bang':
                for i in range(13 if base else 6):
                    p=P(U(5,190),U(0,13)) if i%2 else P(U(0,24),U(7,138))
                    snow(p,U(4,17))
                if br:bolt(P(0,77),P(21,2))
            elif key=='gio':
                for i in range(5 if base else 2):
                    q=bend(P(3,U(42,143)),P(U(-13,6),U(-8,6)),P(U(105,256),U(2,17)))
                    line(q,pale,U(.6,2.6),163)
                    arc(q[10],18,7,j,M,.88,0,5.17)
                for i in range(4):mark(U(4,128),U(1,10),1.13,U(10,27),7)
            elif key=='moc':
                for i in range(6):
                    z=U(4,24)
                    q=bend(P(z,U(82,147)),P(U(-18,2),U(-2,8)),P(U(108,225),6))
                    if base:line(q,(73,51,17),U(4,8),233)
                    line(q,M if base else L,U(.54,1.86))
                    if i%2:motif(q[R.randint(8,16)],U(-2,2),U(7,24),14,'moc')
            elif key=='thach':
                for i in range(6):
                    z=U(1,15)
                    q=[P(t,z+sin(t*.07+i)*3+sin(t*.13)*2) for t in range(160)]
                    if base:line(q,mix(D,M,U(.3,.88)),U(3,6))
                    else:line(q,L,.72)
                for i in range(7):mark(U(1,11),U(3,86),1.3,U(15,37),U(9,26))
                if br:bolt(P(4,98),P(28,2))
            elif key=='cat_khong_gian':
                for i in range(8 if base else 4):
                    z=U(17,126);v=U(31,134)
                    poly([P(0,z),P(v,0),P(v-13,0)],D if base else M,213)
                    line([P(0,z),P(v,0)],L,U(.41,1.51))
                    line([P(4,z),P(v+8,0)],shade,.8)
            elif key=='trong_luc':
                p=P(21,15)
                for i in range(6 if base else 3):
                    arc(p,U(24,114),U(4,19),sx*sy*U(-.38,.19),M if base else L,U(.56,1.8),0,U(3,6.28))
                dot(p,8,D,255);arc(p,9,9,0,pale,1.46)
                for i in range(6):mark(U(8,32),U(25,100),1.3,U(4,12),9,'thach')
            elif key=='khe_gio':
                for i in range(5 if base else 2):
                    u,v=U(70,218),U(30,128)
                    q=bend(P(0,v),P(-4,2),P(u,0));z=bend(P(u,0),P(29,14),P(0,v))
                    poly(q+z,D,222);line(q,L,1.36);line(z,M,1.88)
            elif key=='dich_chuyen':
                for i in range(6 if base else 3):
                    p=P(U(0,11),U(17,114)) if i%2 else P(U(20,185),U(0,7))
                    arc(p,U(11,37),U(5,15),i%2*1.57,M,3.2,.21,5.76)
                    arc(p,17,7,i%2*1.57,L,.98,2,6.27)
            elif key=='phan_than':
                for i in range(4 if base else 2):
                    z=U(7,20)
                    for dx in [9,5,0]:mark(z+dx,10+i*29,.15,U(20,36),18)
                    line([P(1,i*23),P(33,i*23+7)],pale,.83)
            elif key=='to_tuyen':
                rays=[P(U(0,6)+i*23,78/(i+1)) for i in range(10)]
                for p in rays:line([P(0,0),p],pale,.81)
                for f in ([.24,.45,.76,1] if base else [.34,.61]):
                    q=[tuple(t*f+s*(1-f) for t,s in zip(p,P(0,0))) for p in rays]
                    for p1,p2 in zip(q,q[1:]):line(bend(p1,((p1[0]+p2[0])*.5,(p1[1]+p2[1])*.5+sy*3),p2),L,.67)
                    dot(q[R.randrange(9)],1.5,L)
            elif key=='ho_linh':
                for i in range(3 if base else 1):
                    mark(2+i*4,2,.23+i*.07,U(73,134),U(18,31))
                    mark(1,3+i*3,1.39,U(70,134),U(13,21))
                for i in range(5):mark(U(15,127),4,.45,15,10,'hoa')
            elif key=='fenrir':
                q=bend(P(1,83),P(8,2),P(248,1));line(q,shade,8);line(q,pale,1)
                if base:mark(9,0,.44,62,27)
                for z in sorted(R.sample(range(23,210),12 if base else 6)):mark(z,1,U(-.5,.47),U(6,23),U(5,14))
                for i in range(3):line([P(3,107+i*9),P(34,34+i*6)],L,.9)
            elif key=='roc':
                for i in range(11 if base else 5):
                    mark(U(0,7),i*10,U(.1,.43),U(27,69),U(9,25))
                    mark(i*16,0,1.42,U(26,62),U(7,17))
            elif key=='nemea':
                for i in range(28 if base else 12):
                    ang=U(.03,1.54);mark(4,5,ang,U(14,69),U(7,19))
                for i in range(3):line([P(55+i*8,1),P(94+i*8,19)],L,1.2)
            elif key=='cu_the':
                for i in range(4):
                    mark(-3,10+24*i,.95+i*.14,[32,42,39,26][i],U(19,25))
                mark(0,107,2.19,38,23)
                if not base:bolt(P(1,19),P(37,85))
            elif key=='hat_nhan':
                p=P(21,14)
                for i in range(3):
                    theta=.24+i*pi/3
                    arc(p,33,8,theta,pale,1.02)
                    dot((p[0]+cos(theta)*31,p[1]+sin(theta)*31),2,L)
                dot(p,6,M);dot(p,4,L)
                if not base:arc(p,U(8,29),19,.52,L,.92)
            elif key=='kiem_linh':
                mark(8,1,1.46,143 if base else 99,24)
                mark(4,8,.17,96,27)
                for i in range(8):
                    z=U(26,146)
                    line([P(z,3),P(z+4,11),P(z+7,4),P(z,7)],L,.85)
            if flow:
                for i in range(29):dot(P(U(4,99),U(1,17)),U(.25,1.3),L)
            if br:
                if key in ('thach','loi','bang','cu_the','cat_khong_gian','trong_luc','fenrir','hat_nhan'):bolt(P(1,65),P(75,1))
                else:filament(U(83,219),U(54,128),L,1.23)
        layer=layer.resize((W,H),Image.Resampling.LANCZOS)
        halo=layer.filter(ImageFilter.GaussianBlur(1.7))
        halo.putalpha(halo.getchannel('A').point(lambda i:i*.53))
        im=Image.alpha_composite(halo,layer)
        if base:
            vals=np.array(Image.alpha_composite(bg,im))
            f=(1-smooth(np.minimum(x,y)/.009))[:,:,None]
            vals[:,:,:3]=np.array(D)*f+vals[:,:,:3]*(1-f)
            im=Image.fromarray(vals)
        im.putalpha(Image.fromarray(np.uint8(np.asarray(im.getchannel('A'))*mask)))
        save(im,stage)
for i,key in enumerate(schools):build(key,i)


