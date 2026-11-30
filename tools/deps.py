import os, re, sys, collections
ROOT = sys.argv[1]
classes = {}
for dp, dn, fn in os.walk(os.path.join(ROOT, 'com/fiskmods')):
    for f in fn:
        if f.endswith('.java'):
            p = os.path.join(dp, f)
            fq = os.path.relpath(p, ROOT)[:-5].replace('/', '.')
            classes[fq] = p
bypkg = collections.defaultdict(set)
for fq in classes:
    pkg, _, s = fq.rpartition('.')
    bypkg[pkg].add(s)
imp_re = re.compile(r'^import (?:static )?(com\.fiskmods\.[\w.]+);', re.M)
tok_re = re.compile(r'\b[A-Z]\w*\b')
cache = {}
def deps(fq):
    if fq in cache: return cache[fq]
    src = open(classes[fq], encoding='utf-8', errors='replace').read()
    out = set()
    for m in imp_re.findall(src):
        # resolve to class (strip member for static / inner)
        parts = m.split('.')
        for i in range(len(parts), 0, -1):
            c = '.'.join(parts[:i])
            if c in classes:
                out.add(c); break
    pkg = fq.rpartition('.')[0]
    body = re.sub(r'^import .*$', '', src, flags=re.M)
    toks = set(tok_re.findall(body))
    for s in bypkg[pkg] & toks:
        c = pkg + '.' + s
        if c != fq: out.add(c)
    cache[fq] = out
    return out
def closure(roots, stop=()):
    seen = set(); st = list(roots)
    while st:
        c = st.pop()
        if c in seen: continue
        seen.add(c)
        if any(c.startswith(s) for s in stop) and c not in roots: continue
        st.extend(deps(c))
    return seen
if __name__ == '__main__':
    mode = sys.argv[2]
    if mode == 'deps':
        for d in sorted(deps(sys.argv[3])): print(d)
    elif mode == 'closure':
        roots = sys.argv[3].split(',')
        stop = sys.argv[4].split(',') if len(sys.argv) > 4 else ()
        cl = closure(roots, stop)
        print(len(cl))
        cnt = collections.Counter(c.rsplit('.',1)[0] for c in cl)
        for k,v in cnt.most_common(60): print(v, k)
