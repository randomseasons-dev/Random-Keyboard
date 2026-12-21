import sys,re,unicodedata as U
sys.stdout.reconfigure(encoding='utf-8')
T={'\u0300','\u0301','\u0303','\u0309','\u0323'}
def split(w):
    out=[];t=''
    for c in w:
        d=U.normalize('NFD',c);k=''.join(x for x in d if x not in T);x=[y for y in d if y in T]
        if x:t+=x[0]
        out.append(U.normalize('NFC',k))
    return ''.join(out),t
def modern(w):
    b,t=split(w)
    if len(t)==1:
        m=re.fullmatch(r'(.*?)(oa|oe|uy)',b)
        if m and not(m.group(1)=='q'): 
            i=len(b)-1; return b[:i]+U.normalize('NFC',b[i]+t)
    return U.normalize('NFC',w)
ON='b|ch|c|d|đ|gh|gi|g|h|kh|k|l|m|ngh|ng|nh|n|ph|p|qu|r|s|th|tr|t|v|x|'
VO='uyê|uya|uyu|iêu|yêu|oai|oao|oay|oeo|uây|uôi|ươi|ươu|ai|ao|au|âu|ay|ây|eo|êu|ia|iê|iu|oa|oă|oe|oi|ôi|ơi|ua|uâ|ưa|uê|ui|ưi|uô|uơ|ươ|ưu|uy|yê|a|ă|â|e|ê|i|o|ô|ơ|u|ư|y'
RX=re.compile(f'({ON})({VO})(ch|c|m|ng|nh|n|p|t|)')
def syll(w):
    b,t=split(w); return len(t)<=1 and RX.fullmatch(b)
