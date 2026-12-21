import fs from 'node:fs'
import path from 'node:path'
import {fileURLToPath} from 'node:url'
// Eclipse Basilica. Four paired transepts face a broken double corona.
export default function build(api){
 const dir=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'./__pycache__/solar5')
 fs.mkdirSync(dir,{recursive:true})
 const tiles=new Map(), chests=[], nodes=[]
 const black='polished_blackstone_bricks', gold='waxed_cut_copper',sun='ochre_froglight',ash='deepslate_tiles',white='calcite', red='red_nether_bricks'
 function set(x,y,z,b){
  x=Math.round(x);y=Math.round(y);z=Math.round(z)
  const k=[x>>5,y>>5,z>>5].map(n=>n*32).join('_')
  if(!tiles.has(k))tiles.set(k,new Map())
  tiles.get(k).set((x%32)*1024+(y%32)*32+z%32,b)
 }
 function box(x,y,z,w,h,d,m){
  for(let i=-w;i<=w;i++)for(let j=0;j<h;j++)for(let k=-d;k<=d;k++)set(x+i,y+j,z+k,m)
 }
 function disc(x,z,r,m){
  for(let u=-r;u<=r;u++)for(let v=-r;v<=r;v++){
   let d=Math.hypot(u,v)
   if(d>r)continue
   set(x+u,79,z+v,black)
   set(x+u,80,z+v,d>r-1||Math.floor(d)==r-6?gold:d>r-3?m:u%8===0&&v%8===0?sun:ash)
   if(d>r-2)for(let j=1;j<=5;j++)set(x+u,79-j,z+v,j===4?m:black)
  }
  for(let j=0;j<r;j++)for(let t=0;t<400;t++)set(x+(r-j)*Math.cos(t),74-j,z+(r-j)*Math.sin(t),j%7===0?gold:black)
 }
 function tower(x,z,h,m){
  for(let j=0;j<h;j++){
   let w=j<5?4:j<h-12?2:j<h-6?3:1
   box(x,81+j,z,w,1,w,[0,4,h-13,h-7].includes(j)?gold:j%13===0?m:black)
   set(x,81+j,z+w,j%6===0?sun:m)
   set(x,81+j,z-w,j%6===0?sun:m)
  }
  for(let j=0;j<10;j++)set(x,81+h+j,z,j===9?sun:gold)
 }
 function arch(x,z,r,m){
  for(let s of [-1,1])for(let j=0;j<r*2;j++)box(x+s*r,81+j,z,1,1,1,j%6===0?gold:m)
  for(let u=-r;u<=r;u++){
   let h=81+r*2+Math.round(Math.sqrt(r*r-u*u))
   box(x+u,h,z,0,3,1,m);set(x+u,h,z+2,gold)
  }
  box(x,80+3*r,z,1,3,2,sun)
 }
 // Processional way, nave, eight bells and crossing bridges
 for(let z=48;z<=500;z++){
  box(272,78,z,6,3,0,black)
  for(let s of [-1,1]){
   set(272+s*5,80,z,z%7?gold:sun)
   if(z%16===0)box(272+s*6,81,z,0,2,0,sun)
  }
 }
 for(let z of [177,369]){
  for(let x=72;x<=472;x++){
   box(x,78,z,0,3,5,black)
   for(let s of [-1,1])set(x,80,z+s*5,x%9?gold:sun)
  }
 }
 const wings=[[72,369,'bricks'],[472,369,'cut_red_sandstone'],[72,177,'blue_ice'],[472,177,'dark_prismarine']]
 for(let [i,[x,z,m]] of wings.entries()){
  disc(x,z,54,m);disc((x+272)/2,z,17,m)
  for(let j=0;j<12;j++){
   if(j%6===0)continue
   let a=j*Math.PI/6
   tower(Math.round(x+46*Math.cos(a)),Math.round(z+46*Math.sin(a)),25+7*((i+j)%4),m)
  }
  arch(x,z,11,m)
  for(let s of [-1,1]){
   for(let h=0;h<9;h++)box(x+s*22,81+h,z,9-h,1,9-h,h%2?gold:m)
   for(let k of [-1,1])for(let t of [13,30])chests.push([x+s*16,81,z+k*t])
  }
  nodes.push([x,81,z])
 }
 disc(272,484,39,white);disc(272,272,65,red);disc(272,65,55,gold)
 for(let s of [-1,1]){
  for(let z of [484,272,65])for(let k of [-1,1])chests.push([272+s*20,81,z+k*12])
  for(let z of [457,400,333,211,146,98])tower(272+s*10,z,28+z%30,red)
  for(let j=0;j<4;j++){
   let x=272+s*26,z=242+j*20
   arch(x,z,6,white)
   for(let y=88;y<=98;y++)set(x,y,z,'chain')
   set(x,87,z,'bell')
  }
 }
 for(let z of [469,433,305,238,113])arch(272,z,9,black)
 for(let r of [40,51,64,79,97]){
  for(let n=0;n<1600;n++){
   let a=n*Math.PI/800
   if(r>51&&n%200<23)continue
   let x=272+r*Math.cos(a),y=146+r*Math.sin(a)
   box(Math.round(x),Math.round(y),36,1,2,1,n%100<6?sun:r%2?gold:black)
  }
 }
 for(let j=0;j<13;j++)box(272,81+j,49,13-j,1,1,j%3===0?gold:black)
 for(let s of [-1,1])tower(272+s*33,50,90,gold)

 let preview
 for(let [key,cells] of tiles){
  let t=api.createStructure([32,32,32])
  for(let [p,b] of cells)api.setBlock(t,[p>>10,(p>>5)&31,p&31],'minecraft:'+b)
  fs.writeFileSync(path.join(dir,key+'.nbt'),t.writeNbt({name:'',dataVersion:3955,compression:'gzip'}))
  if(key==='256_64_32')preview=t
 }
 fs.writeFileSync(path.join(dir,'plan.json'),JSON.stringify({chests,nodes,tiles:[...tiles.keys()]}))
 return {structure:preview,metadata:{name:'solar-throne-detail'}}
}
