#!/usr/bin/env python3
"""Build app JSON assets and voice job files from the pipe-delimited sources.

Sources (content/):
  words.txt      id|article|word|plural|ar|en|pron|category|ex_de|ex_ar|ex_en|lesson
  verbs.txt      id|inf|ar|en|p1,p2,p3,p4,p5,p6|praet|perfekt|prep|ex_de|ex_ar|ex_en|lesson
  phrases.txt    id|de|ar|en|category|reply|reply_ar|structure|lesson
  sentences.txt  id|de|ar|en|lesson
  lessons.txt    id|title|subtitle|grammar|icon

Outputs:
  app/src/main/assets/{words,verbs,phrases,sentences,lessons}.json
  /downloads/voicejob-<NN>.tsv   (id<TAB>text, one clip per line)
  /downloads/voicejob-<NN>.json  (same, structured)
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import translit

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONTENT = os.path.join(ROOT, 'content')
ASSETS = os.path.join(ROOT, 'app', 'src', 'main', 'assets')
WORDS_PER_DAY = 25
PLAN_DAYS = 28


def rows(name):
    path = os.path.join(CONTENT, name)
    if not os.path.exists(path):
        return []
    out = []
    with open(path, encoding='utf-8') as fh:
        for line in fh:
            line = line.rstrip('\n')
            if not line.strip() or line.startswith('#'):
                continue
            out.append([c.strip() for c in line.split('|')])
    return out


def merge_goethe(words):
    path = os.path.join(CONTENT, 'goethe.tsv')
    gloss_path = os.path.join(CONTENT, 'gloss.tsv')
    if not os.path.exists(path) or not os.path.exists(gloss_path):
        return words
    gloss = {}
    for line in open(gloss_path, encoding='utf-8'):
        parts = line.rstrip('\n').split('|')
        if len(parts) == 3:
            gloss[parts[0]] = (parts[1], parts[2])
    ex_ar_path = os.path.join(CONTENT, 'ex_ar.tsv')
    ex_ar = {}
    if os.path.exists(ex_ar_path):
        for line in open(ex_ar_path, encoding='utf-8'):
            parts = line.rstrip('\n').split('|')
            if len(parts) == 2:
                ex_ar[parts[0]] = parts[1]
    known = set(w['word'].strip().lower() for w in words)
    extra = []
    for line in open(path, encoding='utf-8'):
        parts = line.rstrip('\n').split('|')
        if len(parts) < 5:
            continue
        gid, article, word, plural, ex = parts[0], parts[1], parts[2].strip(), parts[3], parts[4]
        if len(word) < 2 or word.lower() in known:
            continue
        ar, en = gloss.get(gid, ('', ''))
        if not ar:
            continue
        known.add(word.lower())
        extra.append({
            'id': gid, 'article': article, 'word': word, 'plural': plural,
            'ar': ar, 'en': en, 'pron': translit.text((article + ' ' + word).strip()),
            'category': 'كلمات جوته A1', 'ex_de': ex.split(' | ')[0], 'ex_ar': ex_ar.get(gid, ''),
            'ex_en': '', 'lesson': '', 'level': 'A1', 'plan_day': 0,
            'pron_ex': translit.text(ex.split(' | ')[0]),
        })
    merged = words + extra
    for i, w in enumerate(merged):
        w['plan_day'] = i // WORDS_PER_DAY + 1
    print('words merged: %d (own %d + goethe %d)' % (len(merged), len(words), len(extra)))
    return merged


def build_exam():
    path = os.path.join(CONTENT, 'exam.json')
    if not os.path.exists(path):
        return {}
    exam = json.load(open(path, encoding='utf-8'))
    reading_titles = {1: 'الجزء ١: رسائل قصيرة', 2: 'الجزء ٢: إعلانات ولافتات',
                      3: 'الجزء ٣: لافتات، صح ولا غلط'}
    for item in exam.get('reading', []):
        rp = int(item.get('part', 1))
        item['part'] = rp
        item['partTitle'] = reading_titles.get(rp, '')
    part_titles = {1: 'الجزء ١: جُمل قصيرة', 2: 'الجزء ٢: رسائل صوتية',
                   3: 'الجزء ٣: إعلانات، صح ولا غلط'}
    for n, item in enumerate(exam.get('listening', []), start=1):
        item['audio'] = 'ex_l%d' % n
        item['pron'] = translit.text(item['de'])
        part = int(item.get('part', 1))
        item['part'] = part
        item['partTitle'] = part_titles.get(part, '')
    speaking_titles = {1: 'الجزء ١: عرّف نفسك', 2: 'الجزء ٢: اسأل وأجاوب',
                       3: 'الجزء ٣: طلبات'}
    for n, item in enumerate(exam.get('speaking', []), start=1):
        if not item.get('audio'):
            item['audio'] = 'ex_s%d' % n
        sp_part = int(item.get('part', 1))
        item['part'] = sp_part
        item['partTitle'] = speaking_titles.get(sp_part, '')
    with open(os.path.join(ASSETS, 'exam.json'), 'w', encoding='utf-8') as fh:
        json.dump(exam, fh, ensure_ascii=False, separators=(',', ':'))
    return exam


def exam_clips(exam):
    out = []
    for item in exam.get('listening', []):
        out.append((item['audio'], item['de']))
    for item in exam.get('speaking', []):
        out.append((item['audio'], item['model']))
    return out


def lesson_word_map():
    path = os.path.join(CONTENT, 'lesson_words.txt')
    out = {}
    if not os.path.exists(path):
        return out
    for line in open(path, encoding='utf-8'):
        line = line.strip()
        if not line or '|' not in line:
            continue
        lid, ids = line.split('|', 1)
        out[lid] = [i.strip() for i in ids.split(',') if i.strip()]
    return out


def build_course():
    path = os.path.join(CONTENT, 'lessons_full.json')
    if not os.path.exists(path):
        return []
    lessons = json.load(open(path, encoding='utf-8'))
    out = []
    for lesson in lessons:
        lid = lesson['id']
        examples = []
        for n, ex in enumerate(lesson.get('examples', []), start=1):
            examples.append({
                'de': ex['de'], 'ar': ex.get('ar', ''),
                'pron': translit.text(ex['de']), 'audio': 'l%s_ex%d' % (lid, n),
            })
        dialogue = []
        for n, line in enumerate(lesson.get('dialogue', []), start=1):
            dialogue.append({
                'speaker': line.get('speaker', ''),
                'gender': line.get('gender', 'm'),
                'de': line['de'], 'ar': line.get('ar', ''),
                'pron': translit.text(line['de']), 'audio': 'l%s_d%d' % (lid, n),
            })
        out.append({
            'words': lesson_word_map().get(lid, []),
            'id': lid, 'day': lesson.get('day', 0),
            'title': lesson['title'], 'subtitle': lesson.get('subtitle', ''),
            'explain': lesson.get('explain', ''), 'note': lesson.get('note', ''),
            'explain_audio': 'l%s_explain' % lid,
            'grammar': lesson.get('grammar', []),
            'examples': examples, 'dialogue': dialogue,
        })
    with open(os.path.join(ASSETS, 'course.json'), 'w', encoding='utf-8') as fh:
        json.dump(out, fh, ensure_ascii=False, separators=(',', ':'))
    return out


def course_clips(course):
    german = []
    explain = []
    for lesson in course:
        if lesson['explain']:
            explain.append((lesson['explain_audio'], lesson['explain']))
        for ex in lesson['examples']:
            german.append((ex['audio'], ex['de']))
        for line in lesson['dialogue']:
            german.append((line['audio'], line['de']))
    return german, explain


def build_reading():
    items = []
    letters = 0
    rules = 0
    for r in rows('reading.txt'):
        if r[0] == 'L':
            letters += 1
            rid = 'rl%02d' % letters
            items.append({
                'id': rid, 'kind': 'letter', 'title': r[1], 'sound': r[2],
                'note': r[5], 'plan_day': 0,
                'examples': [{'de': r[3], 'pron': translit.text(r[3]), 'ar': r[4], 'audio': rid + '_x'}],
            })
        elif r[0] == 'R':
            rules += 1
            rid = 'rr%02d' % rules
            examples = []
            for n, chunk in enumerate(r[4].split(';'), start=1):
                parts = chunk.split('~')
                if len(parts) < 3:
                    continue
                examples.append({'de': parts[0], 'pron': parts[1], 'ar': parts[2],
                                 'audio': '%s_e%d' % (rid, n)})
            items.append({
                'id': rid, 'kind': 'rule', 'title': r[1], 'sound': r[2],
                'note': r[3], 'plan_day': 0, 'examples': examples,
            })
    with open(os.path.join(ASSETS, 'reading.json'), 'w', encoding='utf-8') as fh:
        json.dump(items, fh, ensure_ascii=False, separators=(',', ':'))
    return items


def reading_clips(items):
    out = []
    for it in items:
        if it['kind'] == 'letter':
            out.append((it['id'], it['title']))
        for ex in it['examples']:
            out.append((ex['audio'], ex['de']))
    return out


def pron_map():
    out = {}
    for r in rows('words.txt'):
        if len(r) >= 12 and r[6]:
            out[(r[1] + ' ' + r[2]).strip()] = r[6]
    return out


def build():
    os.makedirs(ASSETS, exist_ok=True)
    ov = pron_map()

    def pron(t):
        if not t:
            return ''
        return ov.get(t) or translit.text(t)

    lessons = []
    for r in rows('lessons.txt'):
        lessons.append({'id': r[0], 'title': r[1], 'subtitle': r[2], 'grammar': r[3], 'icon': r[4]})

    words = []
    for i, r in enumerate(rows('words.txt')):
        words.append({
            'id': r[0], 'article': r[1], 'word': r[2], 'plural': r[3],
            'ar': r[4], 'en': r[5], 'pron': r[6], 'category': r[7],
            'ex_de': r[8], 'ex_ar': r[9], 'ex_en': r[10], 'lesson': r[11],
            'level': 'A1', 'plan_day': i // WORDS_PER_DAY + 1,
            'pron_ex': pron(r[8]),
        })

    words = merge_goethe(words)

    verbs = []
    for r in rows('verbs.txt'):
        verbs.append({
            'id': r[0], 'inf': r[1], 'ar': r[2], 'en': r[3],
            'present': r[4].split(','), 'praet': r[5], 'perfekt': r[6], 'prep': r[7],
            'ex_de': r[8], 'ex_ar': r[9], 'ex_en': r[10], 'lesson': r[11], 'level': 'A1',
            'pron_inf': pron(r[1]), 'pron_present': [pron(f) for f in r[4].split(',')],
            'pron_praet': pron(r[5]), 'pron_pf': pron(r[6]), 'pron_ex': pron(r[8]),
        })

    phrases = []
    for r in rows('phrases.txt'):
        phrases.append({
            'id': r[0], 'de': r[1], 'ar': r[2], 'en': r[3], 'category': r[4],
            'reply': r[5], 'reply_ar': r[6], 'structure': r[7], 'lesson': r[8], 'level': 'A1',
            'pron': pron(r[1]), 'pron_reply': pron(r[5]),
        })

    sentences = []
    for i, r in enumerate(rows('sentences.txt')):
        sentences.append({'id': r[0], 'de': r[1], 'ar': r[2], 'en': r[3], 'lesson': r[4],
                          'level': 'A1', 'plan_day': i // 5 + 1, 'pron': pron(r[1])})

    reading = build_reading()
    course = build_course()
    exam = build_exam()
    for name, data in (('words', words), ('verbs', verbs), ('phrases', phrases),
                       ('sentences', sentences), ('lessons', lessons), ('reading', reading)):
        with open(os.path.join(ASSETS, name + '.json'), 'w', encoding='utf-8') as fh:
            json.dump(data, fh, ensure_ascii=False, separators=(',', ':'))

    return words, verbs, phrases, sentences


def clips(words, verbs, phrases, sentences):
    out = []
    for w in words:
        full = (w['article'] + ' ' + w['word']).strip() if w['article'] else w['word']
        out.append((w['id'], full))
        if w['ex_de']:
            out.append((w['id'] + '_x', w['ex_de']))
    for v in verbs:
        out.append((v['id'] + '_inf', v['inf']))
        for n, form in enumerate(v['present'], start=1):
            out.append(('%s_p%d' % (v['id'], n), form))
        out.append((v['id'] + '_prt', v['praet']))
        out.append((v['id'] + '_pf', v['perfekt']))
        if v['ex_de']:
            out.append((v['id'] + '_ex', v['ex_de']))
    for p in phrases:
        out.append((p['id'], p['de']))
    for s in sentences:
        out.append((s['id'], s['de']))
    return out


def write_review(words, verbs, phrases, sentences, number):
    rows_out = []
    for w in words:
        rows_out.append((w['id'], w['article'] + ' ' + w['word'] if w['article'] else w['word'], w['pron']))
        if w['ex_de']:
            rows_out.append((w['id'] + '_x', w['ex_de'], w['pron_ex']))
    for v in verbs:
        rows_out.append((v['id'] + '_inf', v['inf'], v['pron_inf']))
        for n, form in enumerate(v['present'], start=1):
            rows_out.append(('%s_p%d' % (v['id'], n), form, v['pron_present'][n - 1]))
        rows_out.append((v['id'] + '_prt', v['praet'], v['pron_praet']))
        rows_out.append((v['id'] + '_pf', v['perfekt'], v['pron_pf']))
        if v['ex_de']:
            rows_out.append((v['id'] + '_ex', v['ex_de'], v['pron_ex']))
    for p in phrases:
        rows_out.append((p['id'], p['de'], p['pron']))
    for s in sentences:
        rows_out.append((s['id'], s['de'], s['pron']))
    path = '/downloads/pron-review-%02d.tsv' % number
    with open(path, 'w', encoding='utf-8') as fh:
        fh.write('# id\tGerman\tArabic proposal - correct any line, delete none\n')
        for i, g, pr in rows_out:
            fh.write('%s\t%s\t%s\n' % (i, g, pr))
    print('pron review: %d lines -> %s' % (len(rows_out), path))


def write_job(number, items, label):
    tsv = '/downloads/voicejob-%02d.tsv' % number
    js = '/downloads/voicejob-%02d.json' % number
    os.makedirs('/downloads', exist_ok=True)
    with open(tsv, 'w', encoding='utf-8') as fh:
        fh.write('# %s\n' % label)
        for cid, text in items:
            fh.write('%s\t%s\n' % (cid, text))
    with open(js, 'w', encoding='utf-8') as fh:
        json.dump([{'id': c, 'text': t} for c, t in items], fh, ensure_ascii=False, indent=1)
    digits = [c for c, t in items if any(ch.isdigit() for ch in t)]
    print('job %02d: %d clips -> %s' % (number, len(items), tsv))
    if digits:
        print('  WARNING clips containing digits: %s' % ', '.join(digits[:10]))


if __name__ == '__main__':
    number = int(sys.argv[1]) if len(sys.argv) > 1 else 1
    label = sys.argv[2] if len(sys.argv) > 2 else 'German A1 app - voice job'
    words, verbs, phrases, sentences = build()
    print('words %d | verbs %d | phrases %d | sentences %d | lessons %d | reading %d'
          % (len(words), len(verbs), len(phrases), len(sentences),
             len(rows('lessons.txt')), len(rows('reading.txt'))))
    items = clips(words, verbs, phrases, sentences)
    german_extra, explain = course_clips(build_course())
    german_extra += exam_clips(build_exam())
    write_job(number, items + reading_clips(build_reading()) + german_extra, label)
    if explain:
        write_job(90, explain, 'Lesson explanations (Arabic) - German A1 course')
    write_review(words, verbs, phrases, sentences, number)
