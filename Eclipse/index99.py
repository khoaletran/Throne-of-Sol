import requests,concurrent.futures as cf,sys,re,json
from pathlib import Path
d=Path('cache99');d.mkdir(exist_ok=True)
def fetch(k):
 for url in ['https://www.curseforge.com/minecraft/mc-mods/'+k+'/files/all?page=1&pageSize=20&version=1.21.1','https://www.curseforge.com/minecraft/mc-mods/'+k+'/files/all','https://api.cfwidget.com/minecraft/mc-mods/'+k,'https://www.curseforge.com/minecraft/mc-mods/'+k]:
  try:
   r=requests.get(url,timeout=14,headers={'User-Agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36'})
   if r.ok:
    (d/k).write_bytes(r.content);print(k,len(r.content),url[:14],flush=True);return
  except Exception as e:pass
 print(k,'none',flush=True)
with cf.ThreadPoolExecutor(5) as p:list(p.map(fetch,sys.argv[1:]))
