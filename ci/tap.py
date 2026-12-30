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
    elif cmd == 'texts':
        for node in root.iter('node'):
            t = node.get('text')
            if t:
                print(t)


main()
