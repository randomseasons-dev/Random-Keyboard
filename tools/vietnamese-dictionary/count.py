import sys,gzip,pickle,re,unicodedata as U
from collections import Counter
from functools import lru_cache
from words import modern
mode,part,out=sys.argv[1],int(sys.argv[2]),sys.argv[3]
TOK=re.compile(r"[^\W\d_]+|[^\w\s]|\d+")
mod=lru_cache(200000)(modern)
uni=Counter();bi=Counter();low=Counter()
if mode=='subs': it=(l for i,l in enumerate(gzip.open('subs.gz','rt',encoding='utf-8')) if i%4==part)
else: it=(l.split('\t',1)[1] for i,l in enumerate(open(sys.argv[4],encoding='utf-8')) if i%2==part)
for l in it:
    l=U.normalize('NFC',l.strip()); prev=None
    if l.isupper(): continue
    for t in TOK.findall(l):
        if not t[0].isalpha(): prev=None; continue
        w=mod(t.lower()); uni[w]+=1
        if t.islower(): low[w]+=1
        if prev: bi[prev,w]+=1
        prev=w
bi=Counter({k:c for k,c in bi.items() if c>1})
pickle.dump((uni,low,bi),open(out,'wb')); print(out,sum(uni.values()),len(uni),len(bi))
