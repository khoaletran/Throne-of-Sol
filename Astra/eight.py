from pathlib import Path as P
for m in [True,False]:
 ns='sol' if m else 'ashes'; t=P('Astra/QA' if m else 'Astra/QB')
 c=['gamemode creative','scoreboard players set @s '+('td 80' if m else 'hs_stage 9'),'tag @s remove ast_sun','function '+ns+':astra/status','execute if entity @s[tag=ast1] run say SAVED_FIRST']
 for i in range(2,9):
  c+=['tag @s remove ast'+str(i),'item replace entity @s weapon.mainhand with paper[custom_data={hs_planet_offering:'+str(i)+'},custom_model_data='+str(63800+i)+']','function '+ns+':astra/deposit'+str(i)]
  if i==7:c+=['function '+('sol:depart8' if m else 'ashes:helios/abbey'),'execute if entity @s[tag=!ast_sun,scores={ast_count=7}] run say SEVEN_LOCKED']
 c+=['execute if entity @s[tag=ast_sun,scores={ast_count=8}] run say EIGHT_OK','wait 60','execute if dimension '+('sol:nhat' if m else 'unbound:low_sun')+' run say SUN_OK','clean','wait 12','shot','show','stop']
 (t/'eight.txt').write_text('\n'.join(c))
