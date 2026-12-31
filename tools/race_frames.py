"""Bake 18 lineage films. No runtime dependency on Pillow or numpy."""
from pathlib import Path
from math import sin,cos,pi
from random import Random
import numpy as np
from PIL import Image,ImageDraw,ImageFilter

root=Path(__file__).resolve().parents[1]/'Eclipse/resources/assets/solrpg/textures/cine40'
colors="""6B4A08 F2C14E FFF7D6
7A3D06 FFD166 FFFFFF
0F3D56 4FC3F7 E1F5FE
13224A 38BDF8 FDE047
2A0C06 E85D04 FFBA08
3D1E0A D97706 FEF08A
1A4B7C 6FD3FF E8FBFF
1B1F5C 56FFD2 F0FFFF B57BFF
292524 78716C D6B46C
1C1917 92400E FCD34D
0C3B5E 0EA5E9 E0F2FE
051937 00C9A7 CFFAFE
143D1F 4ADE80 ECFCCB
0D2818 22C55E FDE68A
12051C 7F1D1D EF4444
09020F 991B1B FCA5A5 7E22CE
450A0A F97316 FEF08A
2D0606 DC2626 FFFBEB F59E0B""".splitlines()
W,H,S=512,288,4
def smooth(t):
    t=np.clip(t,0,1)
    return t*t*(3-2*t)
def mix(a,b,t):return tuple(round(i+(j-i)*t) for i,j in zip(a,b))
def draw(code,palette):
    r=Random(31007+code); U=r.uniform
    d,m,h,*other=[tuple(bytes.fromhex(v)) for v in palette.split()]
    a=other[0] if other else mix(m,h,.46)
    dest=root/f'race_{code//10}/c{code%10}'
    dest.mkdir(exist_ok=True,parents=True)
    def save(img,key):
        data=np.array(img);data[data[:,:,3]==0]=0
        Image.fromarray(data).save(dest/(key+'.png'))
        (dest/(key+'.png.mcmeta')).write_text('{"texture":{"blur":true,"clamp":true}}\n')
    def canvas():
        im=Image.new('RGBA',(W*S,H*S))
        return im,ImageDraw.Draw(im)
    def pts(ps):return [(round(x*S),round(y*S)) for x,y in ps]
    def line(ps,c,w=1,o=215):pen.line(pts(ps),(*c,o),width=max(1,round(w*S)),joint='curve')
    def poly(ps,c,o=175):pen.polygon(pts(ps),(*c,o))
    def dot(p,v,c,o=195):
        x,y=p;pen.ellipse(((x-v)*S,(y-v)*S,(x+v)*S,(y+v)*S),(*c,o))
    def arc(p,r,c,w=1,start=0,end=2*pi,o=214):
        line([(p[0]+r*cos(t),p[1]+r*sin(t)) for t in np.linspace(start,end,54)],c,w,o)
    def bend(p,q,z,n=26):
        return [tuple((1-t)**2*i+2*t*(1-t)*j+t*t*k for i,j,k in zip(p,q,z)) for t in np.linspace(0,1,n)]
    def icon(p,ang,L,b,style):
        def P(x,y):return p[0]+x*b*cos(ang)-y*L*sin(ang),p[1]+x*b*sin(ang)+y*L*cos(ang)
        k=U(-.4,.4);top=P(k,1)
        if style in ['ice','gem','glass','basalt','ore','coal','slag','thorn']:
            if style=='ice':v=[(-.48,0),(-.27,.39),(k,1),(.41,U(.3,.64)),(.39,0)]
            elif style=='gem':v=[(-.41,.08),(-.58,.58),(k,1),(.44,.73),(.56,.25),(.15,0)]
            elif style=='glass':v=[(-.5,0),(-.35,.65),(k,1),(.56,.19)]
            elif style=='thorn':v=[(-.5,.02),(-.33,.63),(.58+k,1),(.21,.47),(.39,0)]
            else:
                n={'basalt':8,'ore':6,'coal':10,'slag':5}[style]
                v=[(cos(i*2*pi/n)*U(.3,.59),.49+sin(i*2*pi/n)*U(.33,.54)) for i in range(n)]
            hull=[P(*xy) for xy in v];center=P(k*.4,U(.33,.55))
            for j,pt in enumerate(hull):
                tone=U(.23,.96)
                c=mix(d,m,tone)
                if style in ['thorn','coal']:c=mix(d,m,.17*tone)
                if style in ['gem','ice','glass']:c=mix(a if j%2 else d,m,tone) if j%3 else mix(m,h,tone)
                poly([pt,hull[j-1],center],c,r.randint(141,178) if style in ['ice','gem','glass'] else 222)
            line(hull[1:4],a if style in ['thorn','ore'] else h,max(.48,L*.017))
            line([center,hull[2]],h,.65,166)
            if style in ['ore','slag','basalt','coal']:
                line([hull[1],P(.14,.61),P(-.11,.4),hull[-1]],h,L*.025,209)
                for _ in range(8):dot(P(U(-.23,.2),U(.27,.64)),b*.023,d,177)
            if style=='gem':
                line([hull[0],center,hull[3]],h,L*.018,225)
                poly([P(-.29,.54),top,P(-.11,.48)],h,124)
            if style=='ore':line([P(-.18,.33),P(.03,.68),P(.22,.39),P(-.1,.51)],h,L*.051)
            return
        if style in ['dust','star','bolt','ray','spark']:
            if style=='bolt':poly([P(-.1,0),P(-.45,.53),P(0,.53),P(k,1),P(.46,.36),P(.07,.36)],h,240)
            else:
                v=.42 if style=='star' else .17
                poly([P(0,0),P(-v,.36),top,P(v,.4)],m,210)
                line([P(0,.15),P(k,.94)],h,L*.022)
                if style in ['dust','star']:line([P(-.5,.38),P(.5,.38)],h,L*.015)
                dot(P(0,.38),min(b,L)*.11,h,244)
            return
        if style in ['ember','flare','smoke','horn','fire','ash']:
            shift=U(-.5,.5)
            left=bend(P(-.41,0),P(shift-.32,.69),top)
            right=bend(top,P(shift+.56,.42),P(.36,0))
            poly(left+right,d if style in ['horn','ash','smoke'] else m,179)
            inner=bend(P(-.19,0),P(shift*.94,.36),P(k*.7,.72))
            poly(inner+[P(.23,0)],a if style in ['fire','horn'] else h,194 if style!='smoke' else 54)
            line(left[6:],h,L*.022,215)
            if style=='flare':line(right,m,L*.052)
            if style=='horn':line([P(-.3,.13),P(.13,.4),P(-.19,.49),top],a,L*.05)
            return
        if style=='bubble':
            arc(P(0,.5),b*.39,m,L*.055);arc(P(0,.5),b*.39,h,L*.05,3.1,4.5)
            dot(P(-.12,.34),b*.054,h)
            return
        size={'plume':.35,'wing':.45,'scale':.7,'leaf':.6,'petal':.82,'drop':.79,'coral':.39,'ribbon':.27}[style]
        level={'drop':.03,'petal':.96,'scale':.23,'plume':.47,'wing':.21}.get(style,.58)
        side=bend(P(0,0),P(-size,level),top)
        far=bend(top,P(size,level),P(0,0))
        if style=='scale':side=[P(-.47,0),P(-.41,.57),top];far=[top,P(.5,.54),P(.45,0)]
        poly(side+far,m if style!='scale' else d,172 if style!='scale' else 231)
        line(side,h if style!='scale' else a,max(.58,L*.035))
        if style in ['drop','petal','ribbon']:
            line(far[4:20],a,L*.05)
            dot(P(-.07,.39),b*.07,h)
        else:
            line([P(0,0),top],h,L*.023,198)
            if style=='scale':line(far,a,L*.045);poly([P(-.21,.23),P(.3,.1),top],m,149)
            else:
                for i in range(4,21,2 if style in ['plume','wing'] else 5):
                    line([P(k*i/26,i/26-.08),side[i]],h if i%4 else d,L*.016,178)
                    line([P(k*i/26,i/26-.08),far[25-i]],a,L*.019)
    Y,X=np.mgrid[:H,:W]
    x=np.minimum(X+.5,W-X-.5)/W;y=np.minimum(Y+.5,H-Y-.5)/H
    mask=1-smooth((np.minimum(x,y)-.063)/.0268)
    def noise(n):
        return np.array(Image.fromarray(np.random.default_rng(code*577+n).random((n,n*2)).astype('f')).resize((W,H),Image.Resampling.BICUBIC))
    fog=.49*noise(6)+.34*noise(23)+.17*noise(93)
    width={12:.024,13:.013,22:.019,23:.017,32:.016,33:.021,42:.018,43:.017,52:.014,53:.009,62:.024,63:.022,72:.009,73:.015,82:.032,83:.017,92:.017,93:.014}[code]
    reach=width+.069*np.exp(-np.maximum(x,y)*8)
    if code==62:reach=reach*(1+Y/H*.47)
    if code==92:reach=reach*(.61+Y/H*.8)
    v=np.minimum(x,y)/(reach*(.45+fog))
    if code in [82,92,62,63,22]:v+=.16*np.sin(21*fog+X*.03+v*3)
    w=smooth(v/.54)
    tint=np.array(d)+(np.array(m)-d)*w[:,:,None]
    if code==82:tint=tint*(.42+fog[:,:,None]*.5)
    opacity=(.62+.32*(1-w))*(1-smooth((v-.53)/.68))
    bg=Image.fromarray(np.uint8(np.clip(np.dstack([tint,opacity*255]),0,255)))
    def export(layer,stem):
        layer=layer.resize((W,H),Image.Resampling.LANCZOS)
        glow=layer.filter(ImageFilter.GaussianBlur(1.7))
        glow.putalpha(glow.getchannel('A').point(lambda i:i*.49))
        im=Image.alpha_composite(glow,layer)
        if stem=='base':
            im=Image.alpha_composite(bg,im)
            px=np.array(im)
            f=(1-smooth(np.minimum(x,y)/.009))[:,:,None]
            px[:,:,:3]=px[:,:,:3]*(1-f)+np.array(d)*f
            im=Image.fromarray(px)
        im.putalpha(Image.fromarray(np.uint8(np.asarray(im.getchannel('A'))*mask)))
        save(im,stem)
    def lightning(p,angle,length,generation=2):
        x0,y0=p;path=[p]
        for j in range(9):
            ang=angle+U(-.84,.84)
            x0+=length*cos(ang)/9;y0+=length*sin(ang)/9
            path.append((x0,y0))
            if generation and r.random()<.21:lightning(path[-1],ang+r.choice([-1,1])*U(.5,1.3),length*.39,generation-1)
        line(path,m,1.8 if generation==2 else .99,196)
        line(path,h,.47+.25*generation,241)
    for stage in ['base','break']:
        layer,pen=canvas();burst=stage=='break'
        for j in range(4):
            sx=1 if j%2==0 else -1;sy=1 if j<2 else -1
            def P(u,v):return (u if sx>0 else W-u,v if sy>0 else H-v)
            def mark(u,v,theta,l,b,kind):icon(P(u,v),(-theta*sx*sy+(pi if sy<0 else 0)),l,b,kind)
            if burst:
                if code in (13,12,63,62,22,72,73,92,93):
                    for i in range(4):
                        q=bend(P(0,U(14,110)),P(U(1,16),U(2,10)),P(U(43,191),U(1,13)))
                        line(q,a,1.3,155);line(q[5:19],h,.67,241)
                        for p in r.sample(q,5):dot(p,U(.35,1.47),h)
                else:
                    for _ in range(7):
                        lightning(P(U(1,23),U(1,11)),U(-.24,1.53)*(sx*sy)+(pi if sx<0 else 0),U(21,91))
                if code in [23,83,33,53]:lightning(P(4,119),-sy*1.48,U(75,114))
                if code==12:
                    for i in range(11):mark(3,4,U(.05,1.45),U(11,61),3,'ray')
                elif code==13:
                    for radius in (7,14,21):arc(P(15,11),radius,m,1.25)
                elif code==22:
                    for z in (20,41,79):line(bend(P(0,z),P(12,1),P(125,z*.12)),h,.9)
                elif code==23:
                    lightning(P(1,110),-sy*1.31,108)
                    for z in (25,59,80):mark(1,z,.57,34,16,'bolt')
                elif code==32:
                    for i in range(27):mark(U(2,112),U(1,10),U(-.9,.9),U(2,15),2,'spark')
                elif code==33:
                    line([P(6,109),P(9,48),P(23,15),P(50,13),P(68,5),P(163,2)],h,2.2,226)
                elif code==42:
                    for z in range(4,81,13):mark(z,1,U(-.4,.66),U(6,22),4,'ice')
                elif code==43:
                    for z in (7,24,42):mark(z,0,.42,19,14,'gem')
                elif code==52:
                    for i in range(14):dot(P(U(1,70),U(2,16)),U(.6,1.7),h)
                elif code==53:
                    for z in (12,43,74,108):line([P(6,z),P(17,z+6),P(11,z+13),P(6,z)],h,1.4)
                elif code==62:
                    for i in range(18):arc(P(U(0,92),U(1,15)),U(1,4),h,.75)
                elif code==63:
                    for z in (6,11,18):arc(P(23,9),z,h,.97,U(0,1),5.8)
                elif code==72:
                    for i in range(8):mark(U(0,90),5,U(.1,2.1),U(6,15),7,'leaf')
                elif code==73:
                    for z in (10,31,68):
                        for k in range(6):icon(P(z,11),k*1.047,8,7,'petal')
                elif code==82:
                    for i in range(7):line(bend(P(U(2,20),84),P(0,4),P(U(9,106),5)),m,U(1,3),102)
                elif code==83:
                    for z in (0,6,16):poly([P(z,102),P(z+8,27),P(z+119,0),P(z+14,33)],a,219)
                elif code==92:
                    for i in range(19):mark(U(0,72),1,U(-.35,.79),U(6,26),6,'flare')
                elif code==93:
                    for i in range(4):line([P(6+i+sin(t*.16+i)*5,144-t) for t in range(117)],h,1.16)
                if code in [12,13,43]:arc(P(15,11),U(7,12),h,1.25)
                continue
            if code==12:
                for i in range(23):
                    t=U(.04,1.54);L=U(14,102)
                    poly([P(0,0),P(6+L*cos(t),5+L*sin(t)),P(U(0,4),U(0,4))],m,r.randint(80,171))
                    line([P(6,5),P(6+cos(t)*L,5+sin(t)*L)],h,.53,157)
                dot(P(6,5),4,h)
            elif code==13:
                c=P(16,12)
                for t in [6,9,11]:arc(c,t,h if t==9 else m,.82)
                for i in range(16):
                    t=i*pi/8+U(-.034,.034);L=U(14,16) if i%2 else U(18,25)
                    line([P(16+cos(t)*11,12+sin(t)*11),P(16+cos(t)*L,12+sin(t)*L)],h,.8)
                for k in [0,3]:
                    line(bend(P(26,12+k),P(63,2+k),P(256,2+k)),m,.9)
                    line(bend(P(17+k,22),P(6+k,42),P(5+k,144)),h,.67)
                line([P(30,12),P(44,19),P(55,8),P(64,14),P(83,6)],h,1.32)
            elif code==22:
                for i in range(6):
                    q=bend(P(U(0,17),U(24,125)),P(U(-6,13),U(-3,9)),P(U(65,248),U(1,8)))
                    line(q,m,U(.9,2.8),131);line(q[4:21],h,.65)
                for i in range(5):mark(U(1,81),U(1,7),U(.61,1.54),U(12,34),U(7,13),'plume')
            elif code==23:
                for i in range(12):
                    mark(U(0,8),i*U(8,12),U(.23,.86),U(21,54)*(1-i*.047),U(11,23),'wing')
                lightning(P(4,6),.08 if sx>0 else pi-.08,155)
            elif code==32:
                for i in range(19):mark(U(0,65),U(-6,5),U(-.8,.8),U(9,21),U(9,21),'coal')
                for i in range(36):mark(U(1,165),U(0,12),U(-.67,1.2),U(1,8),U(.8,2),'spark')
            elif code==33:
                poly([P(0,0),P(175,0),P(87,10),P(62,10),P(47,19),P(26,17),P(12,81),P(0,102)],mix(d,m,.44),235)
                line([P(2,98),P(16,14),P(45,13),P(55,8),P(139,2)],h,1.33)
                line([P(9,68),P(16,39),P(14,25),P(27,8),P(55,4),P(69,7),P(95,1)],m,2.3)
                for z in (16,29,48,78):
                    line([P(z,3),P(z+U(2,6),10),P(z+8,U(3,7)),P(z+4,5)],h,.93)
                dot(P(12,12),4,d);arc(P(12,12),3,m,1.6)
            elif code==42:
                for i in range(38):
                    z=U(0,151);mark(z,-1,U(-.65,.98),U(7,27)*(1-z/221),U(2,9),'ice')
                    mark(0,z*.58,U(.61,1.93),U(7,34)*(1-z/215),U(2,8),'ice')
            elif code==43:
                for i in range(11):
                    mark(U(0,56),U(-12,3),U(-.3,1.1),U(17,35),U(11,24),'gem')
                    mark(U(-8,2),U(1,48),U(.72,1.71),U(16,44),U(11,24),'gem')
                if sy>0:
                    for u in np.linspace(0,1,46):
                        line([P(i,(13+5*sin(i*.05+j)+3*cos(i*.105))*(.52+u*.71)*(1-i/208)) for i in range(203)],mix(m,a,u),1.3,int(217*sin(pi*u)))
            elif code==52:
                for i in range(18):
                    mark(U(0,80),U(-7,3),U(-.4,.32),U(13,26),U(12,31),'basalt')
                    mark(-5,U(0,60),1.5,U(14,31),U(13,26),'basalt')
                lightning(P(2,3),.17 if sx>0 else pi-.17,68)
            elif code==53:
                for z in [4,34,65,108]:
                    mark(U(2,8),z,U(.15,1.1),U(18,34),U(12,24),'ore')
                for i in range(33):dot(P(U(1,126),U(2,17)),U(.26,1.25),a)
            elif code==62:
                for i in range(5):
                    q=[P(t,3+(9 if sy<0 else 4)+sin(t*.064+i)*3+cos(.092*t)*2) for t in range(257)]
                    poly([P(0,0)]+q+[P(256,0)],m,142)
                    line(q,h,.8,196)
                for i in range(28):
                    c=P(U(2,35),U(2,72)) if i%2 else P(U(4,171),U(4,20))
                    arc(c,U(.61,4.2),h,.69,o=183)
            elif code==63:
                for i in range(9):
                    line(bend(P(U(4,19),U(44,122)),P(-16,-7),P(U(90,227),U(0,9))),m,U(.45,2),145)
                for i in range(6):
                    x0=U(4,44);z=U(11,29) if sy<0 else U(5,15)
                    line([P(x0,0),P(x0+2,z*.65),P(x0-3,z)],d,3)
                    for t in range(3):
                        tip=P(x0+U(-8,8),U(z*.55,z))
                        line([P(x0,z*.38),tip],a,1.12);dot(tip,1.24,h)
            elif code==72:
                q=[P(i,6+sin(i*.089+j)*4+5*cos(i*.024)) for i in range(214)]
                line(q,m,1.35)
                for z in sorted(r.sample(range(4,180),13)):
                    mark(z,7+4*sin(z*.089+j),U(.27,2.47),U(8,21),U(6,13),'leaf')
                for z in r.sample(range(4,104),10):mark(U(3,12),z,U(.5,2.59),U(8,20),12,'leaf')
            elif code==73:
                for i in range(7):
                    q=bend(P(U(0,25),U(43,120)),P(U(0,21),U(-4,24)),P(U(87,232),U(-5,8)))
                    line(q,d,U(3,8),231);line(q,m,2.1);line(q[3:15],h,.73)
                for t in range(6):
                    p=P(U(7,65),U(5,16)) if t<3 else P(U(6,24),U(12,67))
                    for u in range(5):icon(p,u*1.257+t,U(5,10),8,'petal')
                    dot(p,2.1,h)
            elif code==82:
                for i in range(12):
                    q=bend(P(U(0,25),U(34,144)),P(U(-19,33),U(-8,17)),P(U(53,256),U(0,14)))
                    line(q,mix(d,(75,34,88),U(.1,.79)),U(2,10),118)
                for i in range(30):dot(P(U(0,145),U(0,18)),U(.32,1.3),h,189)
            elif code==83:
                for i in range(7):mark(U(0,51),U(-3,3),U(.3,1.65),U(16,35),U(8,22),'thorn')
                for z in [3,11,23]:
                    poly([P(z,99),P(z+6,33),P(z+60,1),P(z+12,33)],m,229)
                    line([P(z,99),P(z+8,33),P(z+60,1)],h,.68)
                arc(P(17,12),11,a,1.52,.46,4.95)
                lightning(P(2,5),.13 if sx>0 else pi-.13,99)
            elif code==92:
                for i in range(13):
                    z=U(2,80)
                    line(bend(P(0,z),P(30,z+20),P(1,z+73)),a,U(.58,1.6),90)
                for i in range(29):
                    z=U(0,157)
                    mark(z,0,U(-.6,.83),U(12,31)*(1-z/227),U(4,16),'flare')
                    if sy<0:mark(2,z*.68,U(-.41,.56),U(16,53),U(6,22),'fire')
            elif code==93:
                for i in range(24):mark(U(1,70),U(-8,6),U(-.32,1.68),U(11,27),U(9,21),'scale')
                for k in range(2):
                    q=[P(4+i*.38,144+sin(i*.14+pi*k)*10*(1-i/83)-i*.53) for i in range(83)]
                    line(q,m,5);line(q,a,2.7);line(q,h,.76)
            for i in range(35):dot(P(U(2,60),U(1,19)),U(.18,.83),h,r.randint(87,196))
        export(layer,stage)
    styles={12:'ray dust spark',13:'glass star',22:'plume ribbon',23:'wing bolt',32:'coal spark ember',33:'slag fire',42:'ice',43:'gem',52:'basalt',53:'ore dust',62:'drop bubble',63:'bubble ribbon coral',72:'leaf petal dust',73:'petal leaf star',82:'ash horn',83:'thorn bolt fire',92:'flare ember',93:'scale fire'}[code].split()
    layer,pen=canvas()
    for i in range(6):
        icon((86+170*(i%3),22+144*(i//3)),U(-.17,.17),U(81,105),U(46,89),styles[i%len(styles)])
    save(layer.resize((W,H),Image.Resampling.LANCZOS),'shards')
for i,row in enumerate(colors):draw((1+i//2)*10+2+i%2,row)

