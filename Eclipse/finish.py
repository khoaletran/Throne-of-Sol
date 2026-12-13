from pathlib import Path as P
p=P('Eclipse/forge.py')
s=p.read_text()
s=s.replace('fill ~-4 ~1 ~-66 ~4 ~20 ~-38 air','fill ~-4 ~1 ~-52 ~4 ~20 ~-38 air').replace("fill ~-3 ~1 ~-51 ~3 ~10 ~-51 ladder[facing=south]","""fill ~-3 ~1 ~-51 ~3 ~10 ~-51 ladder[facing=south]
fill ~-3 ~10 ~-62 ~3 ~10 ~-52 polished_blackstone
fill ~-3 ~11 ~-62 ~3 ~18 ~-52 air""")
s=s.replace("fn('build/solarhub',", "fn('build/solarhub',")
s=s.replace("phase(delay,f'execute at @a",'''half=[150,300,210,166,200,180,150,150,250][i]
 # A second phase locks a line through the previous foot position. Movement perpendicular to the line avoids both hits.
 phase(delay,f'execute if score @s bell matches ..{half} at @a[distance=..45] run summon marker ~ ~ ~ {{Tags:["lane{i}"]}}')
 for q in [-9,-6,-3,3,6,9]:
  a,b=[(q,0),(0,q),(q,q),(q,-q)][i%4]
  phase(f'{delay}..{burst-1}',f'execute at @e[tag=lane{i},distance=..90] positioned ~{a} ~ ~{b} run particle minecraft:soul_fire_flame ~ ~0.4 ~ 0.7 0.2 0.7 0.01 6')
  phase(burst,f'execute at @e[tag=lane{i},distance=..90] positioned ~{a} ~ ~{b} as @a[distance=..2.25,gamemode=survival] run damage @s 4 minecraft:magic')
 phase(burst,f'kill @e[tag=lane{i}]')
 phase(delay,f'execute at @a''')
s=s.replace('{[150,250,150,150,200,180,150,150,250][i]}','{half}')
s=s.replace("fn(f'battle{i}',run(",'''fn(f'battle{i}',run(f'unless entity @e[tag=keeper{i},distance=..110]',f'kill @e[tag=hot{i}]')+run(f'unless entity @e[tag=keeper{i},distance=..110]',f'kill @e[tag=lane{i}]')+run(''')
s=s.replace("hit('retry'+str(i),at(b+9,f'function sol:battle{i}'))","hit('retry'+str(i),run(f'if score @s td matches {b+9} unless entity @e[tag=keeper{i},distance=..110]',f'function sol:battle{i}'))")
s=s.replace('if score @s td matches 80 if dimension sol:nhat','if score @s td matches 80 if dimension sol:nhat unless entity @e[tag=keeper8,distance=..110]')
s=s.replace("adv('unused')",'')
s=s.replace("m=json.loads((R/'pack/manifest.json')","m=json.loads((R/'pack/manifest.json')")
s=s.replace("wr(ov/'config/sol-step.txt','3')","wr(ov/'config/sol-step.txt','3')")
s=s.replace('8] else','8] else')
s=s.replace("if j==5:quest", "if j==5:quest")
p.write_text(s)
p=P('Eclipse/Probe.java')
s=p.read_text().replace('else if(s.equals("dig"))','''else if(s.equals("check")){var server=m.getSingleplayerServer();server.execute(()->{var p=server.getPlayerList().getPlayers().get(0); var pos=p.blockPosition().below();var e=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(p.level(),pos,p.level().getBlockState(pos),p);System.out.println("BLOCKCHECK "+pos+" "+p.isCreative()+" "+NeoForge.EVENT_BUS.post(e).isCanceled());});}
 else if(s.equals("tired")){var server=m.getSingleplayerServer();server.execute(()->{var p=server.getPlayerList().getPlayers().get(0);var pp=yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(p,yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);pp.setStamina(1);pp.setStaminaRegenAwaitTicks(50);});}
 else if(s.equals("dig"))''')
p.write_text(s)

