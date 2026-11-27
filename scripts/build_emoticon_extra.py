"""Build Share's bundled emoticon pack from the official Weibo app's downloaded packs.

usage: python -I scripts/build_emoticon_extra.py <pulled emotion dir> <out dir> [size]

The bundled copy lives in decoded/share_full/assets/emoticon_extra/ (generated 2026-11-27 from
126 packs on the user's phone, version 3c229034ebfc).

<pulled emotion dir> is a copy of the phone folder
/storage/emulated/0/Android/data/com.sina.weibo/files/sina/weibo/storage/photoalbum_emotion/emotion
(one sub-folder per pack, each with emotionPack/info.json and images).

Writes <out dir>/index.json and <out dir>/eNNNN.webp. Phrases Share already ships
(the const-string "[...]" entries in decoded/share_full/smali/Cx.smali) are skipped, so the
built-in look stays as it is. Only chs/cht phrases are kept; animated GIFs become their
first frame. Needs cwebp (Calibre's copy) and ffmpeg for GIF frames.
"""
import glob
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile

CWEBP = r"C:\Program Files\Calibre2\app\bin\cwebp-calibre.exe"
FFMPEG = r"F:\Application\FormatFactory\ffmpeg.exe"
PROJECT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BS = chr(92)


def builtin_phrases():
    cx = open(os.path.join(PROJECT, 'decoded/share_full/smali/Cx.smali'), encoding='utf-8').read()
    raw = re.findall(r'const-string(?:/jumbo)? v\d+, "(\[[^"]+\])"', cx)
    return {re.sub(BS + BS + r'u([0-9a-fA-F]{4})', lambda m: chr(int(m.group(1), 16)), r) for r in raw}


def main():
    src, out = sys.argv[1], sys.argv[2]
    size = int(sys.argv[3]) if len(sys.argv) > 3 else 72
    skip = builtin_phrases()
    if os.path.isdir(out):
        shutil.rmtree(out)
    os.makedirs(out)
    items, files, packs = {}, {}, []
    tmp = tempfile.mkdtemp()
    for info in sorted(glob.glob(os.path.join(src, '*', 'emotionPack', 'info.json'))):
        pack = json.load(open(info, encoding='utf-8'))
        packs.append(pack.get('id'))
        for e in pack.get('emoticons', []):
            img = e.get('png') or e.get('gif')
            path = os.path.join(os.path.dirname(info), img) if img else None
            if not path or not os.path.exists(path):
                continue
            phrases = [p for p in (e.get('chs'), e.get('cht')) if p and p.startswith('[') and p not in skip and p not in items]
            if not phrases:
                continue
            if path not in files:
                name = 'e%04d.webp' % len(files)
                frame = path
                if path.lower().endswith('.gif') or open(path, 'rb').read(3) == b'GIF':
                    frame = os.path.join(tmp, name + '.png')
                    subprocess.run([FFMPEG, '-v', 'error', '-y', '-i', path, '-frames:v', '1', frame], check=True)
                subprocess.run([CWEBP, '-quiet', '-q', '85', '-alpha_q', '90', '-resize', str(size), str(size),
                                frame, '-o', os.path.join(out, name)], check=True)
                files[path] = name
            for p in phrases:
                items[p] = files[path]
    digest = hashlib.sha1(json.dumps(items, ensure_ascii=False, sort_keys=True).encode('utf-8')).hexdigest()[:12]
    index = {'version': digest, 'size': size, 'source': 'com.sina.weibo photoalbum_emotion', 'packs': len(packs),
             'items': dict(sorted(items.items()))}
    json.dump(index, open(os.path.join(out, 'index.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=0)
    total = sum(os.path.getsize(os.path.join(out, f)) for f in os.listdir(out))
    shutil.rmtree(tmp, ignore_errors=True)
    print('packs %d phrases %d images %d bytes %d version %s' % (len(packs), len(items), len(files), total, digest))


if __name__ == '__main__':
    main()
