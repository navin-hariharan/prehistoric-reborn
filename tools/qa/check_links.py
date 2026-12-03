#!/usr/bin/env python3
"""Checks every link and picture in the repository's .md files: relative file links, <img>/<a> paths, raw.githubusercontent
/ github.com links into this repository's main branch (the file must exist) and #anchors (GitHub's heading slugs,
duplicates numbered -1, -2; <a id/name> anchors too). Code blocks and inline code are skipped.

usage (from anywhere):  python3 tools/qa/check_links.py      # exit code 1 if anything is broken
"""
import os,re,sys,subprocess,unicodedata,urllib.parse
root=sys.argv[1] if len(sys.argv)>1 else os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..')
root=os.path.abspath(root)
files=subprocess.run(['git','ls-files','-co','--exclude-standard','*.md'],cwd=root,capture_output=True,text=True).stdout.split()
files=[f for f in files if os.path.exists(os.path.join(root,f))]
def strip_md(t):
    t=re.sub(r'!\[([^\]]*)\]\([^)]*\)',r'\1',t)
    t=re.sub(r'\[([^\]]*)\]\([^)]*\)',r'\1',t)
    t=re.sub(r'<[^>]+>','',t)
    t=t.replace('`','')
    t=re.sub(r'(\*\*|__|\*|~~)','',t)
    return t
def slug(t):
    t=strip_md(t).strip().lower()
    out=[]
    for ch in t:
        cat=unicodedata.category(ch)
        if ch in '-_' or ch==' ': out.append('-' if ch==' ' else ch)
        elif cat[0] in 'LN' or cat=='Mn' or cat=='Pc': out.append(ch)
    return ''.join(out)
cache={}
def anchors(path):
    if path in cache: return cache[path]
    s=open(path,encoding='utf-8').read()
    s_nc=re.sub(r'^(```|~~~).*?^\1',' ',s,flags=re.S|re.M)
    seen={};res=set()
    for m in re.finditer(r'^(#{1,6})\s+(.*?)\s*#*\s*$',s_nc,flags=re.M):
        b=slug(m.group(2))
        if b in seen:
            seen[b]+=1; a=f'{b}-{seen[b]}'
        else:
            seen[b]=0; a=b
        res.add(a)
    for m in re.finditer(r'<[^>]+\s(?:id|name)=["\']([^"\']+)',s_nc): res.add(m.group(1))
    cache[path]=res; return res
broken=[];count=0
for f in files:
    p=os.path.join(root,f)
    s=open(p,encoding='utf-8').read()
    s_nc=re.sub(r'^(```|~~~).*?^\1','',s,flags=re.S|re.M)
    s_nc=re.sub(r'`[^`\n]*`','',s_nc)
    targets=[]
    for m in re.finditer(r'!?\[(?:[^\[\]]|\[[^\]]*\])*\]\(\s*<?([^)\s>]+)>?(?:\s+"[^"]*")?\s*\)',s_nc): targets.append(m.group(1))
    for m in re.finditer(r'<(?:img|a|source)\b[^>]*?\s(?:src|href|srcset)=["\']([^"\']+)["\']',s_nc,flags=re.I): targets.append(m.group(1))
    for m in re.finditer(r'^\s*\[[^\]]+\]:\s*(\S+)',s_nc,flags=re.M): targets.append(m.group(1))
    for t in targets:
        count+=1
        if re.match(r'^[a-z]+:',t,re.I):
            m=re.match(r'https://(?:raw\.githubusercontent\.com/[^/]+/[^/]+/(?:refs/heads/)?main|github\.com/[^/]+/[^/]+/(?:raw|blob|tree)/main)/([^?#]+)',t)
            if m:
                rp=urllib.parse.unquote(m.group(1))
                if not os.path.exists(os.path.join(root,rp)): broken.append((f,t,'missing (absolute github url)'))
            continue
        path,_,frag=t.partition('#')
        path=urllib.parse.unquote(path)
        tp=os.path.normpath(os.path.join(os.path.dirname(p),path)) if path else p
        if path and not os.path.exists(tp):
            broken.append((f,t,'missing file')); continue
        if frag and tp.endswith('.md') and os.path.isfile(tp):
            if urllib.parse.unquote(frag) not in anchors(tp): broken.append((f,t,'missing anchor'))
for b in broken: print('BROKEN',*b)
print(f'{len(files)} md files, {count} links, {len(broken)} broken')
sys.exit(1 if broken else 0)
