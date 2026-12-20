#!/usr/bin/env python3
"""Key centres of the keyboard, computed from the keyboard window's own frame.

The keys are drawn on a canvas, so uiautomator has no node to tap. The window frame is the
pad's real bounds on screen; from it and the density the row and column boxes follow, and the
user presses with a finger at a point, not at a node.
"""
import sys

ROWS = [
    (["١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠"], [1.0] * 10),
    (["ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"], [1.0] * 11),
    (["ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"], [1.0] * 11),
    (["ذ", "ئ", "ء", "ر", "ى", "ة", "و", "ز", "ظ", "د", "⌫"], [1.0] * 10 + [1.4]),
    (["١٢٣؟", "إيموجي", "🌐", "مسافة", "، .", "تم"], [1.35, 1.35, 1.0, 3.4, 1.0, 1.5]),
]


ROWS_EN = [
    (["1", "2", "3", "4", "5", "6", "7", "8", "9", "0"], [1.0] * 10),
    (["q", "w", "e", "r", "t", "y", "u", "i", "o", "p"], [1.0] * 10),
    (["a", "s", "d", "f", "g", "h", "j", "k", "l"], [1.0] * 9),
    (["⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"], [1.4] + [1.0] * 7 + [1.4]),
    (["?123", ",", "مسافة", ".", "تم", "🌐"], [1.35, 1.0, 4.2, 1.0, 1.9, 1.3]),
]


def centres(left, top, right, bottom, density, rows=None):
    pad_y = 7 * density   # top and bottom margin, and the gap between rows
    pad_x = 4 * density   # left and right margin
    gap_y = 7 * density
    gap_x = 4 * density   # keys sit closer together sideways so a key stays finger-sized
    width = right - left
    height = bottom - top
    row_h = (height - 2 * pad_y - 4 * gap_y) / 5.0
    out = {}
    for r, (labels, weights) in enumerate(rows or ROWS):
        n = len(labels)
        unit = (width - 2 * pad_x - (n - 1) * gap_x) / sum(weights)
        y = top + pad_y + r * (row_h + gap_y) + row_h / 2.0
        x = left + pad_x
        for i, label in enumerate(labels):
            w = weights[i] * unit
            out[label] = (int(round(x + w / 2.0)), int(round(y)))
            x += w + gap_x
    return out


def frame_from_raw(path):
    """The pad's bounds, read from a raw `screencap` dump.

    The IMM window is not reliably named in dumpsys, so the pad is found in the pixels: the
    left margin column is one flat colour for the whole pad, and the navigation bar under it
    is black.
    """
    import struct
    data = open(path, "rb").read()
    w, h, fmt = struct.unpack("<III", data[:12])
    off = 16 if len(data) == 16 + w * h * 4 else 12
    stride = w * 4

    def px(x, y):
        i = off + y * stride + x * 4
        return data[i:i + 4]

    x = 5
    bottom = None
    for y in range(h - 1, -1, -1):
        c = px(x, y)
        if c[:3] != b"\x00\x00\x00":
            bottom = y
            break
    if bottom is None:
        return None
    ref = px(x, bottom)
    top = bottom
    while top > 0 and px(x, top - 1) == ref:
        top -= 1
    if not (300 <= bottom - top <= 1400):
        return None
    return 0, top, w, bottom + 1


if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[1] == "frame":
        f = frame_from_raw(sys.argv[2])
        print("%d,%d,%d,%d" % f if f else "")
        raise SystemExit(0)
    if len(sys.argv) == 2 and sys.argv[1] == "list":
        print(" ".join(k for labels, _ in ROWS for k in labels))
        raise SystemExit(0)
    page = "ar"
    args = [a for a in sys.argv[1:]]
    if args and args[-1] in ("ar", "en"):
        page = args.pop()
    left, top, right, bottom = [int(v) for v in args[0].split(",")]
    density = float(args[1]) if len(args) > 1 else 2.75
    rows = ROWS_EN if page == "en" else ROWS
    for label, (x, y) in centres(left, top, right, bottom, density, rows).items():
        print("%s\t%d\t%d" % (label, x, y))
