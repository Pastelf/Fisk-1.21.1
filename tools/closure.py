import sys, os
sys.argv=[sys.argv[0], '.', 'x'] + sys.argv[1:]
HERE=os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0,HERE)
SRC=os.path.join(HERE,'..','src/main/java')
import deps as D
done=set()
for dp,dn,fn in os.walk(os.path.join(SRC,'com/fiskmods')):
    for f in fn:
        if f.endswith('.java'):
            done.add(os.path.relpath(os.path.join(dp,f),SRC)[:-5].replace('/','.'))
P='com.fiskmods.heroes.'
roots=[P+r for r in sys.argv[3].split(',')]
stop={P+s for s in sys.argv[4].split(',')} if len(sys.argv)>4 else set()
seen=set(); st=list(roots)
while st:
    c=st.pop()
    if c in seen: continue
    seen.add(c)
    if c in stop or (c in done and c not in roots): continue
    if c not in D.classes: continue
    st.extend(D.deps(c))
todo=sorted(c for c in seen if (c not in done or c in roots) and c in D.classes)
tot=0
for c in todo:
    n=sum(1 for _ in open(D.classes[c]))
    tot+=n
    print(n, c.replace(P,''), '(stub)' if c in done else '')
print(len(todo), tot)
