import pickle,math,time,unicodedata as U
from collections import Counter,defaultdict
from words import *
uni=Counter();low=Counter();bi=Counter()
for f,k in (('n0',2),('n1',2),('s0',1),('s1',1),('s2',1),('s3',1)):
    u,l,b=pickle.load(open(f+'.pkl','rb'))
    for a,x in ((uni,u),(low,l),(bi,b)):
        for w,c in x.items(): a[w]+=c*k
def bare(w): return ''.join(c for c in U.normalize('NFD',w.replace('đ','d')) if not U.combining(c))
fam=Counter()
for w,c in uni.items(): fam[bare(w)]=max(fam[bare(w)],c)
OFF=set('địt lồn cặc đụ đéo đĩ điếm'.split())
V={}
for w,c in uni.items():
    s=bool(syll(w))
    if s and re.search('(c|ch|p|t)$',w) and split(w)[1] not in ('\u0301','\u0323'): s=False   # needs sắc or nặng
    if w in ('ng','th','nh','kh','ph','tr','qu'): continue
    if bare(w)==w and fam[w]>0 and c<fam[w]*0.03: continue      # typed without accents
    if s and c>=25: V[w]=c
    elif not s and c>=400 and low[w]>=0.7*c and 2<=len(w)<=14 and w.isascii(): V[w]=c
tot=sum(uni.values()); L=math.log(1.15)
f=lambda p:max(1,min(250,int(round(255+math.log(p)/L))))
F={w:f(c/tot) for w,c in V.items()}
nx=defaultdict(list)
for (a,b),c in bi.items():
    if a in V and b in V and c>=10:
        q=f(c/uni[a])
        if q>F[b]+1: nx[a].append((c,b,q))
n=0
with open('main_vi.combined','w',encoding='utf-8',newline='\n') as o:
    o.write(f'dictionary=main:vi,locale=vi,description=Vietnamese,date={int(time.time())},version=1\n')
    for w in sorted(V,key=lambda w:-V[w]):
        o.write(f' word={w},f={F[w]}'+(',possibly_offensive=true' if w in OFF else '')+'\n')
        for c,b,q in sorted(nx[w],reverse=True)[:40]: o.write(f'  bigram={b},f={q}\n'); n+=1
print('total',tot,'words',len(V),'syllables',sum(1 for w in V if syll(w)),'pairs',n)
print('freq range',min(F.values()),max(F.values()))
print('foreign',[w for w in V if not syll(w)][:70])
for w in 'xin cảm không việt hà tôi buổi hoà'.split(): print(w,F.get(w),[b for c,b,q in sorted(nx[w],reverse=True)[:8]])
print([w for w in ('hòa','thúy','khong','toi','duoc','đươc') if w in V])
