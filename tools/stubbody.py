"""Troca o corpo de métodos por um STUB(port), mantendo a assinatura. Uso:
stubbody.py arquivo 'nome1|nome2' 'motivo'
Métodos void ficam vazios; boolean devolvem false; outros devolvem null. Imports sem uso são apagados."""
import re, sys
path, names, reason = sys.argv[1], re.compile(sys.argv[2]), sys.argv[3]
s = open(path, encoding='utf-8').read()
def match_brace(s, i):
    depth = 0; j = i
    while j < len(s):
        c = s[j]
        if c in '"\'':
            q = c; j += 1
            while s[j] != q:
                if s[j] == '\\': j += 1
                j += 1
        elif s.startswith('//', j): j = s.index('\n', j)
        elif c == '{': depth += 1
        elif c == '}':
            depth -= 1
            if depth == 0: return j
        j += 1
pat = re.compile(r'^(\s*)(?:public |protected |private )?(?:static )?(?:final )?([\w<>\[\], .]+?) (\w+)\(([^)]*)\)\s*\{', re.M)
pos = 0
while True:
    m = pat.search(s, pos)
    if not m: break
    # só métodos da classe de fora (indentação de 3 espaços); as classes internas (Null, Empty) ficam como estão
    if not names.fullmatch(m.group(3)) or m.group(2).strip() in ('new', 'return', 'else') or m.group(1).split('\n')[-1] != '   ':
        pos = m.end(); continue
    b = m.end() - 1; e = match_brace(s, b)
    ind = m.group(1).lstrip('\n')
    ret = m.group(2).split()[-1]
    body = '\n' + ind + '   // STUB(port): ' + reason + '\n'
    if ret == 'boolean': body += ind + '   return false;\n'
    elif ret in ('int', 'long', 'short', 'byte', 'char'): body += ind + '   return 0;\n'
    elif ret in ('float', 'double'): body += ind + '   return 0.0' + ('F' if ret == 'float' else '') + ';\n'
    elif ret != 'void': body += ind + '   return null;\n'
    s = s[:b + 1] + body + ind + s[e:]
    pos = b + len(body) + 2
# imports sem uso
lines = s.split('\n'); code = '\n'.join(l for l in lines if not l.startswith('import '))
code_nc = re.sub(r'//.*', '', code)
out = []
for l in lines:
    m = re.match(r'import (?:static )?[\w.]+\.(\w+);', l)
    if m and m.group(1) != '*' and not re.search(r'\b' + m.group(1) + r'\b', code_nc):
        continue
    out.append(l)
open(path, 'w', encoding='utf-8').write('\n'.join(out))
