import re, subprocess, sys, time, xml.etree.ElementTree as ET

def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"], capture_output=True)
    xml = subprocess.run(["adb", "shell", "cat", "/sdcard/ui.xml"], capture_output=True, text=True).stdout
    return xml

def nodes(xml):
    out = []
    for m in re.finditer(r'<node[^>]*>', xml):
        tag = m.group(0)
        def attr(k):
            mm = re.search(k + r'="([^"]*)"', tag)
            return mm.group(1) if mm else ""
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        if not b: continue
        out.append({"text": attr("text"), "desc": attr("content-desc"), "cls": attr("class"),
                    "clickable": attr("clickable"), "x1": int(b.group(1)), "y1": int(b.group(2)),
                    "x2": int(b.group(3)), "y2": int(b.group(4))})
    return out

def texts(xml):
    seen = []
    for n in nodes(xml):
        for v in (n["text"], n["desc"]):
            if v and v.strip() and v.strip() not in seen:
                seen.append(v.strip())
    return seen

def find(xml, sub):
    for n in nodes(xml):
        if sub in (n["text"] or "") or sub in (n["desc"] or ""):
            return n
    return None

def tap(n):
    x, y = (n["x1"] + n["x2"]) // 2, (n["y1"] + n["y2"]) // 2
    subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)])
    print("tap %d,%d" % (x, y))

def main():
    cmd = sys.argv[1]
    if cmd == "texts":
        for t in texts(dump()): print("TEXT:", t)
    elif cmd == "tap":
        n = find(dump(), sys.argv[2])
        if n: tap(n); print("TAPPED:", sys.argv[2])
        else: print("NOT FOUND:", sys.argv[2]); sys.exit(2)
    elif cmd == "count":
        print(sum(1 for n in nodes(dump()) if sys.argv[2] in (n["text"] or "")))
    elif cmd == "has":
        n = find(dump(), sys.argv[2])
        print("HAS:" if n else "MISSING:", sys.argv[2])
        sys.exit(0 if n else 1)
    elif cmd == "wait":
        sub, secs = sys.argv[2], int(sys.argv[3])
        end = time.time() + secs
        while time.time() < end:
            n = find(dump(), sub)
            if n: print("APPEARED:", sub); sys.exit(0)
            time.sleep(3)
        print("TIMEOUT:", sub); sys.exit(3)

main()
