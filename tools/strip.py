"""Remove métodos de uma classe Java (nível de membro), mantendo os da lista. Uso:
strip.py arquivo 'regex de nomes a manter' [--nested-keep 'regex']  (construtores são sempre mantidos)
Métodos removidos viram uma linha // STUB(port). Imports que ficarem sem uso são apagados."""
import re, sys
path, keep = sys.argv[1], re.compile(sys.argv[2])
src = open(path, encoding='utf-8').read()

def skip_ws_comments(s, i):
    while i < len(s):
        if s.startswith('//', i): i = s.index('\n', i) + 1 if '\n' in s[i:] else len(s)
        elif s.startswith('/*', i): i = s.index('*/', i) + 2
        elif s[i].isspace(): i += 1
        else: break
    return i

def match_brace(s, i):  # s[i] == '{'
    depth = 0; j = i
    while j < len(s):
        c = s[j]
        if c == '"' or c == "'":
            q = c; j += 1
            while s[j] != q:
                if s[j] == '\\': j += 1
                j += 1
        elif s.startswith('//', j): j = s.index('\n', j)
        elif s.startswith('/*', j): j = s.index('*/', j) + 1
        elif c == '{': depth += 1
        elif c == '}':
            depth -= 1
            if depth == 0: return j
        j += 1
    raise ValueError('unbalanced')

def process_body(s, start, end, cls, indent_keep):
    """s[start:end] is the body inside braces of class cls. returns new body."""
    out = []; i = start; removed = []
    while True:
        j = skip_ws_comments(s, i)
        if j >= end: out.append(s[i:end]); break
        # find end of member: first ';' or '{' at depth 0 (ignoring parens/generics)
        k = j; paren = 0
        while k < end:
            c = s[k]
            if c == '(': paren += 1
            elif c == ')': paren -= 1
            elif c == '"':
                k += 1
                while s[k] != '"':
                    if s[k] == '\\': k += 1
                    k += 1
            elif paren == 0 and c in ';{': break
            elif paren == 0 and c == '=':
                # field with initializer: go to ';' at depth 0 (skip braces of lambdas/arrays)
                d = 0
                while k < end:
                    if s[k] in '({[': d += 1
                    elif s[k] in ')}]': d -= 1
                    elif s[k] == '"':
                        k += 1
                        while s[k] != '"':
                            if s[k] == '\\': k += 1
                            k += 1
                    elif s[k] == ';' and d == 0: break
                    k += 1
                break
            k += 1
        header = s[j:k]
        if k < end and s[k] == '{':
            close = match_brace(s, k)
            mclass = re.search(r'\b(class|interface|enum)\s+(\w+)', header)
            mname = re.search(r'(\w+)\s*\([^)]*\)\s*(throws [\w., ]+)?\s*$', header, re.S)
            if mclass and '(' not in header:
                inner = process_body(s, k + 1, close, mclass.group(2), indent_keep)
                out.append(s[i:k + 1] + inner + '}')
            elif header.strip() in ('static', ''):
                out.append(s[i:close + 1])
            elif mname:
                name = mname.group(1)
                if name == cls or keep.search(name):
                    out.append(s[i:close + 1])
                else:
                    removed.append(name)
            else:
                out.append(s[i:close + 1])
            i = close + 1
        else:
            out.append(s[i:k + 1]); i = k + 1
    body = ''.join(out)
    if removed:
        names = ', '.join(dict.fromkeys(removed))
        body = body.rstrip() + '\n\n   // STUB(port): comportamento ainda não portado: ' + names + '\n'
    return body

m = re.search(r'\b(class|interface|enum)\s+(\w+)[^{]*\{', src)
bstart = m.end(); bend = match_brace(src, m.end() - 1)
new = src[:bstart] + process_body(src, bstart, bend, m.group(2), None) + src[bend:]
# imports sem uso
lines = new.split('\n'); body = '\n'.join(l for l in lines if not l.startswith('import '))
res = []
for l in lines:
    mi = re.match(r'import (?:static )?[\w.]+\.(\w+);', l)
    if mi and not re.search(r'\b' + mi.group(1) + r'\b', body): continue
    res.append(l)
open(path, 'w', encoding='utf-8').write('\n'.join(res))
