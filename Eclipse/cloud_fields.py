"""Generate seamless sky opacity and shading fields. No runtime noise evaluation."""
from pathlib import Path
import numpy as np
from PIL import Image

N=768
H=192
target=Path(__file__).parent/'resources/sol/sky'
target.mkdir(parents=True,exist_ok=True)
y,x=np.indices((H,N),dtype=np.float32)
u=x/N
v=y/H
rng=np.random.default_rng(50231)
def noise(freq,scale):
    cols,rows=freq,scale
    grid=rng.normal(size=(rows+1,cols)).astype(np.float32)
    X=u*cols;Y=v*rows
    ix=X.astype(int);iy=Y.astype(int)
    dx=X-ix;dy=Y-iy
    dx=dx*dx*(3-2*dx);dy=dy*dy*(3-2*dy)
    def line(j):return grid[j,ix]*(1-dx)+grid[j,(ix+1)%cols]*dx
    return line(iy)*(1-dy)+line(iy+1)*dy

for i,cover,shadow,light in [
    (1,.96,0x995431,0xffedb7),(2,.10,0xbb7259,0xffd5ba),
    (3,.80,0x54384f,0xffe3bc),(4,.17,0xe59564,0xffebd4),
    (5,.23,0x4ea6c3,0xe7ffff),(6,.87,0x0d162c,0x96b9d6),
    (7,.42,0xb9c6dc,0xffffff),(8,.16,0x661327,0xffb839)]:
    field=sum(noise(10*2**j,(6 if i in (2,3,6,8) else 3)*2**j)*.55**j for j in range(6))
    if i==3:field+=1.15*np.cos(4*np.pi*(v-.13)+.23*np.sin(u*12*np.pi))
    if i==6:field+=.46*np.cos(9*np.pi*v+field*.38)
    if i==8:field+=np.cos(10*np.pi*v+field*.84)
    limit=np.quantile(field,1-cover)
    opacity=np.clip((field-limit)*2+.5,0,1)
    if i in (2,4,5,7):opacity*=.62
    if i==8:opacity*=.52*np.clip(1-1.5*v,0,1)
    opacity*=np.clip(v*9,0,1)*np.clip((1-v)*7,0,1)
    shade=np.clip(.51+field*.155+.34*(field-np.roll(field,3,axis=0)),0,1)
    if i==3:shade=np.clip(shade+.24*np.sin(4*np.pi*v),0,1)
    if i==6:shade=shade**2
    def rgb(n):return np.array([(n>>16)&255,(n>>8)&255,n&255])
    color=rgb(shadow)+(rgb(light)-rgb(shadow))*shade[:,:,None]
    pixels=np.dstack((color,opacity*248)).astype(np.uint8)
    Image.fromarray(pixels).save(target/f'cloud{i}.png')
