// Three-wide control cabinet. The front faces the player approaching from +Z.
export default function build(api) {
 const t=api.createStructure([3,3,2])
 const put=(x,y,z,b)=>api.setBlock(t,[x,y,z],b)
 for(let x=0;x<3;x++)for(let z=0;z<2;z++)
   put(x,0,z,x===1?'minecraft:chiseled_polished_blackstone':'minecraft:waxed_cut_copper')
 put(0,1,0,'minecraft:polished_basalt')
 put(1,1,0,'create:creative_motor[facing=south]')
 put(2,1,0,'minecraft:polished_basalt')
 put(1,1,1,'create:cogwheel[axis=z]')
 put(2,1,1,'create:cogwheel[axis=z]')
 put(0,1,1,'minecraft:redstone_lamp')
 for(let x=0;x<3;x++)put(x,2,0,x===1?'minecraft:chiseled_tuff':'minecraft:polished_blackstone_slab')
 return {structure:t,metadata:{name:'main6-drive'}}
}
