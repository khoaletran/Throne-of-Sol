from list99 import *
import zipfile,requests,concurrent.futures as cf,hashlib
out=Path('jars99');out.mkdir(exist_ok=True)
def get(k):
 try:
  slug,_,idx=k.partition(':')
  id,files=entries(slug)
  f=files[int(idx or 0)];n=str(f['id']);name=f['name']
  assert Path(name).name==name and name.endswith('.jar')
  p=out/name
  for domain in ['edge.forgecdn.net','mediafilez.forgecdn.net','media.forgecdn.net']:
   if p.exists():break
   try:
    res=requests.get(f'https://{domain}/files/{n[:-3]}/{int(n[-3:])}/{name}',timeout=45)
    if res.ok and len(res.content)==f['filesize']:p.write_bytes(res.content)
   except:pass
  if not p.exists():print(k,'unavailable',flush=True);return
  with zipfile.ZipFile(p) as z:assert not z.testzip()
  print(k,name,flush=True)
 except Exception as e:print(k,str(e)[:80])
with cf.ThreadPoolExecutor(6) as pool:list(pool.map(get,sys.argv[1:]))
