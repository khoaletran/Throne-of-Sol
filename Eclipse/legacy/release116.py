"""Build 1.1.6 against the last verified 1.1.5 Mob Skills distribution."""
from pathlib import Path
import json,hashlib,zipfile,re,subprocess,shutil,sys
e=Path('Eclipse')
w=e/'__pycache__/v116'
base=e/'Throne-Of-Sol-1.1.5-Mob-Skills'
release=e/'Throne-Of-Sol-1.1.6'
art=w/'solrpg.jar'
inputs={
 'dungeons_arise':(442508,7150870,'DungeonsArise-1.21.1-2.1.68-release.jar'),
 'nova_structures':(853794,5768823,'dungeons-and-taverns-v4.4.4 [NeoForge].jar'),
 'mss':(1040210,6079827,'mss-1.2.7-1.21.jar')}
def js(obj):return json.dumps(obj,ensure_ascii=False,indent=2).encode()
def write_archive(out,updates,original=None):
 with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
  if original:
   with zipfile.ZipFile(original) as src:
    for k in src.namelist():
     if k not in updates:z.writestr(k,src.read(k))
  for k,v in updates.items():z.writestr(k,v)
def build():
 classes=w/'classes'
 classes.mkdir(exist_ok=True,parents=True)
 args=(e/'__pycache__/mobskill/compile.args').read_text().split(' -d ')[0].replace('Eclipse/dist099/overrides/mods/solrpg.jar',(base/'solrpg.jar').as_posix())
 (w/'compile.args').write_text(args+' -d '+classes.as_posix())
 files='Sol Campaign116 Armory116 ArmoryGuard ArmoryPose KeeperSea KeeperReach TrainingGround Conquest magic/Mastery magic/NaturalPowersServer magic/ChargeSystem magic/SolPlayerMagic magic/FrostStep magic/TempTerrainManager magic/V3BodyNuclearSwordServer magic/MagicDamage magic/SolCloneEntity magic/Companions'.split()
 subprocess.run([Path.home()/'.jdks/ms-21.0.8/bin/javac.exe','@'+str(w/'compile.args'),*[e/(n+'.java') for n in files]],check=True)
 items={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
 items['solhub.mixins.json']=(e/'solhub.mixins.json').read_bytes()
 reg='data/solrpg/solmagic/registry.json'
 items[reg]=(e/'resources'/reg).read_bytes()
 write_archive(art,items,base/'solrpg.jar')
# Each entry pairs a specific, existing template pool with a discovery note.
regions=[
('thuy',35,[
 ('d:foundry','Lò rèn tàn lửa','blast_furnace','Lửa trong xưởng đã tắt nhưng những kho vật liệu vẫn còn. Tiếng kim loại từ tầng dưới có thể báo hiệu một toán canh gác.'),
 ('n:badlands_miner_outpost','Trạm thợ mỏ','iron_pickaxe','Những giàn gỗ trên đá đánh dấu một mạch khai thác cũ. Hòm tiếp tế của thợ mỏ thường nằm gần nơi họ nghỉ ca.'),
 ('m:small_deepslate_house','Trạm đá lơ lửng','deepslate','Một mái nhà đá giữa trời là điểm quan sát hiếm hoi. Hãy để ý khoảng trống giữa sàn và vách.')]),
('kim',40,[
 ('d:abandoned_temple','Đền hoang','chiseled_stone_bricks','Rêu che kín lối vào của những căn phòng nhỏ. Vài gian vẫn còn đồ tế lễ và bẫy cũ.'),
 ('n:jungle_ruins','Phế tích dây leo','vine','Các bức tường đổ tạo thành nơi trú chân. Những khoảng tối sát nền đá đáng để soi đuốc.'),
 ('m:jungle','Vườn cây trên mây','jungle_sapling','Bóng cây hiện ra trên tầng sương báo hiệu một đảo xanh. Trên cao có thể tìm thấy gỗ và chỗ đặt trại.')]),
('hoa',50,[
 ('d:illager_fort','Pháo đài đỏ','crossbow','Quân cướp giữ các kho quân nhu sau tường dày. Tháp canh cũng là nơi quan sát những con đường quanh thành.'),
 ('n:illager_camp','Doanh trại tiền tiêu','red_banner','Lửa trại và cờ hiệu thường lộ vị trí của lính gác. Đồ tiếp tế nằm rải rác giữa các lều.'),
 ('m:red_sand','Đảo cát đỏ','red_sand','Các tầng cát trên cao là điểm nghỉ khi vượt vực. Cẩn thận với nền cát thiếu đá đỡ.')]),
('moc',45,[
 ('d:heavenly_challenger','Chiến hạm giữa mây','spyglass','Boong tàu nằm cao hơn những đỉnh cây. Khoang hàng hứa hẹn chiến lợi phẩm cho ai tìm được đường lên và đường về.'),
 ('n:shrine_tower','Tháp thử thách','bell','Các tầng tháp chia thành những khoảng chiến đấu hẹp. Tiếng động phía trên cho biết nơi lính canh đang chờ.'),
 ('m:large_tower','Tháp đảo nổi','lightning_rod','Từ tháp cao có thể quan sát địa hình và tìm nơi đáp gần nhất. Đừng quên nhìn xuống các ban công.')]),
('tho',45,[
 ('d:keep_kayra','Thành Kayra','iron_bars','Thành cổ bảo vệ những kho sâu phía trong. Cầu thang và lối đi trên tường thành thường dẫn đến các tầng khác nhau.'),
 ('n:creeping_crypt','Hầm mộ rêu phủ','soul_lantern','Căn hầm giữ lại cả của cải lẫn những kẻ canh mộ. Tiếng vọng có thể tiết lộ một hành lang khuất.'),
 ('m:castle_ruin','Thành vỡ trên trời','cracked_stone_bricks','Các vòm tường hở là chỗ ngắm địa hình lý tưởng. Cần chọn điểm đáp vững trước khi thám hiểm.')]),
('bang',40,[
 ('d:monastery','Tu viện băng giá','lantern','Sân trong che gió cho người lữ hành. Những gian phòng quanh hành lang có thể cất giữ vật tư còn sót lại.'),
 ('n:stray_fort','Đồn cung thủ băng','arrow','Đồn đá có tầm bắn xa và nhiều góc khuất. Phần thưởng nằm sau hàng phòng thủ của những cung thủ lạc lối.'),
 ('m:frozen_pond','Hồ băng lơ lửng','packed_ice','Mặt hồ trên cao phản chiếu ánh sáng từ xa. Băng trơn sát mép đảo là mối nguy lớn nhất.')]),
('hai',40,[
 ('d:undead_pirate_ship','Tàu của thủy thủ chết','oak_boat','Một xác tàu còn được canh giữ. Những khoang thấp là nơi đáng tìm hàng hóa của chuyến đi cuối cùng.'),
 ('n:conduit_ruin','Di tích thủy triều','prismarine','Đá lăng trụ báo hiệu một kiến trúc dưới nước. Hãy dự trù dưỡng khí cho những gian phòng ngập sâu.'),
 ('m:palm_island','Đảo cọ trên không','compass','Tán cọ nhìn từ mặt biển là một dấu mốc tốt để định hướng. Đây cũng là chỗ dừng chân khi băng qua vùng nước lớn.')]),
('overworld',100,[
 ('n:tavern_oak','Quán trọ ven đường','bread','Quán trọ là nơi tiếp tế, nghỉ đêm và gặp người qua đường. Các biến thể kiến trúc thay đổi theo vùng.'),
 ('n:ruin_town','Thị trấn bỏ hoang','map','Tường đổ và nền móng cũ hé lộ nghề nghiệp của cư dân. Xưởng thợ thường có vật tư khác với nhà ở.'),
 ('n:undead_crypt','Hầm mộ dưới lòng đất','skeleton_skull','Lối mộ dẫn xuống những hành lang đầy xác sống. Đồ tùy táng có thể nằm ngoài căn phòng lớn nhất.'),
 ('d:bandit_towers','Tháp cướp','bow','Tháp cao của bọn cướp có thể nhìn thấy từ xa. Hãy quan sát các cửa sổ trước khi tiếp cận.'),
 ('d:mining_complex','Tổ hợp khai khoáng','minecart','Nhiều tầng hầm nối với nhà kho và nơi làm việc. Xe goòng và đường ray có thể gợi ra hướng vận chuyển quặng.'),
 ('d:keep_kayra','Đại thành Kayra','shield','Các tháp và sân trong tạo thành nhiều tuyến phòng thủ. Hãy để ý những cánh phụ quanh kho quân nhu.'),
 ('d:illager_corsair','Chiến thuyền ngoài khơi','oak_boat','Boong tàu đầy lính gác, còn khoang dưới là nơi cất hàng. Dòng nước quanh tàu có thể giúp tiếp cận kín đáo.'),
 ('m:castle_tower','Thành trên đảo bay','feather','Một pháo đài giữa mây có thể trở thành điểm quan sát cả vùng. Bờ tường thấp thường có chỗ đáp.'),
 ('m:arena','Võ đài trên mây','iron_sword','Đảo rộng thích hợp để thử sức chiến đấu. Lưu ý mép vực khi gặp kẻ địch biết đẩy lùi.')]),
('nhat',20,[
 ('d:shiraz_palace','Cung điện tro vàng','gold_block','Những phòng nối quanh sân lớn từng cất giữ của cải. Các lối khuất bên hông đáng chú ý hơn cổng chính.'),
 ('n:shrine_combat_tier_5','Điện thử thách cuối','blaze_powder','Không gian chật khiến các đợt giao tranh nối nhau rất nhanh. Hãy cân nhắc lượng vật tư trước khi bước vào.'),
 ('m:volcano','Miệng núi lửa trên trời','magma_block','Vầng sáng giữa không trung để lộ một đảo nóng. Đá quanh vành ngoài cho tầm nhìn xuống vùng dung nham.')])]
def content():
 data='config/paxi/datapacks/eclipse/data/'
 lang='config/ftbquests/quests/lang/en_us.snbt'
 objects={};result={}
 for namespace,(_,_,name) in inputs.items():
  with zipfile.ZipFile(w/name) as z:
   for k in z.namelist():
    if k.startswith('data/'+namespace+'/worldgen/structure/') and k.endswith('.json'):
     objects[namespace+':'+Path(k).stem]=json.loads(z.read(k))
    if not k.startswith('data/'+namespace+'/worldgen/structure_set/') or not k.endswith('.json'):continue
    obj=json.loads(z.read(k));pl=obj['placement']
    if 'spacing' not in pl:continue
    key=Path(k).stem
    if namespace=='nova_structures' and key.startswith(('end_','nether_','villages_')):continue
    space={'major_structures':50,'minor_structures':36,'taverns':24,'wells':19,'remnants':22,'bunker':31,'underground_house':30,'wild_ruin':27,'ruin_town':45,'undead_crypt':43,'creeping_crypt':46,'illager_camp':35,'firewatch_towers':25}.get(key)
    if namespace=='mss':space=max(56,int(pl['spacing']*.78))
    if not space:continue
    pl['spacing']=min(space,pl['spacing'])
    pl['separation']=min(pl['separation'],int(pl['spacing']*.76))
    result[data+k[5:]]=js(obj)
 with zipfile.ZipFile(next(base.glob('*CurseForge.zip'))) as old:
  labels=old.read('overrides/'+lang).decode().replace('\r','').rstrip()
  extra=[]
  for chapter,(dim,weight,entries) in enumerate(regions,1):
   key=next(k for k in old.namelist() if '/quests/chapters/ch%02d_'%chapter in k)
   text=old.read(key).decode().replace('\r','')
   notes=[]
   for j,(asset,title,icon,tip) in enumerate(entries):
    prefix,name=asset.split(':')
    namespace=dict(d='dungeons_arise',n='nova_structures',m='mss')[prefix]
    source=namespace+':'+name
    definition=objects[source].copy()
    slug='expedition/'+dim+'/'+name
    world='minecraft:overworld' if dim=='overworld' else 'sol:'+dim
    if dim!='overworld':
     definition['biomes']=world
     result[data+'sol/worldgen/structure/'+slug+'.json']=js(definition)
     source='sol:'+slug
     spacing=round(dict(d=51,n=39,m=59)[prefix]*(100/weight)**.5)
     placement=dict(type='minecraft:random_spread',spacing=spacing,separation=int(spacing*.68),salt=50611000+chapter*100+j)
     if j:placement['exclusion_zone']=dict(other_set='sol:expedition/'+dim+'/'+entries[j-1][0].split(':')[1],chunk_count=10)
     result[data+'sol/worldgen/structure_set/'+slug+'.json']=js(dict(structures=[dict(structure=source,weight=1)],placement=placement))
    elif name=='tavern_oak':
     result[data+'sol/tags/worldgen/structure/all_taverns.json']=js(dict(replace=False,values=[k for k in objects if k.startswith('nova_structures:tavern_')]))
     source='#sol:all_taverns'
    cond=dict(condition='minecraft:location_check',predicate=dict(dimension=world,structures=source))
    result[data+'sol/advancement/'+slug+'.json']=js(dict(criteria=dict(discover=dict(trigger='minecraft:location',conditions=dict(player=[cond])))))
    qid='%016X'%(0x7A16000000000000+chapter*256+j*2)
    task='%016X'%(int(qid,16)+1)
    extra+=['quest.'+qid+'.title: '+json.dumps(title,ensure_ascii=False),'quest.'+qid+'.quest_desc: ['+json.dumps(tip,ensure_ascii=False)+']']
    notes.append('''\t\t{
            id: "%s"
            icon: { id: "minecraft:%s" }
            shape: "diamond"
            optional: true
            tasks: [{ id: "%s", type: "advancement", advancement: "sol:%s", criterion: "" }]
            x: %.1fd
            y: %.1fd
        }'''%(qid,icon,task,slug,(j%5)*1.65,-1.8-(j//5)*1.6))
   end=text.rfind('\n\t]')
   if end<0:raise ValueError(key)
   result[key[10:]]=(text[:end]+'\n'+'\n'.join(notes)+text[end:]).encode()
  result[lang]=(labels[:labels.rindex('}')]+'\n\t'+'\n\t'.join(extra)+'\n}\n').encode()
  # Wide boss clearances only when building new arenas. No changes to existing player terrain.
  for k in old.namelist():
   if not re.search(r'/conquest/arena[0-8]\.mcfunction$',k):continue
   text=old.read(k).decode().replace('\r','')
   text=text.replace('fill ~-10 ~1 ~-10 ~10 ~15 ~10 air','fill ~-16 ~1 ~-16 ~16 ~24 ~16 air')
   text=re.sub(r'fill ~-10 ~0 ~-10 ~10 ~0 ~10 ', 'fill ~-16 ~0 ~-16 ~16 ~0 ~16 ',text)
   result[k[10:]]=text.encode()
 for name,body in result.items():
  path=w/'patch'/name;path.parent.mkdir(exist_ok=True,parents=True);path.write_bytes(body)
 return result
def package():
 release.mkdir(exist_ok=True)
 src=next(base.glob('*CurseForge.zip'))
 with zipfile.ZipFile(src) as old:manifest=json.loads(old.read('manifest.json'))
 manifest['version']='1.1.6'
 manifest['files']=[f for f in manifest['files'] if f['projectID'] not in {x[0] for x in inputs.values()}]+[dict(projectID=pid,fileID=fid,required=True) for pid,fid,_ in inputs.values()]
 changes=content()
 changes['mods/solrpg.jar']=art.read_bytes()
 shutil.copyfile(art,release/'solrpg.jar')
 manifestfile=release/'Throne-Of-Sol-1.1.6-CurseForge.zip'
 write_archive(manifestfile,{'overrides/'+k:v for k,v in changes.items()}|{'manifest.json':js(manifest)},src)
 changes.update({'mods/'+name:(w/name).read_bytes() for _,_,name in inputs.values()})
 write_archive(release/'Throne-Of-Sol-1.1.6-Update.zip',changes)
 (release/'SHA256.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+'\n' for p in sorted(release.iterdir()) if p.suffix in ('.zip','.jar')))
if __name__=='__main__':
 if 'content' in sys.argv:content()
 elif 'package' in sys.argv:package()
 else:build();content()
