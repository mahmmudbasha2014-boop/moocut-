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


def centres(left, top, right, bottom, density):
    pad = 7 * density
    gap = 7 * density
    width = right - left
    height = bottom - top
    row_h = (height - 2 * pad - 4 * gap) / 5.0
    out = {}
    for r, (labels, weights) in enumerate(ROWS):
        n = len(labels)
        unit = (width - 2 * pad - (n - 1) * gap) / sum(weights)
        y = top + pad + r * (row_h + gap) + row_h / 2.0
        x = left + pad
        for i, label in enumerate(labels):
            w = weights[i] * unit
            out[label] = (int(round(x + w / 2.0)), int(round(y)))
            x += w + gap
    return out


if __name__ == "__main__":
    if len(sys.argv) == 2 and sys.argv[1] == "list":
        print(" ".join(k for labels, _ in ROWS for k in labels))
        raise SystemExit(0)
    if len(sys.argv) == 2:
        left, top, right, bottom = [int(v) for v in sys.argv[1].split(",")]
        density = 2.75
    else:
        left, top, right, bottom = [int(v) for v in sys.argv[1].split(",")]
        density = float(sys.argv[2])
    for label, (x, y) in centres(left, top, right, bottom, density).items():
        print("%s\t%d\t%d" % (label, x, y))
