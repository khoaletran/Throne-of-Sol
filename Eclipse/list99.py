from pathlib import Path
import json,sys
def entries(k):
 d=json.loads((Path('cache99')/k).read_bytes())
 return d['id'],[f for f in d['files'] if '1.21.1' in f['versions'] and 'NeoForge' in f['versions']]
if __name__=='__main__':
 for k in sys.argv[1:] or [p.name for p in Path('cache99').iterdir()]:
  try:
   id,files=entries(k);print(k,id,[(f['id'],f['name']) for f in files[:2]])
  except: print(k,'?')
