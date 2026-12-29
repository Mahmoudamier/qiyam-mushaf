import json, urllib.request, time, os, sys
from concurrent.futures import ThreadPoolExecutor, as_completed
UA='Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131 Safari/537.36'
def fetch(p):
    fn=f'pages_api/{p:03d}.json'
    if os.path.exists(fn) and os.path.getsize(fn)>1000:
        try:
            d=json.load(open(fn,encoding='utf-8'))
            if d.get('verses'): return p, len(d['verses'])
        except Exception: pass
    url=f'https://api.quran.com/api/v4/verses/by_page/{p}?mushaf=1&words=true&word_fields=code_v2&per_page=50'
    for attempt in range(4):
        try:
            req=urllib.request.Request(url,headers={'User-Agent':UA,'Accept':'application/json'})
            with urllib.request.urlopen(req,timeout=40) as r:
                data=r.read()
            d=json.loads(data)
            if not d.get('verses'): raise ValueError('no verses')
            open(fn,'wb').write(data)
            return p, len(d['verses'])
        except Exception as e:
            if attempt==3: return p, f'ERR {e}'
            time.sleep(1.5*(attempt+1))
    return p,'ERR'
start=time.time()
with ThreadPoolExecutor(max_workers=5) as ex:
    futs=[ex.submit(fetch,p) for p in range(1,605)]
    done=0; errs=[]
    for f in as_completed(futs):
        p,res=f.result(); done+=1
        if isinstance(res,str): errs.append((p,res))
        if done%100==0: print('done',done,'errors',len(errs),'elapsed',round(time.time()-start,1),flush=True)
print('finished',done,'errors',len(errs),errs[:10],'elapsed',round(time.time()-start,1))
