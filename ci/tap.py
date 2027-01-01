import re
import subprocess
import sys
import xml.etree.ElementTree as ET


def dump():
    subprocess.run(['adb', 'shell', 'uiautomator', 'dump', '/sdcard/ui.xml'],
                   check=True, capture_output=True)
    xml = subprocess.run(['adb', 'shell', 'cat', '/sdcard/ui.xml'],
                         capture_output=True, text=True).stdout
    start = xml.find('<?xml')
    return ET.fromstring(xml[start:])


def find(root, needle):
    for node in root.iter('node'):
        label = (node.get('text') or '') + ' ' + (node.get('content-desc') or '')
        if needle in label:
            nums = re.findall(r'-?\d+', node.get('bounds') or '')
            if len(nums) >= 4:
                x1, y1, x2, y2 = map(int, nums[:4])
                return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def main():
    cmd = sys.argv[1]
    root = dump()
    if cmd == 'tap':
        pos = find(root, sys.argv[2])
        if pos is None:
            print('NOT FOUND:', sys.argv[2])
            for node in root.iter('node'):
                t = node.get('text')
                if t:
                    print('  text:', t)
            sys.exit(1)
        subprocess.run(['adb', 'shell', 'input', 'tap', str(pos[0]), str(pos[1])], check=True)
        print('tapped', sys.argv[2], pos)
    elif cmd == 'tap-option':
        w, h = 1080, 1920
        subprocess.run(['adb', 'shell', 'wm', 'size'], capture_output=True)
        size = subprocess.run(['adb', 'shell', 'wm', 'size'], capture_output=True, text=True).stdout
        try:
            dims = size.strip().split()[-1]
            w, h = [int(x) for x in dims.split('x')]
        except Exception:
            pass
        best = None
        for node in root.iter('node'):
            if node.get('clickable') != 'true':
                continue
            nums = re.findall(r'-?\d+', node.get('bounds') or '')
            if len(nums) < 4:
                continue
            x1, y1, x2, y2 = map(int, nums[:4])
            bw, bh = x2 - x1, y2 - y1
            if bw < w * 0.5 or bh < 40 or bh > 260:
                continue
            if y1 < h * 0.35:
                continue
            if best is None or y1 < best[1]:
                best = (y1, y1, (x1 + x2) // 2, (y1 + y2) // 2)
        if best is None:
            print('no option found')
            sys.exit(1)
        subprocess.run(['adb', 'shell', 'input', 'tap', str(best[2]), str(best[3])], check=True)
        print('tapped option at', best[2], best[3])
    elif cmd == 'tap-edit':
        best = None
        for node in root.iter('node'):
            cls = node.get('class') or ''
            if 'EditText' not in cls:
                continue
            nums = re.findall(r'-?\d+', node.get('bounds') or '')
            if len(nums) < 4:
                continue
            x1, y1, x2, y2 = map(int, nums[:4])
            if best is None or y1 < best[0]:
                best = (y1, (x1 + x2) // 2, (y1 + y2) // 2)
        if best is None:
            print('no edit field found')
            sys.exit(1)
        subprocess.run(['adb', 'shell', 'input', 'tap', str(best[1]), str(best[2])], check=True)
        print('tapped edit field at', best[1], best[2])
    elif cmd == 'texts':
        for node in root.iter('node'):
            t = node.get('text')
            if t:
                print(t)


main()
