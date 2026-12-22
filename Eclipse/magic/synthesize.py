"""Build original mono spell accents. Requires numpy and imageio-ffmpeg."""
from pathlib import Path
import json, subprocess, numpy as np, imageio_ffmpeg
root=Path(__file__).resolve().parents[1]/'resources'
assets=root/'assets/solrpg'
out=assets/'sounds/magic'
out.mkdir(parents=True,exist_ok=True)
import sys
incremental='--v3' in sys.argv
events=json.loads((assets/'sounds.json').read_text()) if (assets/'sounds.json').exists() else {}
# base Hz, noise mix, harmonic ratio, decay
voices=[
 (112,.72,2,6),(388,.64,3.7,10),(312,.22,1.5,5),(76,.32,1.03,4),(690,.04,2,3),
 (820,.09,2.73,5),(198,.83,1.5,5),(165,.43,3,8),(71,.53,1.41,9),
 (530,.46,4.1,8),(56,.17,1.51,3),(712,.03,1.33,4),(373,.22,2.01,6),
 (241,.32,1.1,7),(888,.12,1.49,8),(440,.04,1.5,3),(138,.45,1.1,5),
 (82,.48,1.06,4),(554,.38,2,6),
 (64,.64,1.62,7),(103,.43,2.52,4),(966,.13,3.02,5),(478,.24,1.98,8),
 (258,.47,2.7,6),(592,.12,1.27,4),(186,.25,1.04,5)]
powers=json.loads((root/'data/solrpg/solmagic/registry.json').read_text(encoding='utf8'))['powers']
for i,p in enumerate(powers):
    if incremental and i<19:continue
    freq,air,ratio,decay=voices[i]
    rng=np.random.default_rng(i*10+len(p['skills'])-1)
    for j,s in enumerate(p['skills']):
        if p['awakeningPool']:
            # Active casts use score107.py. Keep the event when rebuilding layers.
            events['magic.'+s['id']]={'sounds':['solrpg:magic/'+s['id']]}
            continue
        rng=np.random.default_rng(i*10+j)
        dur=[.48,.72,.63,1.08,1.64][j]
        t=np.arange(int(24000*dur))/24000
        noise=rng.standard_normal(len(t))
        noise=np.convolve(noise,np.ones(1+int(870/freq)),'same')
        noise/=noise.std()
        y=np.zeros_like(t)
        for k,start in enumerate([[0,.07],[0,.15,.23],[0,.09],[0,.22,.39],[0,.16,.31,.53]][j]):
            x=np.maximum(0,t-start)
            hz=freq*[1.25,1,1.45,.9,.72][j]*[1,.67,1.5,.5][k]
            phase=2*np.pi*hz*(x+(.048 if j!=2 else -.033)*(1-np.exp(-17*x)))
            env=(1-np.exp(-210*x))*np.exp(-decay*x/dur)
            y+=env*((1-air)*(np.sin(phase)+.45*np.sin(phase*ratio))+air*noise*.53)
        y+=.32*np.sin(2*np.pi*(74*t+4*(1-np.exp(-24*t))))*np.exp(-10*t)*(1-np.exp(-120*t))
        y*=np.minimum(1,(dur-t)*15)
        name='magic/'+s['id']
        subprocess.run([imageio_ffmpeg.get_ffmpeg_exe(),'-loglevel','error','-y','-f','f32le','-ar','24000','-ac','1','-i','-','-c:a','libvorbis','-q:a','4',str(assets/'sounds'/(name+'.ogg'))],input=(y*.84/max(abs(y))).astype('<f4').tobytes(),check=True)
        events['magic.'+s['id']]={'sounds':['solrpg:'+name]}
    for layer,seconds in [('rise',.78),('release',.38),('impact',.31),('tail',1.86)]:
        t=np.arange(int(seconds*24000))/24000
        u=t/seconds
        noise=np.convolve(rng.normal(size=len(u)),np.ones(1+int(760/freq)),'same')
        noise/=noise.std()
        bend={'rise':.43,'release':-.33,'impact':-.42,'tail':-.03}[layer]
        phase=2*np.pi*freq*t*(1+bend*u)
        harmonic=np.sin(phase)+.53*np.sin(phase*ratio)+.18*np.sin(phase*2.04)
        if layer=='rise':
            y=(.46*harmonic+noise*(.21+air*.33))*u**1.6*(.74+.26*np.sin(29*u))
        elif layer=='release':
            y=(noise*.52+harmonic*.33+np.sin(2*np.pi*110*t*(1-.42*u))*.68)*np.exp(-5*u)
        elif layer=='impact':
            y=(harmonic*.54+noise*(.48+air*.28)+.93*np.sin(phase*.38))*np.exp(-8*u)
        else:
            y=(harmonic*.6+np.sin(phase*1.005)*.45+air*.22*noise)*np.exp(-4*u)
            for delay in [3020,5430,7721]:y[delay:]+=.24*y[:-delay]
        y*=np.minimum(1,t*260)*np.minimum(1,(seconds-t)*25)
        name=layer+'_'+p['slug']
        subprocess.run([imageio_ffmpeg.get_ffmpeg_exe(),'-loglevel','error','-y','-f','f32le','-ar','24000','-ac','1','-i','-','-c:a','libvorbis','-q:a','4',str(out/(name+'.ogg'))],input=(y*.78/max(abs(y))).astype('<f4').tobytes(),check=True)
        events['magic.'+name]={'sounds':['solrpg:magic/'+name]}
(assets/'sounds.json').write_text(json.dumps(events,indent=2)+chr(10))
