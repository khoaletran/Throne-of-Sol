"""Procedural ribbon textures and positional mono cues for SOL."""
from pathlib import Path
import subprocess, json
import numpy as np
import imageio_ffmpeg
from PIL import Image

assets=Path(__file__).resolve().parents[1]/'resources/assets/solrpg'
for name in ['water_wave_ribbon','fire_flame_ribbon','gravity_ring_purple','shockwave_ring']:
    ring='ring' in name
    y,x=np.mgrid[-1:1:complex(256 if ring else 64),-1:1:256j]
    r=np.hypot(x,y)
    theta=np.arctan2(y,x)
    if ring:
        purple=name.startswith('gravity')
        a=np.exp(-((r-.92)/.014)**2)+.4*np.exp(-((r-.88)/.06)**2)
        if purple:
            a+=np.exp(-((r-.72)/.012)**2)+((r>.77)&(r<.86)&(np.cos(theta*48)>.81))
        lo,hi=((138,63,252),(226,196,255)) if purple else ((245,190,123),(255,255,249))
    else:
        fire=name.startswith('fire')
        w=y+.14*np.sin(12*x)+.09*np.sin(25*x)
        a=np.cos(x*1.57)**.55*(np.exp(-w*w*8)+.5*np.exp(-((w-.38*np.sin(9*x))/.09)**2))
        lo,hi=((224,32,4),(255,255,178)) if fire else ((9,65,174),(198,255,255))
    a=np.clip(a,0,1)
    rgba=np.dstack([np.array(lo)+a[:,:,None]**1.5*np.subtract(hi,lo),255*a])
    Image.fromarray(rgba.astype('uint8')).save(assets/'textures/solmagic/ribbons'/f'{name}.png')

path=assets/'sounds.json'
events=json.loads(path.read_text('utf8'))
rng=np.random.default_rng(814)
for name,seconds,hz,end,noise in [
    ('crater_blast',1.2,116,28,.65),('crater_restore',.54,175,76,.35),
    ('gravity_hum_fujitora',1.6,60,76,.08),('meteor_whistle',2.1,1650,120,.52),
    ('giant_sword_plunge',2,247,61,.32),('tsunami_roar',2.4,82,51,1.8),
    ('thunder_barrage',2,86,32,.88),('ice_shatter_domain',1.6,810,1680,.44),
    ('silence_drop',.2,248,44,.09)]:
    t=np.arange(round(24000*seconds))/24000
    u=t/seconds
    phase=2*np.pi*t*(hz+(end-hz)*u/2)
    hiss=np.convolve(rng.normal(size=len(t)),np.ones(9)/3,'same')
    y=np.sin(phase)+.36*np.sin(phase*1.51)+noise*hiss
    env=np.exp(-5*u)
    if name.startswith(('meteor','gravity','tsunami')):env=np.sin(np.pi*u)**.75
    if name.startswith('thunder'):env=sum(np.where(u>i,np.exp(-14*(u-i)),0) for i in [0,.21,.54,.71])
    y*=env
    if name.startswith(('giant','ice')):
        for f in [983,1464,2230,3106]:
            y+=.27*np.sin(2*np.pi*f*t)*np.exp(-3*u)
    y*=np.minimum(1,t*180)*np.minimum(1,(seconds-t)*18)
    out=assets/'sounds/magic'/f'{name}.ogg'
    subprocess.run([imageio_ffmpeg.get_ffmpeg_exe(),'-loglevel','error','-y','-f','f32le','-ar','24000','-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(out)],input=(y*.84/max(abs(y))).astype('<f4').tobytes(),check=True)
    events['magic.'+name]={'sounds':['solrpg:magic/'+name]}
path.write_text(json.dumps(events,indent=2)+'\n','utf8')
