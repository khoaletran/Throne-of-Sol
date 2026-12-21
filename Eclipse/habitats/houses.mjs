import fs from 'node:fs'
import path from 'node:path'
import {fileURLToPath} from 'node:url'

// Local coordinates x,z = -6..6. Entrances on the street axis z, ground at y=0.
const base = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../__pycache__/habitats/assets/data/solhab/structure')
const materials = [
 'deepslate_bricks polished_basalt waxed_cut_copper orange_stained_glass shroomlight',
 'tuff_bricks mud_bricks waxed_oxidized_cut_copper yellow_stained_glass ochre_froglight',
 'cut_red_sandstone red_sandstone terracotta red_stained_glass shroomlight',
 'polished_deepslate basalt waxed_exposed_cut_copper purple_stained_glass pearlescent_froglight',
 'smooth_sandstone end_stone_bricks purpur_block purple_stained_glass ochre_froglight',
 'stone_bricks calcite packed_ice light_blue_stained_glass sea_lantern',
 'dark_prismarine prismarine_bricks stripped_spruce_wood cyan_stained_glass sea_lantern',
 'oak_planks dark_oak_wood moss_block lime_stained_glass verdant_froglight'
]
const furnishings=[
 'crafting_table furnace blast_furnace loom smoker cartography_table',
 'honeycomb_block waxed_copper_block cauldron piston bookshelf decorated_pot',
 'red_wool spruce_planks barrel lectern crafting_table loom',
 'grindstone crafting_table smithing_table blast_furnace barrel amethyst_block',
 'barrel moss_block cartography_table tinted_glass bookshelf amethyst_block',
 'white_wool bookshelf smoker packed_ice loom grindstone',
 'barrel crafting_table bookshelf tinted_glass cauldron spruce_planks',
 'moss_block loom flowering_azalea_leaves brewing_stand crafting_table mossy_stone_bricks'
]
// Six plans in each family. Voids are courtyards, not filled-in roof panels.
const plans=[
 (x,z)=>Math.abs(x)<=3,
 (x,z)=>x<2||z<0,
 (x,z)=>z<3||Math.abs(x)<=2,
 (x,z)=>Math.abs(z)<=3,
 (x,z)=>Math.abs(x)+Math.abs(z)<=7,
 (x,z)=>Math.abs(x)<=4&&Math.abs(z)<=4,
 (x,z)=>x*x+z*z<=25,
 (x,z)=>Math.abs(x)<3||Math.abs(z)<3,
 (x,z)=>x<0||Math.abs(z)<=3,
 (x,z)=>Math.abs(x)<=3||Math.abs(z)>=3,
 (x,z)=>Math.abs(z)<=3||x>0,
 (x,z)=>Math.abs(x)+Math.abs(z+1)<=6||Math.abs(x)<=2
]
const forms=[[0,1,2,3,8,5],[3,1,4,0,6,5],[11,0,9,8,7,2],[10,5,3,7,1,4],[3,6,5,0,9,4],[6,8,7,0,3,11],[0,10,9,4,5,3],[11,7,8,6,3,1]]
export default function build(api){
 fs.mkdirSync(base,{recursive:true})
 const all=api.createStructure([8*15,17,12*15])
 for(let i=0;i<8;i++)for(let j=0;j<6;j++)for(let v=0;v<2;v++){
  const s=api.createStructure([13,17,13]), [floor,wall,rib,glass,lamp]=materials[i].split(' ')
  const cells=new Map(), inside=(x,z)=>Math.abs(x)<=5&&Math.abs(z)<=5&&plans[forms[i][j]](x,z)
  const set=(x,y,z,m)=>cells.set([x,y,z].join(','),m)
  const post=(x,z,a,b,m)=>{for(let y=a;y<=b;y++)set(x,y,z,m)}
  let H=[5,5,7,4,4,8][j]
  const radius=(x,z)=>Math.max(Math.abs(x),Math.abs(z))
  for(let x=-6;x<=6;x++)for(let z=-6;z<=6;z++){
   let a=Math.abs(x),b=Math.abs(z),edge=!inside(x+1,z)||!inside(x-1,z)||!inside(x,z+1)||!inside(x,z-1)
   if(!inside(x,z)){
    if(a<=1)set(x,0,z,floor)
    continue
   }
   set(x,0,z,(x+z)%5===0?rib:floor)
   if(edge){
    let bay=(x+z+15)%4
    for(let y=1;y<=H;y++){
     if(a<2&&y<4)continue
     if([3,4].includes(j)&&z>0&&y<H&&bay!==0)continue
     set(x,y,z,!bay?rib:y===H?floor:y>=2&&y<=H-2&&bay!==3?glass:wall)
    }
    if(!bay&&a>=2)set(x,H-1,z,lamp)
   }
   let h=H+1
   switch(i){
    case 0:h+=j===2?(x+5)%4:Math.floor((5-a)/2);break
    case 1:h+=j===2?0:Math.round(2*Math.cos(x*.6))+2;break
    case 2:h+=Math.floor((5-z)/4);break
    case 3:h+=Math.floor((x+5)/3);break
    case 4:h+=Math.round(Math.sqrt(Math.max(0,30-x*x-z*z))*.8);break
    case 5:h+=Math.floor((6-radius(x,z))*.7);break
    case 6:h+=Math.floor((5-b)/2);break
    case 7:h+=Math.floor((6-a)/2)+(z>1?1:0);break
   }
   set(x,h,z,(i===1||i===4)&&z%3!==0?glass:(z%4===0||edge)?rib:wall)
   if(i===0&&j===2&&(x+5)%4===3)post(x,z,H+1,h-1,glass)
   if(i===5)set(x,h+1,z,'snow_block')
   if(i===7&&edge&&(x+z)%3===0)set(x,h+1,z,'moss_block')
   if(z%4===0&&x%3===0&&h>H+1)set(x,h-1,z,rib)
  }
  // Distinct structures: undercroft, furnace, gear, cliff gallery, stairs and observatory.
  for(const k of [-1,1]){
   if(i===0){
    if(j<3)post(2*k,-2,1,H+5+(j===2?2:0),'bricks')
    else post(k*4,2,1,H+1,'blackstone')
    if(j===2)for(let x=2;x<=4;x++){set(k*x,1,0,'blast_furnace');set(k*x,2,0,lamp)}
   }
   if(i===1){
    for(let z=-4;z<=4;z++){
     set(k*3,j===2?1:3+(z>0?1:0),z,rib)
     if(j===2)set(k*2,1,z,'cyan_stained_glass')
     if(z%3===0)post(k*3,z,1,3,wall)
    }
    if(j===5)for(let z of [-2,2])post(2*k,z,H,H+6,wall)
   }
   if(i===2){
    for(let z=-5;z<0;z++)post(k*5,z,1,H+2-Math.abs(z+4),'red_terracotta')
    for(let u=0;u<4;u++)set(k*(2+u),H-u+1,5,rib)
    if(j===2)for(let z of [-3,3])post(3*k,z,1,3,'barrel')
   }
   if(i===3){
    for(let z of [-3,3])for(let t=0;t<=4;t++)set(k*(5-t),H-2+t,z,rib)
    if(j===5){post(3*k,-1,1,13,'polished_basalt');for(let y of [9,11,13])set(3*k,y,-1,'amethyst_block')}
   }
   if(i===4){
    for(let u=-4;u<=4;u++)set(u,H+Math.round(4*Math.sqrt(1-u*u/16)),k*3,'purpur_pillar')
    if(j===1)for(let u=-2;u<=2;u++)set(k*2,1,u,'moss_block')
   }
   if(i===5){
    for(let z of [-2,2])post(4*k,z,1,H,'spruce_log')
    if(j===2){post(3*k,0,1,H+4,'stone_bricks');set(k*3,2,1,lamp)}
   }
   if(i===6){
    for(let z of [-4,0,4])post(5*k,z,0,H+1,'stripped_spruce_log')
    if(j===2)for(let z of [-3,3])post(3*k,z,1,5,'bookshelf')
    if(j===3)for(let z=-2;z<=2;z++)post(k*3,z,2,4,glass)
   }
   if(i===7){
    for(let t=0;t<5;t++)post((5-t)*k,-2,1+t,3+t,wall)
    if(j===5)post(5*k,1,1,k<0?4:2,'mossy_stone_bricks')
   }
  }

  // Each trade uses different load paths, storeys and frontage, not just a colour swap.
  const erase=(x,y,z)=>cells.delete([x,y,z].join(','))
  const beamX=(x1,x2,y,z,m)=>{for(let x=x1;x<=x2;x++)set(x,y,z,m)}
  const band=(r,y,m)=>{for(let a=-r;a<=r;a++)for(let s of [-r,r]){set(a,y,s,m);set(s,y,a,m)}}
  if(j===0){
   // Longhouse with a shaded loading porch and a raised sleeping loft.
   for(let z=2;z<=6;z++)beamX(-3,3,5-Math.floor((z-2)/3),z,z%2?rib:wall)
   for(let k of [-3,3])post(k,6,0,4,wall)
   for(let x=-2;x<=-1;x++)for(let z=-4;z<=0;z++)set(x,3,z,floor)
   for(let z=2;z<=5;z++)set(-2,5-z,z,floor)
   for(let z=-4;z<2;z+=2)post(3,z,1,5,wall)
  }
  if(j===1){
   // Side yard with a two-storey head house; the other wing is a low, glazed workroom.
   for(let x=-4;x<=0;x++)for(let z=-4;z<=0;z++){
    for(let h=6;h<12;h++)erase(x,h,z)
    set(x,5,z,floor)
    if(x===-4||x===0||z===-4||z===0)post(x,z,6,9,(x+z)%2?glass:wall)
    set(x,10+Math.floor((x+4)/2),z,rib)
   }
   for(let z=0;z<=4;z++)set(-3,5-z,z,wall)

   for(let x=-4;x<=-1;x++)set(x,7,0,glass)

   for(let z=1;z<=5;z++)set(4,0,z,floor)
   for(let z=1;z<=4;z++)set(4,1,z,i===5?'snow_block':i===1?'cyan_stained_glass':'moss_block')
  }
  if(j===2){
   // Pair of working galleries under a tall centre skylight.
   for(let z=-4;z<=4;z++){
    for(let x=-1;x<=1;x++){
     for(let y=8;y<=13;y++)erase(x,y,z)
     set(x,10,z,z%3?glass:rib)
    }
    for(let s of [-1,1]){
     set(2*s,4,z,floor);set(3*s,4,z,floor)
     post(s*2,z,8,10,z%3?glass:wall)
    }
   }
   for(let z of [-3,0,3])beamX(-4,4,6,z,wall)
   for(let u of [-4,4]){post(u,5,0,7,rib);post(u,4,0,7,wall)}
   beamX(-4,4,7,5,rib)
   for(let x of [-3,3])for(let z=2;z<=5;z++)set(x,6-z,z,floor)
  }
  if(j===3){
   // Open loading shed. Expose the truss and suspend the work light over the yard.
   for(let z=1;z<=6;z++)for(let x=-5;x<=5;x++){
    for(let y=1;y<=13;y++)erase(x,y,z)
    set(x,0,z,floor)
    if(z<=4)set(x,5+Math.floor((5-Math.abs(x))/3),z,z%2?rib:floor)
   }
   for(let s of [-1,1]){
    post(5*s,4,1,5,wall)
    for(let t=0;t<3;t++)set((5-t)*s,3+t,4,wall)
    for(let z=2;z<=4;z++)set(3*s,1,z,'barrel')
   }
   beamX(-5,5,6,4,wall);set(0,5,4,lamp)
  }
  if(j===4){
   // A low pavilion, separated corner posts and two retractable awnings.
   for(let x=-5;x<=5;x++)for(let z=-5;z<=5;z++){
    if(z>=0)for(let y=1;y<=13;y++)erase(x,y,z)
    if(z>=0&&z<=3)set(x,0,z,floor)
    if(z>=0&&z<=4&&Math.abs(x)<5)set(x,5-Math.floor(z/3),z,x%2?rib:wall)
   }
   for(let k of [-4,4]){
    post(k,4,0,4,wall);set(k,3,3,lamp)
    post(k,-4,0,5,wall)
   }
   for(let x of [-3,-2,2,3])set(x,1,3,floor)
   if(i===4)for(let t=0;t<=6;t++)set(t-3,6+t,0,'tinted_glass')
  }
  if(j===5){
   // Lantern house: projecting balcony and a smaller upper level.
   for(let x=-5;x<=5;x++)for(let z=-5;z<=5;z++){
    for(let h=8;h<=15;h++)erase(x,h,z)
    set(x,8,z,floor)
    if(Math.max(Math.abs(x),Math.abs(z))===3)post(x,z,9,11,(x*z)%3===0&&(x+z)%2?glass:wall)
    if(Math.abs(x)<=3&&Math.abs(z)<=3)set(x,12,z,rib)
   }
   band(5,9,rib);band(4,12,wall);band(2,13,rib)
   for(let x=-2;x<=2;x++)beamX(-2,2,13,x,wall)
   if(i===1){
    for(let z=-1;z<=1;z++)for(let x=-1;x<=1;x++)for(let h=7;h<=13;h++)erase(x,h,z)
   }else post(0,0,13,15,i===3?'amethyst_block':lamp)
   for(let s of [-1,1])for(let z=-4;z<=4;z++)set(3*s,5,z,floor)
  }

  const side=v?1:-1
  set(2*side,1,1,furnishings[i].split(' ')[j])
  if(!v){post(2,-1,1,2,'bookshelf');set(2,1,0,'crafting_table')}
  else{for(let z=-1;z<=1;z++)set(-2,1,z,'spruce_slab');set(-2,2,-1,'lantern')}
  for(let z of [-2,2])set(0,H,z,lamp)
  for(let [key,m] of cells){
   let [x,y,z]=key.split(',').map(Number),id='minecraft:'+m
   api.setBlock(s,[x+6,y,z+6],id)
   api.setBlock(all,[i*15+x+6,y,(j*2+v)*15+z+6],id)
  }
  fs.writeFileSync(path.join(base,'lot_'+i+'_'+j+'_'+v+'.nbt'),s.writeNbt({name:'',dataVersion:3955,compression:'gzip'}))
 }
 return {structure:all,metadata:{name:'sol-habitats-96'}}
}
