import json, collections, re, os
from fontTools.ttLib import TTFont

chapters = json.load(open('chapters_ar.json', encoding='utf-8'))['chapters']
align = json.load(open('align.json', encoding='utf-8'))
surahs = []
for c in chapters:
    surahs.append({
        'n': c['id'],
        'name': c['name_arabic'],
        'ayahs': c['verses_count'],
        'startPage': None,
        'revelation': 'مكية' if c['revelation_place'] == 'makkah' else 'مدنية',
        'bismillah': bool(c['bismillah_pre']),
    })

pages = []
all_verses = []
for p in range(1, 605):
    verses = json.load(open(f'pages_fixed/{p:03d}.json', encoding='utf-8'))['verses']
    verses.sort(key=lambda v: tuple(map(int, v['verse_key'].split(':'))))
    lines = {}
    used = set()
    for v in verses:
        s, a = map(int, v['verse_key'].split(':'))
        all_verses.append((s, a, p))
        for w in v['words']:
            ln = w['line_number']
            used.add(ln)
            lines.setdefault(ln, []).append({
                'c': w['code_v2'],
                'v': v['verse_key'],
                'e': 1 if w['char_type_name'] == 'end' else 0,
            })
    # surah starts on this page
    starts = []
    for v in verses:
        s, a = map(int, v['verse_key'].split(':'))
        if a == 1:
            starts.append((s, min(w['line_number'] for w in v['words'])))
    header_lines = {}
    top_header = 0
    for s, fl in starts:
        ch = chapters[s - 1]
        if ch['bismillah_pre']:
            bl = fl - 1
            hl = fl - 2
            assert bl >= 1, (p, s, fl)
            header_lines[bl] = {'l': bl, 'k': 'b', 's': s, 'c': True}
            if hl < 1:
                top_header = s
            else:
                header_lines[hl] = {'l': hl, 'k': 'h', 's': s, 'c': True}
        else:
            hl = fl - 1
            if hl < 1:
                top_header = s
            else:
                header_lines[hl] = {'l': hl, 'k': 'h', 's': s, 'c': True}
    out_lines = []
    for ln in sorted(set(lines) | set(header_lines)):
        if ln in header_lines:
            out_lines.append(header_lines[ln])
        else:
            words = [[w['c'], w['v'], w['e']] for w in lines[ln]]
            cflag = align[str(p)].get(str(ln))
            if cflag is None:
                cflag = False
            out_lines.append({'l': ln, 'k': 'a', 'c': bool(cflag), 'w': words})
    # metadata
    first = verses[0]; last = verses[-1]
    fs, fa = map(int, first['verse_key'].split(':'))
    ls, la = map(int, last['verse_key'].split(':'))
    rubs = sorted({v['rub_el_hizb_number'] for v in verses})
    hizbs = sorted({v['hizb_number'] for v in verses})
    juzs = sorted({v['juz_number'] for v in verses})
    pages.append({
        'n': p,
        'juz': min(juzs), 'juzEnd': max(juzs),
        'hizb': min(hizbs), 'hizbEnd': max(hizbs),
        'rub': min(rubs), 'rubEnd': max(rubs),
        'surah': fs, 'surahName': chapters[fs - 1]['name_arabic'], 'ayah': fa,
        'surahEnd': ls, 'ayahEnd': la,
        'topHeader': top_header,
        'verses': [v['verse_key'] for v in verses],
        'lines': out_lines,
    })

# surah start pages
for s in surahs:
    sp = next(p for (ss, a, p) in all_verses if ss == s['n'])
    s['startPage'] = sp

# juz/hizb/rub starts
juz_map = {}; hizb_map = {}; rub_map = {}
for (s, a, p) in sorted(all_verses):
    # find verse object in pages_fixed
    # use chapter metadata to get juz/hizb/rub from precomputed maps below
    pass

# Build verse metadata from pages_fixed (has juz/hizb/rub fields)
vmeta = {}
for p in range(1, 605):
    for v in json.load(open(f'pages_fixed/{p:03d}.json', encoding='utf-8'))['verses']:
        vmeta[v['verse_key']] = (v['juz_number'], v['hizb_number'], v['rub_el_hizb_number'], p)

for (s, a, p) in sorted(all_verses):
    key = f'{s}:{a}'
    j, h, r, vp = vmeta[key]
    if j not in juz_map:
        juz_map[j] = {'n': j, 'page': vp, 'surah': s, 'ayah': a, 'surahName': chapters[s - 1]['name_arabic']}
    if h not in hizb_map:
        hizb_map[h] = {'n': h, 'page': vp, 'surah': s, 'ayah': a, 'surahName': chapters[s - 1]['name_arabic'], 'juz': j}
    if r not in rub_map:
        rub_map[r] = {'n': r, 'page': vp, 'surah': s, 'ayah': a, 'surahName': chapters[s - 1]['name_arabic'], 'hizb': h, 'juz': j}

assert sorted(juz_map) == list(range(1, 31)), sorted(juz_map)
assert sorted(hizb_map) == list(range(1, 61)), sorted(hizb_map)
assert sorted(rub_map) == list(range(1, 241)), sorted(rub_map)
for n in range(1, 241):
    r = rub_map[n]
    assert r['hizb'] == (n - 1) // 4 + 1, (n, r)
    assert r['juz'] == (n - 1) // 8 + 1, (n, r)

data = {
    'meta': {
        'title': 'مصحف المدينة النبوية — رواية حفص عن عاصم',
        'riwaya': 'حفص عن عاصم',
        'mushaf': 'KFGQPC V2 (1421H print)',
        'pages': 604,
        'ayahs': len(all_verses),
        'surahs': 114,
        'juz': 30,
        'hizb': 60,
        'rub': 240,
        'basmalah': 'بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ',
    },
    'surahs': surahs,
    'juz': [juz_map[i] for i in range(1, 31)],
    'hizb': [hizb_map[i] for i in range(1, 61)],
    'rub': [rub_map[i] for i in range(1, 241)],
    'pages': pages,
}

# ---------------- validation ----------------
report = {'pages': len(pages), 'ayahs': len(all_verses), 'surahs': len(surahs), 'juz': len(juz_map), 'hizb': len(hizb_map), 'rub': len(rub_map)}
missing_glyphs = []
width_stats = {'centered': [], 'justified': []}
line_count_hist = collections.Counter()
for pg in pages:
    p = pg['n']
    f = TTFont(f'fonts_v2_all/p{p}.ttf'); cmap = f.getBestCmap(); upm = f['head'].unitsPerEm
    ayah_lines = [l for l in pg['lines'] if l['k'] == 'a']
    line_count_hist[len(pg['lines'])] += 1
    for l in ayah_lines:
        total = 0.0
        for code, v, e in l['w']:
            for ch in code:
                if ch.isspace():
                    total += 0.25
                    continue
                g = cmap.get(ord(ch))
                if g is None:
                    missing_glyphs.append((p, l['l'], v, hex(ord(ch))))
                else:
                    total += f['hmtx'][g][0] / upm
        width_stats['centered' if l['c'] else 'justified'].append(total)
    # verify all verses present
    if len(pg['verses']) == 0:
        raise SystemExit(f'empty page {p}')

report['missing_glyphs'] = len(missing_glyphs)
report['missing_glyph_samples'] = missing_glyphs[:10]
report['line_count_histogram'] = dict(sorted(line_count_hist.items()))
report['centered_line_width_range'] = [round(min(width_stats['centered']), 2), round(max(width_stats['centered']), 2)]
report['justified_line_width_range'] = [round(min(width_stats['justified']), 2), round(max(width_stats['justified']), 2)]
report['centered_lines'] = len(width_stats['centered'])
report['justified_lines'] = len(width_stats['justified'])
report['surah_start_pages_first_last'] = [(surahs[0]['startPage'], surahs[-1]['startPage'])]
report['juz_pages'] = [j['page'] for j in data['juz']]
report['hizb_pages_first_last'] = [hizb_map[1]['page'], hizb_map[60]['page']]
report['rub_pages_first_last'] = [rub_map[1]['page'], rub_map[240]['page']]

os.makedirs('built', exist_ok=True)
json.dump(data, open('built/quran.json', 'w', encoding='utf-8'), ensure_ascii=False, separators=(',', ':'))
json.dump(report, open('built/validation_report.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
print('quran.json bytes', os.path.getsize('built/quran.json'))
print(json.dumps(report, ensure_ascii=False, indent=2))
