"""Rebuild active SOL skill sounds with Python, numpy and imageio-ffmpeg.
Run from the workspace root. Each token is a gesture, root Hz and length in ms.
Only cast timbres live here. Damage confirmation remains an independent event.
"""
from pathlib import Path
import json, subprocess, wave, csv
import numpy as np
import imageio_ffmpeg
from concurrent.futures import ThreadPoolExecutor

root=Path(__file__).resolve().parents[1]/'resources'
assets=root/'assets/solrpg'
out=assets/'sounds/magic'
preview=Path('SOL-107')
preview.mkdir(exist_ok=True)
R=48000
tau=2*np.pi
# Registry order per school, checked against explicit skill slugs below.
scores="""
hoa_dan jet340/245 hoa_quyen slam134/380 hoa_bo dash241/355 hoa_cau lob204/490 nhat_viem nova83/1100
dien_cham zap980/170 loi_giang bolt175/510 thiem_bo dash670/230 lien_loi chain540/490 thien_loi storm102/1190
roi_trieu whip398/310 hoi_luu pull221/610 mang_nuoc veil373/720 trieu_dao lift194/660 song_rut tide104/1380
muc_dem lob156/320 bong_moi pull102/580 lan_bong fade177/450 doat_anh sink88/520 nhat_thuc veil69/1270
tia_som ray910/210 tach_quang fan632/360 xuyen_quang jet456/460 man_quang rain814/740 hoi_tu lift322/860
manh_suong fan847/285 han_phong tide524/610 truot_bang dash705/410 bang_toai lock363/430 dem_trang storm273/1350
luoi_gio cut513/315 doi_luong fan276/425 phong_bo lift361/480 mat_xoay pull167/755 bao_cheo storm114/1360
hat_gai fan423/285 re_neo lock184/450 vo_go veil168/550 ghep_canh whip231/515 rung_thuc rain348/1320
thach_quyen slam113/330 tru_bazan lift127/490 bam_dat lock92/410 doi_chan triple87/740 dia_thanh rise71/1120
vet_rach cut618/225 phan_tuyen cross425/345 khe_gay rip248/585 luoi_ran rain479/715 doan_gioi storm112/1060
ap_trong sink106/375 keo_tam pull78/530 buoc_nhe lift162/505 dao_trong flip94/730 thien_thach_giang lob83/1090
dau_gio tick877/295 tre_nhip ray616/450 quay_ve flip542/560 khoanh_ngung lock472/430 nhip_kep triple306/1190
nhay_buoc blink402/195 dau_neo tick691/465 dot_kich_khe cross338/395 anh_tra flip226/535 tam_diem_lien_tram rain512/840
du_than blast108/540 song_kich puff272/350 gia_the blink213/280 tam_anh triple243/540 bach_anh rise84/1060
xa_to fan923/232 keo_chi whip667/426 luoi_to jet813/147 dan_cheo rip366/568 thien_la veil254/1040
goi_linh rise443/680 giu_chot dash302/103 che_chu tick586/442 hoan_linh cut312/516 hop_linh lock219/1030
truy_dau tick397/352 vo_suon dash185/381 xe_moi cross149/306 lang_hoa howl126/1020
vuot_nang cut165/384 uy_gam howl103/821 ap_dao slam83/624 su_hoa rise91/1170
mat_san fan772/303 don_gio lift364/523 bo_xuong sink259/580 ung_hoa howl426/980
cu_hoa rise86/811 chup_troi lock121/394 luan_thanh dash105/546 phong_dai_binh_khi tide98/855 dai_hinh triple69/1340
dan_hach ray861/315 vo_kim veil267/773 thoat_ap fan165/466 quang_xa cross182/690 tam_bao blast61/1780
khai_kiem tick792/480 phi_kiem triple610/568 buoc_theo_luoi dash505/305 kiem_do cut358/467 kiem_tran sink184/984
"""
tokens=scores.split()
score={k:v for k,v in zip(tokens[::2],tokens[1::2])}
# noise center, bandwidth, overtone ratio, tonal share
voices=dict(
 hoa=(1200,.92,1.43,.24),loi=(3650,.62,4.13,.46),thuy=(830,.72,1.51,.37),
 bong_toi=(315,.84,1.053,.52),anh_sang=(3100,.56,1.5,.78),bang=(4400,.58,2.77,.59),
 gio=(645,.73,1.52,.22),moc=(1160,.56,1.87,.39),thach=(425,.82,2.39,.32),
 cat_khong_gian=(2850,.72,2.118,.46),trong_luc=(218,.69,1.498,.68),khe_gio=(2390,.48,2.72,.72),
 dich_chuyen=(1380,.65,1.98,.55),phan_than=(790,.96,1.35,.21),to_tuyen=(3540,.46,3.03,.69),
 ho_linh=(1270,.66,1.501,.58),fenrir=(680,.76,1.09,.43),nemea=(453,.84,1.97,.46),
 roc=(1720,.75,2.06,.36),cu_the=(358,.87,1.27,.34),hat_nhan=(927,.93,3.017,.48),kiem_linh=(3260,.58,2.714,.64))
gestures=dict(jet=(1.85,.52),slam=(2.85,.54),dash=(1.86,.36),lob=(.64,1.63),nova=(1.24,.53),
 zap=(2.21,.34),bolt=(3.3,.48),chain=(1.72,.85),storm=(1.41,.55),whip=(.48,2.9),pull=(2.2,.66),
 veil=(.93,1.04),lift=(.48,2.32),tide=(.81,1.34),fade=(1.35,.48),sink=(2.67,.44),ray=(1.08,.85),
 fan=(1.32,.72),rain=(1.56,.83),lock=(1.14,.95),cut=(2.06,.41),triple=(1.46,.71),rise=(.57,1.62),
 cross=(2.37,.51),rip=(1.5,.34),flip=(1.65,.66),tick=(1.04,1),blink=(.64,2.25),blast=(3.35,.68),
 puff=(1.87,.72),howl=(.73,1.4))
def synth(school,code,seed):
    rng=np.random.default_rng(seed)
    style=code.split('/')[0].rstrip('0123456789')
    hz=int(code.split('/')[0][len(style):])
    duration=int(code.split('/')[1])/1000
    t=np.arange(round(R*duration))/R
    u=t/duration
    center,width,ratio,tone=voices[school]
    def noise(f,w):
        k=np.fft.rfftfreq(len(t),1/R)
        spec=np.fft.rfft(rng.normal(size=len(t)))*np.exp(-.5*(np.log((k+.001)/f)/w)**2)
        y=np.fft.irfft(spec,n=len(t))
        return y/y.std()
    air=noise(center,width)
    body=noise(max(125,hz*.84),.42)
    grit=noise(min(7600,center*2.1),.37)
    start,end=gestures[style]
    rhythm=dict(triple=[0,.275,.55],cross=[0,.17],fan=[0,.056,.108],chain=[0,.21,.38,.56],
        rain=[0,.087,.185,.303,.44,.52,.69],storm=[0,.15,.34,.42,.63],blink=[0,.48],
        flip=[0,.46],lock=[0,.125],tide=[0,.39],rip=[0,.08,.215,.29,.4])
    beats=rhythm.get(style,[0])
    x=np.zeros_like(t)
    for j,beat in enumerate(beats):
        d=duration*(.96 if len(beats)==1 else min(.62,1.65/len(beats)))
        v=np.clip((t-duration*beat)/d,0,1)
        slow=style in ('veil','howl','rise','tide','lift','pull','sink','nova','lob','fade')
        hard=style in ('slam','blast','bolt','lock','tick','zap','puff')
        envelope=(1-np.exp(-v*(14 if slow else 380 if hard else 38)))*(1-v)**(1.28 if slow else 3)
        if style in ('dash','whip','cut','cross','fan','flip','blink'):
            envelope*=.28+1.58*np.exp(-((v-.24)/.18)**2)
        a,b=(end,start) if style=='flip' and j else (start,end)
        pitch=hz*([1,1.25,1.5,2][j%4] if style=='chain' else 1+(.065 if j%2 else -.04)*j)
        freq=pitch*(b+(a-b)*np.exp(-v*(26 if hard else 3.3)))
        if style=='howl' or school in ('fenrir','nemea'):freq*=1+.052*np.sin(37*t)+.12*np.sin(139*t)
        phase=tau*np.cumsum(freq)/R
        wave1=np.sin(phase)+.47*np.sin(phase*ratio)+.16*np.sin(phase*(ratio+1))
        breath=air*(.33+.68*v)+body*(.74-.47*v)+grit*.23*np.exp(-v*13)
        x+=envelope*(tone*wave1+(1.16-tone)*breath)*(.84**j)
    # Material detail follows the cast, never a simulated target hit.
    def env(at,decay):
        a=np.maximum(t-at,0)
        return -np.expm1(-a/.00065)*np.exp(-a/decay)
    if school in ('thuy','hoa','loi','moc','bang','thach','hat_nhan','cu_the','roc','khe_gio'):
        for i in range(3+int(duration*13)):
            at=rng.uniform(.001,duration*.76)
            q=rng.uniform(410,1940)*(1.9 if school in ('bang','loi','khe_gio') else .71)
            y=t-at
            particle=np.sin(tau*q*y*(1+15*y)) if school=='thuy' else grit if school in ('hoa','loi','hat_nhan','roc') else np.sin(tau*q*y)+body*.45
            x+=env(at,rng.uniform(.003,.018))*.24*particle*(1-at/duration)
    if school in ('kiem_linh','anh_sang','ho_linh','khe_gio','bang','to_tuyen','dich_chuyen'):
        for r in [1,1.502,2.74]:
            x+=.13*env(.006,duration*.29/r)*np.sin(tau*(hz+310)*r*t)
    if style in ('slam','bolt','blast','nova','rise','storm') or school in ('trong_luc','cu_the','nemea'):
        x+=env(.003,.23*duration)*(.74*np.sin(tau*(65*t+2.1*(1-np.exp(-t/.018))))+.44*noise(103,.52))
    if style=='blast':
        x+=1.3*noise(367,.95)*env(.008,.24)+.43*noise(183,.68)*env(.146,.45)
    if school=='loi':x*=.69+.31*np.sign(np.sin(tau*(47*t+94*t*t)))
    for delay,level in [(.023,.11),(.043,.067)]:
        k=int(R*delay)
        x[k:]+=level*x[:-k]
    x=np.tanh(x*1.38)*np.minimum(1,(duration-t)/.024)*np.minimum(1,t/.001)
    return x*min(.56/max(abs(x)),.105/np.std(x))

def save(path,x):
    with wave.open(str(path),'wb') as w:
        w.setparams((1,3,R,0,'NONE','none'))
        w.writeframes((x*8388607).round().astype('<i4').view('u1').reshape(-1,4)[:,:3].tobytes())
def encode(name,x):
    subprocess.run([imageio_ffmpeg.get_ffmpeg_exe(),'-loglevel','error','-y','-f','f32le','-ar',str(R),'-ac','1','-i','pipe:0','-c:a','libvorbis','-q:a','7',str(out/(name+'.ogg'))],input=x.astype('<f4').tobytes(),check=True)
def main():
    powers=[p for p in json.loads((root/'data/solrpg/solmagic/registry.json').read_text('utf8'))['powers'] if p['awakeningPool']]
    events=json.loads((assets/'sounds.json').read_text('utf8'))
    assert set(score)=={s['slug'] for p in powers for s in p['skills']} and len(score)==107
    samples={}
    track=[]
    reel=[]
    offset=0
    for p in powers:
        for s in p['skills']:
            name=s['id']
            assert 'magic.'+name in events
            x=synth(p['slug'],score[s['slug']],sum((i+1)*ord(c) for i,c in enumerate(name)))
            samples[name]=x
            track.append([round(offset/R,3),p['name'],s['slot']+1,s['name'],name,score[s['slug']]])
            reel.extend([x,np.zeros(16800 if s['slot']+1<len(p['skills']) else 36000)])
            offset+=len(x)+len(reel[-1])
    with ThreadPoolExecutor(4) as pool:list(pool.map(encode,samples,samples.values()))
    with (preview/'index.csv').open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.writer(f);w.writerow(['Giây','Bộ','Ô','Chiêu','ID','Âm']);w.writerows(track)
    save(preview/'107.wav',np.concatenate(reel))
    subprocess.run([imageio_ffmpeg.get_ffmpeg_exe(),'-loglevel','error','-y','-i',str(preview/'107.wav'),'-b:a','192k',str(preview/'107.mp3')],check=True)
    print(len(samples),offset/R)
if __name__=='__main__':main()
