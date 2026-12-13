from pathlib import Path as P
p=P('Eclipse/forge.py');s=p.read_text()
s=s[:s.index('def hub():')]+"exec((R/'hall.py').read_text(encoding='utf8'))\n"+s[s.index('def planet(i):'):]
s=s.replace('(-41,-41,41,41)','(-48,-48,47,48)').replace('marker(0,-5,5','marker(0,11,7').replace("plaque(6,-5,6","plaque(3,11,9")
s=s.replace(" # steps along"," wings(i)\n for xx,zz in [(-32,-13),(33,-28),(-38,-46),(47,-8)]:\n  sign=1 if xx>0 else -1\n  box(min(sign*7,xx-sign*3),-5,zz-2,max(sign*7,xx-sign*3),-1,zz+2,'air')\n  box(min(sign*7,xx-sign*3),-6,zz-2,max(sign*7,xx-sign*3),-6,zz+2,W)\n plaque(3,11,9,'back','Về Tu viện') if i!=8 else None\n # steps along")
s=s.replace(" plaque(3,11,9,'back','Về Tu viện')\n","")
s=s.replace('~ ~ ~42 run','~ ~ ~66 run').replace('85 if i==8','115 if i==8')
s=s.replace("fill ~-4 ~1 ~-39 ~4 ~10 ~-18 air\nfill ~-4 ~ ~-40 ~4 ~ ~-18 polished_blackstone\nfill ~-2 ~-6 ~-41 ~2 ~ ~-41 ladder[facing=north]",'''fill ~-4 ~1 ~-54 ~4 ~18 ~-38 air
fill ~-4 ~ ~-54 ~4 ~ ~-18 polished_blackstone
fill ~-3 ~ ~-51 ~3 ~10 ~-51 ladder[facing=south]
fill ~-3 ~ ~-52 ~3 ~10 ~-52 polished_blackstone
fill ~-3 ~1 ~-51 ~3 ~10 ~-51 ladder[facing=south]''')
s=s.replace('u,v=pads[i]','u,v=pads[i];du,dv=front[i];u+=5*du;v+=5*dv').replace('~{u} ~2 ~{v}','~{u} ~3 ~{v}')
s=s.replace(" if i<7:quest",''' if i<7:quest(f'q{b+10}',name+' • Huy hiệu','Về Tu viện đọc lại lời chứng ở Hồi âm.',[('gold_ingot',4)])
 if i<7:quest''')
s=s.replace("fn('start','\\n'.join(read('start').splitlines()[:6])","fn('start','\\n'.join(read('start').splitlines()[:6])")
s=s.replace('if False else tp(i,','if False else tp(i,').replace("tp(i,'port'+str(i),0) if False else ","")
s=s.replace("menu+='scoreboard players set @s nav 0\\n' if False else run","menu+=run")
s=s.replace("fn('load',load+'scoreboard objectives add transit dummy')","fn('load',load+'scoreboard objectives add transit dummy')")
s=s.replace("fn('load',load)\n","")
s=s.replace("if i==8:\n  lines+=", "if i==8:\n  lines+=")
s=s.replace('forceload add {x} {z-90}', 'forceload add {x} {z-90}\\\\nforceload add {x} {z+66}'.replace('\\\\n','\\n'))
s=s.replace('if j==5:quest','if j==5:quest')
s=s.replace("fn('touch',touch",'''for i,typ in [(0,"cataclysm:amethyst_crab"),(2,"cataclysm:ignited_revenant"),(5,"cataclysm:frosted_prison"),(6,"cataclysm:coralssus")]:
 if i==5:continue
 k=f"side{i}"
 path=root/f"function/{k}.mcfunction"
 sidebody=path.read_text(encoding="utf8")
 path.write_text(sidebody+run(f"unless entity @e[tag=exile{i},distance=..64] positioned ~5 ~ ~",spawn(typ,"exile"+str(i))),encoding="utf8")
 event("exile"+str(i),typ,dims[i],run(f"if dimension {dims[i]}","give @s "+["diamond 3","golden_apple 3","netherite_scrap 1","emerald 8","emerald 8","emerald 8","heart_of_the_sea"][i]))
fn('touch',touch''')
s=s.replace(',(5,"cataclysm:frosted_prison")','').replace(' if i==5:continue\n','')
p.write_text(s)
p=P('Eclipse/Sol.java')
s=p.read_text().replace('z<=72','z<=116').replace('Math.abs(z)<=52','Math.abs(z)<=55').replace('Math.abs(x)<=52','Math.abs(x)<=55')
s=s.replace('  NeoForge.EVENT_BUS.addListener(this::tick);','''  NeoForge.EVENT_BUS.addListener(this::tick);
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityMobGriefingEvent ev)->{if(ev.getEntity()!=null&&protectedAt(ev.getEntity().level(),ev.getEntity().blockPosition()))ev.setCanGrief(false);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent ev)->{if(protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);});''')
p.write_text(s)
