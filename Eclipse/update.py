from pathlib import Path
p=Path("Eclipse/Sol.java")
s=p.read_text().replace('"learned","worn","epoch","step"','"swift","worn","epoch","step","heart","mend","endure","breath"')
s=s.replace('static final String[] skills={"heal1","stamina1","absorb1"};', 'static final int[] talents={10,14,15,16,17};').replace('static final int[] caps={6,4,5};','static final int[] caps={30,20,30};')
s=s.replace('  NeoForge.EVENT_BUS.addListener(this::tick);','''  NeoForge.EVENT_BUS.addListener(this::tick);
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent ev)->{
   if(!ev.getPlayer().isCreative()&&protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent ev)->{
   if(!(ev.getEntity() instanceof net.minecraft.world.entity.player.Player pl&&pl.isCreative())&&protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Detonate ev)->ev.getAffectedBlocks().removeIf(pos->protectedAt(ev.getLevel(),pos)));
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.PistonEvent.Pre ev)->{if(protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock ev)->{
   if(!ev.getEntity().isCreative()&&protectedAt(ev.getLevel(),ev.getPos())&&!ev.getItemStack().isEmpty()&&(ev.getItemStack().getItem() instanceof net.minecraft.world.item.BucketItem||ev.getItemStack().getItem() instanceof net.minecraft.world.item.FlintAndSteelItem||ev.getItemStack().getItem() instanceof net.minecraft.world.item.FireChargeItem))ev.setCanceled(true);
  });
  yesman.epicfight.api.event.EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev->reward(ev.getEntityPatch()));
  yesman.epicfight.api.event.EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev,c)->{if(ev.isParried())reward(ev.getEntityPatch());},-1);''')
s=s.replace(' static ScoreAccess score',''' static boolean protectedAt(net.minecraft.world.level.LevelAccessor a,net.minecraft.core.BlockPos pos){
  if(!(a instanceof net.minecraft.world.level.Level l))return false;
  int x=pos.getX(),z=pos.getZ();
  if(l.dimension().location().getNamespace().equals("sol"))return Math.abs(x)<=88&&z>=-162&&z<=72;
  if(!l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD))return false;
  if(Math.abs(x)<=52&&Math.abs(z)<=52||Math.abs(x-1600)<=88&&z>=-162&&z<=72)return true;
  for(int[] xy:new int[][]{{384,128},{-480,256},{192,-640},{720,430},{-820,-320},{-210,920},{970,-610},{-1100,620}})
   if(Math.abs(x-xy[0])<=16&&Math.abs(z-xy[1])<=16)return true;
  return false;
 }
 static void reward(yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch<?> patch){
  if(!(patch.getOriginal() instanceof ServerPlayer p)||p.getScoreboard().getObjective("worn")==null)return;
  var cd=score(p,"rewardcd");if(cd.get()>0)return;
  int mask=score(p,"worn").get();
  if((mask&4)!=0)p.heal(score(p,"mend").get()*.6f);
  if((mask&16)!=0&&patch instanceof yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch<?> pp)
   pp.setStamina(Math.min(pp.getMaxStamina(),pp.getStamina()+score(p,"breath").get()));
  cd.set(6);
 }
 static int active(int[] v,int i){return (v[11]&(1<<i))==0?0:v[talents[i]];}
 static ScoreAccess score''')
s=s.replace('v[7]*2-', 'v[7]+2*active(v,1)-').replace('v[8]*0.5','v[8]*0.25').replace('v[9]+(r==5','v[9]*.5+(r==5').replace('SPEED,r==5?-.009:r==6&&!p.isInWater()?-.005:r==2?.005:0','SPEED,.003*active(v,0)+(r==5?-.009:r==6&&!p.isInWater()?-.005:r==2?.005:0)').replace('r==5?.3:0','active(v,3)*.08+(r==5?.3:0)').replace('if(r==4)p.setTicksFrozen(0);','mod(p,Attributes.ARMOR_TOUGHNESS,active(v,3));if(r==4)p.setTicksFrozen(0);if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());')
s=s.replace('  if(a>0&&','  var cd=score(p,"rewardcd");if(cd.get()>0&&p.tickCount%5==0)cd.set(cd.get()-1);\n  if(a>0&&')
s=s[:s.index('}else if(k>=20')]+''' }else if(k>=20&&k<25&&v[6]>0&&v[talents[k-20]]<5){
    v[talents[k-20]]++;v[6]--;dirty=true;
   }else if(k>=30&&k<35&&v[talents[k-30]]>0){
    int bit=1<<(k-30);
    if((v[11]&bit)!=0||Integer.bitCount(v[11])<3){v[11]^=bit;dirty=true;}
   }
   '''+s[s.index('if(dirty)v[12]'):]
s=s.replace('ranks[Math.clamp(v[0],0,11)]','Math.min(81,Math.max(1,v[0]))')
p.write_text(s)
p=Path('Eclipse/Panel.java')
s=p.read_text().replace('for(int i=0;i<3;i++){\n   int j=i;boolean open','for(int i=0;i<5;i++){\n   int j=i;boolean open')
s=s[:s.index('int j=i;boolean open')]+'''int j=i,n=state[Sol.talents[i]];
   if(n<5&&state[6]>0)button(171,68+i*19,30,"+",()->press(20+j));
   if(n>0)button(203,68+i*19,78,(state[11]&(1<<i))!=0?"Đang lắp":"Lắp",()->press(30+j));
  }
 }
 '''+s[s.index('void label'):]
s=s.replace('Sinh lực     +2 HP','Sinh lực     +1 HP').replace('+0.5 công','+0.25 công').replace('+1 giáp','+0.5 giáp')
s=s[:s.index('   for(int i=0;i<3;i++){\n    g.drawString')]+'''   for(int i=0;i<5;i++){
    int n=state[Sol.talents[i]];
    g.drawString(font,new String[]{"Chạy  +3%","Máu  +2 HP","Hồi  +0.6 HP*","Bền  +1 cứng","Hồi  +1 thể lực*"}[i]+"   "+(n==0?"Khóa":n+"/5"),x+12,y+73+i*19,(state[11]&(1<<i))!=0?GOLD:-1);
   }
   label(g,170,"Lắp tối đa 3  •  * parry hoặc né chuẩn",GOLD);
'''+s[s.index('  }\n  for(var w:children'):]
p.write_text(s)
