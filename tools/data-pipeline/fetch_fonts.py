import urllib.request, os, time
from concurrent.futures import ThreadPoolExecutor, as_completed
UA='Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131 Safari/537.36'
def fetch(p):
    fn=f'fonts_v2_all/p{p}.ttf'
    if os.path.exists(fn) and os.path.getsize(fn)>50000: return p, os.path.getsize(fn)
    url=f'https://static-cdn.tarteel.ai/qul/fonts/quran_fonts/v2/ttf/p{p}.ttf'
    for attempt in range(4):
        try:
            req=urllib.request.Request(url,headers={'User-Agent':UA})
            with urllib.request.urlopen(req,timeout=60) as r: data=r.read()
            if data[:4] not in (b'\x00\x01\x00\x00', b'true', b'OTTO', b'ttcf'): raise ValueError('not ttf '+repr(data[:8]))
            open(fn,'wb').write(data); return p, len(data)
        except Exception as e:
            if attempt==3: return p, f'ERR {e}'
            time.sleep(1.0*(attempt+1))
start=time.time(); total=0; errs=[]
with ThreadPoolExecutor(max_workers=10) as ex:
    futs=[ex.submit(fetch,p) for p in range(1,605)]
    for i,f in enumerate(as_completed(futs),1):
        p,res=f.result()
        if isinstance(res,str): errs.append((p,res))
        else: total+=res
        if i%100==0: print('done',i,'errs',len(errs),'MB',round(total/1e6,1),'elapsed',round(time.time()-start,1),flush=True)
print('finished errs',len(errs),errs[:5],'MB',round(total/1e6,1),'elapsed',round(time.time()-start,1))
