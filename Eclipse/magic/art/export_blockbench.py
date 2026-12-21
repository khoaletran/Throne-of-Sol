from pathlib import Path
import json,base64,uuid,struct
root=Path(__file__).resolve().parents[2]/'resources'
textures=root/'assets/solrpg/textures/solmagic'
powers=json.loads((root/'data/solrpg/solmagic/registry.json').read_text(encoding='utf8'))['powers']
doc=dict(meta=dict(format_version="5.0",backup=False,model_format="free",box_uv=False),name="SOL 22",resolution=dict(width=256,height=256),elements=[],textures=[],outliner=[],groups=[])
def card(path,x,y,width,height,name):
    idx=len(doc['textures'])
    data=path.read_bytes()
    w,h=struct.unpack(">II",data[16:24])
    uid=str(uuid.uuid5(uuid.NAMESPACE_URL,'solrpg:card/'+path.name))
    doc['textures'].append(dict(name=path.name,namespace="solrpg",id=str(idx),width=w,height=h,uv_width=w,uv_height=h,render_mode="default",render_sides="double",visible=True,internal=True,saved=False,uuid=str(uuid.uuid5(uuid.NAMESPACE_URL,'solrpg:'+path.name)),source="data:image/png;base64,"+base64.b64encode(data).decode()))
    faces={side:dict(uv=[0,0,w,h],texture=idx if side in ['north','south'] else None) for side in ('north','south','east','west','up','down')}
    doc['elements'].append({'type':'cube','name':name,'from':[x,y,0],'to':[x+width,y+height,.008],'origin':[x+width/2,y+height/2,0],'box_uv':False,'faces':faces,'uuid':uid,'visibility':True,'export':True})
    doc['outliner'].append(uid)
for i,p in enumerate(q for q in powers if q['awakeningPool']):
    x,y=i%6*6-17,16-(i//6)*7
    for trail in (False,True):
        slug=p['slug']+('_trail' if trail else '')
        card(textures/'schools'/(slug+'.png'),x,y-1.35*trail,5,1.25 if trail else 5,p['name']+(' / Vệt' if trail else ' / Thức tỉnh'))
card(textures/'sol_layers.png',7,-6,11,5.5,"Ánh sáng, lõi và bọt")
assert len(doc['elements'])==45
Path(__file__).with_name("SOL-22.bbmodel").write_text(json.dumps(doc,ensure_ascii=False),encoding="utf8")