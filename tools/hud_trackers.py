#!/usr/bin/env python3
"""Draws the HUD tracker sprites: ParCool stamina gauge, Bosses'Rise dodge lamps, elytra badge.

Original pixel art in the pack's HUD theme (brass, dark walnut, mint; the same ramps as the pack's Resource Orbs
theme, whose brass and mint come from the pack logo). Writes GUI atlas sprites to
src/main/resources/assets/mintmachine_tweaks/textures/gui/sprites/hud/ (run from the repository root).
"""
import json
import math
import os

from PIL import Image


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


BR = [hx(c) for c in ['2e170a', '583014', '7e481a', '965a16', 'b87224', 'e4a234', 'fad064', 'fff0b0']]
WD = [hx(c) for c in ['150806', '26100a', '36170e', '461f12', '562816', '66321b', '783d20']]
MN = [hx(c) for c in ['0c3a2e', '1a6650', '38a27e', '66d4a6', 'aaf4d0', 'e8fff4']]
RD = [hx(c) for c in ['3a0c0c', '6e1a16', 'a42a1e', 'd8482c', 'f4825a', 'ffc2a4']]
GLASS = [hx(c) for c in ['0a1311', '0d1917', '11201d', '152925']]
CLEAR = (0, 0, 0, 0)

OUT = os.path.join('src', 'main', 'resources', 'assets', 'mintmachine_tweaks', 'textures', 'gui', 'sprites', 'hud')


def new(w, h):
    return Image.new('RGBA', (w, h), CLEAR)


def rivet(px, x, y):
    px[x, y] = BR[7]
    px[x + 1, y] = BR[5]
    px[x, y + 1] = BR[5]
    px[x + 1, y + 1] = BR[3]


def gem(px, x, y):
    """3x3 mint stud with a dark rim (5x5 without corners), centred on (x, y)."""
    for dy in range(-2, 3):
        for dx in range(-2, 3):
            if abs(dx) == 2 and abs(dy) == 2:
                continue
            if abs(dx) == 2 or abs(dy) == 2:
                px[x + dx, y + dy] = MN[0]
            else:
                px[x + dx, y + dy] = MN[[4, 3, 2][min(2, max(0, dx + dy + 1))]]
    px[x - 1, y - 1] = MN[5]


def brass_box(px, x0, y0, x1, y1):
    """Brass block with a dark outline, lit from the top left (inclusive box)."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if x in (x0, x1) or y in (y0, y1):
                px[x, y] = BR[0]
            elif y == y0 + 1 or x == x0 + 1:
                px[x, y] = BR[6]
            elif y == y1 - 1 or x == x1 - 1:
                px[x, y] = BR[3]
            else:
                px[x, y] = BR[5] if (x + y) % 5 else BR[4]


# ---------------------------------------------------------------- stamina gauge (11x50, fill 5x40 at (3,6))

GX, GY, GW, GH = 3, 6, 5, 40


def stamina_gauge():
    img = new(11, 50)
    px = img.load()
    # walnut board behind the tube
    for y in range(3, 47):
        for x in range(0, 11):
            if x in (0, 10):
                px[x, y] = WD[0]
            else:
                streak = (x * 7 + y // 3) % 9 == 0
                px[x, y] = WD[3 if streak else (5 if x == 1 else 4)]
    # glass tube: brass rails either side, dark glass inside
    for y in range(GY - 1, GY + GH + 1):
        px[GX - 1, y] = BR[5]
        px[GX + GW, y] = BR[2]
        for x in range(GX, GX + GW):
            px[x, y] = GLASS[2] if x == GX + GW - 1 else GLASS[1]
    # quarter marks on the right edge of the board
    for k in range(1, 4):
        y = GY + round(GH * k / 4)
        px[GX + GW + 1, y] = BR[6]
        px[GX + GW + 2, y] = BR[4]
    # brass caps, mint gem on top, rivet at the foot
    brass_box(px, 0, 0, 10, GY - 1)
    brass_box(px, 0, GY + GH, 10, 49)
    gem(px, 5, 2)
    rivet(px, 4, GY + GH + 2)
    return img


def stamina_glass():
    """Drawn over the fill: a shine down the left of the tube."""
    img = new(11, 50)
    px = img.load()
    for y in range(GY + 2, GY + GH - 3):
        px[GX, y] = (255, 255, 240, 70 if y % 7 else 120)
    px[GX + 1, GY + 3] = (255, 255, 245, 120)
    return img


def fill(ramp, top):
    """5x40 liquid: bright meniscus on top, lit left side, darker right side."""
    img = new(GW, GH)
    px = img.load()
    for y in range(GH):
        for x in range(GW):
            c = ramp[[3, 3, 2, 2, 1][x]]
            if y == 0:
                c = top
            elif (y + x * 3) % 11 == 0 and x < 3:
                c = ramp[4]
            px[x, y] = c
    return img


def charge():
    """Long Jump / Charge Jump build-up, drawn over the fill."""
    img = new(GW, GH)
    px = img.load()
    for y in range(GH):
        for x in range(GW):
            px[x, y] = (232, 255, 244, 150 if (x + y) % 2 == 0 else 95)
    return img


# ---------------------------------------------------------------- dodge lamps

def lamp(state):
    """9x9 brass-ringed lamp; state 'empty' or 'lit'. 'fill' is the 5x5 glass only, for a charging lamp."""
    if state == 'fill':
        img = new(5, 5)
        px = img.load()
        for y in range(5):
            for x in range(5):
                if (x in (0, 4)) and (y in (0, 4)):
                    continue
                px[x, y] = MN[2] if x + y < 4 else MN[1]
        return img
    img = new(9, 9)
    px = img.load()
    for y in range(9):
        for x in range(9):
            d = math.hypot(x - 4, y - 4)
            if d > 4.6:
                continue
            if d > 3.7:
                px[x, y] = BR[0]
            elif d > 2.7:
                px[x, y] = BR[6] if x + y < 8 else BR[3]
            elif state == 'lit':
                px[x, y] = MN[4] if x + y < 7 else (MN[3] if x + y < 9 else MN[2])
            else:
                px[x, y] = GLASS[3] if x + y < 7 else GLASS[1]
    px[3, 3] = MN[5] if state == 'lit' else GLASS[3]
    if state == 'lit':
        px[2, 3] = MN[5]
    return img


def plate():
    """27x13 walnut plate in a brass frame, for two lamps; nine-slice for more."""
    img = new(27, 13)
    px = img.load()
    for y in range(13):
        for x in range(27):
            corner = (x in (0, 26)) and (y in (0, 12))
            if corner:
                continue
            if x in (0, 26) or y in (0, 12):
                px[x, y] = BR[0]
            elif y == 1 or x == 1:
                px[x, y] = BR[6]
            elif y == 11 or x == 25:
                px[x, y] = BR[3]
            else:
                streak = (y * 5 + x // 4) % 7 == 0
                px[x, y] = WD[2] if streak else WD[3]
    return img


# ---------------------------------------------------------------- elytra badge (13x13)

WINGS = [  # two filled wings meeting at the top, a gap for the spine
    '...#.#...',
    '..##.##..',
    '.###.###.',
    '.###.###.',
    '####.####',
    '###...###',
    '##.....##',
    '#.......#',
]


def elytra(on):
    img = new(13, 13)
    px = img.load()
    for y in range(13):
        for x in range(13):
            corner = (x in (0, 12)) and (y in (0, 12))
            if corner:
                continue
            if x in (0, 12) or y in (0, 12):
                px[x, y] = BR[0]
            elif y == 1 or x == 1:
                px[x, y] = BR[6]
            elif y == 11 or x == 11:
                px[x, y] = BR[3]
            else:
                px[x, y] = WD[2] if on else WD[1]
    lit = [MN[2], MN[3], MN[4], MN[5]]
    dim = [WD[3], WD[4], WD[5], WD[6]]
    ramp = lit if on else dim
    for row, line in enumerate(WINGS):
        for col, ch in enumerate(line):
            if ch != '#':
                continue
            x, y = 2 + col, 2 + row
            outer = col in (0, 8) or line[col - 1 if col > 4 else col + 1] == '.' if 0 < col < 8 else True
            k = 2 if outer else 1
            if row >= 5 and (row + col) % 2 == 0:
                k = 0  # feather tips
            px[x, y] = ramp[k]
    px[5, 3] = ramp[3]
    px[7, 3] = ramp[3]
    return img


def main():
    os.makedirs(OUT, exist_ok=True)

    def save(name, img, meta=None):
        img.save(os.path.join(OUT, name + '.png'))
        if meta:
            with open(os.path.join(OUT, name + '.png.mcmeta'), 'w', newline='\n') as f:
                f.write(json.dumps(meta, indent=2) + '\n')

    save('stamina_gauge', stamina_gauge())
    save('stamina_glass', stamina_glass())
    save('stamina_fill', fill(MN, MN[5]))
    save('stamina_fill_exhausted', fill(RD, RD[5]))
    save('stamina_fill_inexhaustible', fill(BR[2:], BR[7]))
    save('stamina_charge', charge())
    save('dodge_plate', plate(), {'gui': {'scaling': {'type': 'nine_slice', 'width': 27, 'height': 13,
                                                      'border': {'left': 4, 'right': 4, 'top': 3, 'bottom': 3}}}})
    save('dodge_lamp_empty', lamp('empty'))
    save('dodge_lamp_lit', lamp('lit'))
    save('dodge_lamp_fill', lamp('fill'))
    save('elytra_on', elytra(True))
    save('elytra_off', elytra(False))


if __name__ == '__main__':
    main()
