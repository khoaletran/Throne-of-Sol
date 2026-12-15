// Sân II. Origin is the middle of the back edge, local x = -4..4.
import fs from 'node:fs'
import path from 'node:path'
export default function build(api){
 let t
 for(let i=0;i<9;i++){
  t=api.createStructure([9,6,4])
  const m=(x,y,z,name)=>api.setBlock(t,[x+4,y,z],name.includes(':')?name:'minecraft:'+name)
  const trims=['gilded_blackstone','waxed_cut_copper','cut_red_sandstone','polished_basalt','purpur_block','blue_ice','dark_prismarine','stripped_dark_oak_log','gold_block']
  for(let x=-4;x<=4;x++)for(let z=0;z<4;z++)m(x,0,z,z==3&&x%2==0?trims[i]:'deepslate_tiles')
  for(let s of [-1,1]){
   for(let y=1;y<=4;y++)m(s*4,y,0,y==3?'ochre_froglight':trims[i])
   m(s*4,5,0,'polished_blackstone_slab')
  }
  if(i==0||i==5){
   for(let y of [2,4]){
    const z=i==0?1:2
    m(-4,y,z,'create:creative_motor[facing=east]')
    m(-3,y,z,'create_optics:laser_emitter[facing=east]')
    if(i==0){
     m(0,y,1,'create_optics:adjustable_mirror[facing=up]')
     m(0,y,3,'create_optics:optical_sensor[facing=north]')
     m(1,y,3,'redstone_lamp')
    }else{
     m(-1,y,2,'create_optics:dispersion_prism[axis=y]')
     m(0,y,2,'blue_ice')
     m(3,y,2,'create_optics:optical_sensor[facing=west]')
     m(4,y,2,'redstone_lamp')
    }
   }
   for(let x=-3;x<=3;x++)m(x,1,2,trims[i])
  }
  if(i==1){
   for(let x=-3;x<=3;x++){
    m(x,1,2,'waxed_cut_copper')
    m(x,2,2,'pneumaticcraft:pressure_tube')
    m(x,2,1,'pneumaticcraft:pressure_tube')
   }
   for(let x of [-3,0,3])m(x,3,2,'copper_bulb')
  }
  if([2,6,7].includes(i)){
   for(let x of [-1,1])m(x,1,2,'create:fluid_tank')
   m(0,1,2,'create:mechanical_pump[facing=east]')
   m(0,2,2,'create:cogwheel[axis=x]')
   m(-1,2,2,'create:creative_motor[facing=east]')
   if(i==2){
    m(-3,4,2,'create:creative_motor[facing=east]')
    m(-2,4,2,'create:mechanical_drill[facing=east]')
   }
   if(i==6)for(let x of [-3,3])for(let y=1;y<=3;y++)m(x,y,2,'prismarine_bricks')
   if(i==7){
    m(2,1,2,'stone_slab[type=bottom]')
    m(3,1,2,'farmland')
    m(2,1,1,'waxed_cut_copper');m(2,1,3,'glass')
    m(3,2,1,'ochre_froglight')
   }
  }
  if(i==3)for(let x of [-3,0,3]){
   m(x,1,1,'copper_block');m(x,2,1,'redstone_wire')
   m(x,2,2,'redstone_lamp')
   m(x,3,2,'lightning_rod[facing=up]')
  }
  if(i==4||i==8){
   for(let x of (i==4?[-2,2]:[0])){
    for(let dx=-2;dx<=2;dx++)for(let dy=-2;dy<=2;dy++){
     let r=dx*dx+dy*dy
     if(r>=4&&r<=5)m(x+dx,3+dy,2,dx*dy?'waxed_cut_copper':'ochre_froglight')
    }
    m(x,3,0,'create:creative_motor[facing=south]')
    m(x,3,1,'create:mechanical_bearing[facing=south]')
    m(x,3,2,'magenta_glazed_terracotta[facing=north]')
   }
   if(i==8)for(let x of [-4,-3,3,4])m(x,1,3,'blackstone')
  }
  fs.writeFileSync(path.resolve('Eclipse/__pycache__/drive6/court-'+i+'.nbt'),t.writeNbt({name:'',dataVersion:3955,compression:'gzip'}))
 }
 return {structure:t,metadata:{name:'court-sun'}}
}
