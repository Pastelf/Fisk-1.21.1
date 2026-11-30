"""Troca por STUB(port) o corpo dos métodos que têm erro em /tmp/err.txt. Uso: stuberr.py 'regex de arquivo' 'motivo'
Os caminhos em /tmp/err.txt são relativos a src/main/java/com/fiskmods/heroes."""
import re, sys, subprocess, collections
import os
HERE = os.path.dirname(os.path.abspath(__file__))
base = os.path.join(HERE, '..', 'src/main/java/com/fiskmods/heroes') + '/'
fre, reason = re.compile(sys.argv[1]), sys.argv[2]
errs = collections.defaultdict(set)
for l in open('/tmp/err.txt'):
    m = re.match(r'([\w/]+\.java):(\d+):', l)
    if m and fre.search(m.group(1)): errs[m.group(1)].add(int(m.group(2)))
for p, lines in errs.items():
    src = open(base + p).read().split('\n'); meths = set()
    for ln in lines:
        for i in range(ln - 1, -1, -1):
            line = src[i]
            if line.startswith('import') or re.match(r'(public |abstract |final )*(class|enum|interface) ', line): break
            m = re.match(r'\s+(?:@\w+\s+)*(?:public |protected |private )(?:static )?(?:final )?[\w<>\[\], .?]+ (\w+)\(', line)
            if m:
                meths.add(m.group(1)); break
    if meths:
        print(p, sorted(meths))
        subprocess.run(['python3', os.path.join(HERE, 'stubbody.py'), base + p, '|'.join(sorted(meths)), reason], check=True)
