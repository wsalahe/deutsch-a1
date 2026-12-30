# -*- coding: utf-8 -*-
"""German to Arabic-letter transliteration, readable Egyptian style.

A first pass only: the parent reviews every line before it ships.
"""

LETTERS = {
    'a': 'ا', 'b': 'ب', 'c': 'ك', 'd': 'د', 'e': 'ي', 'f': 'ف', 'g': 'غ',
    'h': 'ه', 'i': 'ي', 'j': 'ي', 'k': 'ك', 'l': 'ل', 'm': 'م', 'n': 'ن',
    'o': 'و', 'p': 'ب', 'q': 'ك', 'r': 'ر', 's': 'س', 't': 'ت', 'u': 'و',
    'v': 'ف', 'w': 'ف', 'x': 'كس', 'y': 'ي', 'z': 'تس', 'ä': 'ي', 'ö': 'و',
    'ü': 'و',
}
VOWELS = 'aeiouäöü'


def word(w):
    lw = w.lower()
    n = len(lw)
    out = []
    i = 0
    initial = {'e': 'إ', 'i': 'إ', 'a': 'أ', 'o': 'أو', 'u': 'أو', 'ä': 'إ', 'ö': 'أو', 'ü': 'أو'}
    while i < n:
        if i == 0 and lw[0] in initial:
            out.append(initial[lw[0]]); i += 1; continue
        if i + 1 < n and lw[i] == lw[i + 1] and lw[i] in 'nmltpfgdbkrsz':
            out.append(LETTERS.get(lw[i], '')); i += 2; continue
        if lw.startswith('ss', i):
            out.append('س'); i += 2; continue
        if i == 0 and lw.startswith('tsch', i):
            out.append('تش'); i += 4; continue
        if i == 0 and lw.startswith('sch', i):
            out.append('ش'); i += 3; continue
        if i == 0 and lw.startswith('sp', i):
            out.append('شپ'); i += 2; continue
        if i == 0 and lw.startswith('st', i):
            out.append('شت'); i += 2; continue
        if lw.startswith('tsch', i):
            out.append('تش'); i += 4; continue
        if lw.startswith('sch', i):
            out.append('ش'); i += 3; continue
        if lw.startswith('ch', i):
            prev = lw[i - 1] if i > 0 else ''
            out.append('ش' if prev in 'ie' else 'خ'); i += 2; continue
        if lw.startswith('ck', i):
            out.append('ك'); i += 2; continue
        if lw.startswith('ph', i):
            out.append('ف'); i += 2; continue
        if lw.startswith('th', i):
            out.append('ت'); i += 2; continue
        if lw.startswith('qu', i):
            out.append('كف'); i += 2; continue
        if lw.startswith('ei', i) or lw.startswith('ai', i):
            out.append('اي'); i += 2; continue
        if lw.startswith('eu', i) or lw.startswith('äu', i):
            out.append('وي'); i += 2; continue
        if lw.startswith('ie', i):
            out.append('ي'); i += 2; continue
        if lw.startswith('au', i):
            out.append('او'); i += 2; continue
        if lw.startswith('ß', i):
            out.append('س'); i += 1; continue
        if i == n - 2 and lw[i:] == 'er' and n > 3:
            out.append('ر'); i += 2; continue
        if i == n - 2 and lw[i:] == 'en':
            out.append('ن'); i += 2; continue
        c = lw[i]
        if i == n - 1 and c == 'e' and n > 2:
            out.append('ه'); i += 1; continue
        if c == 'h':
            if i > 0 and lw[i - 1] in VOWELS:
                i += 1; continue
            out.append('ه'); i += 1; continue
        if c == 's':
            out.append('ز' if (i + 1 < n and lw[i + 1] in VOWELS) else 'س'); i += 1; continue
        if i == 0 and c == 's' and i + 1 < n and lw[i + 1] in VOWELS:
            out.append('ز'); i += 1; continue
        if c in LETTERS:
            out.append(LETTERS[c]); i += 1; continue
        i += 1
    return ''.join(out)


def text(s):
    out = []
    token = ''
    for ch in s:
        if ch.isalpha() or ch == 'ß':
            token += ch
        else:
            if token:
                out.append(word(token)); token = ''
            if ch in ',;:':
                out.append('،')
            elif ch == '?':
                out.append('؟')
            elif ch == '.':
                out.append('.')
            elif ch == '!':
                out.append('!')
            out.append(' ')
    if token:
        out.append(word(token))
    return ' '.join(''.join(out).split())
