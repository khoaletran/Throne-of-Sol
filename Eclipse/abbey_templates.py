"""Compile geometry between command barriers. Keep scripted triggers and entities in place."""
from collections import defaultdict
from itertools import product
from pathlib import Path
import sys, io, gzip, re
from zipfile import ZipFile,ZIP_DEFLATED
root=Path(__file__).resolve().parent
sys.path.insert(0,str(root/'__pycache__/landscape/lib'))
import nbtlib as n
from nbtlib import String as S,Int as I,Compound as C,List as L
def compile_hub(data):
    lines=data.decode().splitlines()
    files={}
    result=[]
    cells={}
    def flush():
        if not cells:return
        groups=defaultdict(list)
        for point,block in cells.items():
            x,y,z=point
            groups[((x+48)//32,y//32,(z+48)//32)].append((point,block))
        for group in groups.values():
            axes=list(zip(*(p for p,b in group)))
            low=[min(a) for a in axes]
            size=[max(a)-min(a)+1 for a in axes]
            palette=L[C]()
            blocks=L[C]()
            ids={}
            for pos,block in group:
                if block not in ids:
                    name,_,props=block.partition('[')
                    prop=C({'Name':S(name if ':' in name else 'minecraft:'+name)})
                    if props:prop['Properties']=C({k:S(v) for k,v in (x.split('=') for x in props.rstrip(']').split(','))})
                    ids[block]=len(palette)
                    palette.append(prop)
                blocks.append(C({'pos':L[I]([v-base for v,base in zip(pos,low)]),'state':I(ids[block])}))
            t=n.File({'DataVersion':I(3955),'size':L[I](size),'palette':palette,'blocks':blocks,'entities':L[C]()})
            buf=io.BytesIO()
            t.write(buf)
            name='abbey/section_'+str(len(files))
            files['structure/'+name+'.nbt']=gzip.compress(buf.getvalue(),mtime=0)
            result.append('place template sol:'+name+' '+' '.join('~'+str(v) for v in low))
        cells.clear()
    for i,line in enumerate(lines):
        parts=line.split()
        if i<12 or not parts or parts[0] not in ('setblock','fill') or parts[-1]=='keep' or i>=32626:
            flush()
            result.append(line)
            continue
        assert len(parts)==(5 if parts[0]=='setblock' else 8) and '{' not in line,line
        assert all(re.fullmatch('~-?[0-9]*',c) for c in parts[1:-1])
        coords=[int(s[1:] or '0') for s in parts[1:-1]]
        a=coords[:3]
        b=coords[3:] or a
        for pos in product(*(range(min(x,y),max(x,y)+1) for x,y in zip(a,b))):
            cells[pos]=parts[-1]
    flush()
    print('Abbey sections:',len(files),'commands:',len(lines),'->',len(result))
    files['function/build/hub.mcfunction']=('\n'.join(result)+'\n').encode()
    return files
if __name__=='__main__':
    import hashlib
    with ZipFile(next((root/'Throne-Of-Sol-1.1.4').glob('*XP-test-LOCAL.zip'))) as z:
        data=z.read('overrides/config/paxi/datapacks/eclipse/data/sol/function/build/hub.mcfunction')
    with ZipFile(root/'resources/sol/abbey.zip','w',ZIP_DEFLATED) as z:
        z.comment=hashlib.sha256(data).hexdigest().encode()
        for name,b in compile_hub(data).items():z.writestr(name,b)
