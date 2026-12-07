#!/usr/bin/env python3
"""Render the Field Ledger design boards as 2x PNGs.

These are drawing-board renderings of the same tokens the app ships, made with
the real IBM Plex files from app/src/main/res/font. They exist so the restyle can
be reviewed without an Android build; they are not screenshots of the app.

    python tools/render-design-boards.py
    -> docs/design/board-library-light.png, board-library-dark.png, board-settings-light.png
"""
from PIL import Image, ImageDraw, ImageFont
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FONT_DIR = os.path.join(ROOT, "app/src/main/res/font")
OUT = os.path.join(ROOT, "docs/design")

S = 2  # device pixels per dp
W, H = 411, 891  # dp, a Pixel-class portrait frame


def f(name, weight, size):
    return ImageFont.truetype(os.path.join(FONT_DIR, f"ibm_plex_{name}_{weight}.ttf"), int(size * S))


# ---- tokens (must mirror ui/theme/Color.kt) ---------------------------------
LIGHT = dict(paper="#EFF0EA", column="#F7F8F4", shade="#E9EBE2", rule="#D8DBD0",
             strong="#BCBFB2", ink="#19211D", muted="#5B655E", green="#1F6B57",
             greenwash="#DDE9E1", greenink="#143D31", clay="#A3522E", claywash="#F0E1D6",
             gold="#7A5B22", goldwash="#F1E7CF")
DARK = dict(paper="#171C18", column="#1E241F", shade="#242B25", rule="#333B34",
            strong="#4A544B", ink="#E8EAE3", muted="#B9C2B9", green="#79C2A5",
            greenwash="#25392F", greenink="#CFE6DA", clay="#E0906A", claywash="#3B2A21",
            gold="#D3A75E", goldwash="#3A3122")


def dp(v):
    return int(v * S)



def icon_refresh(d, x, y, color, sc=2):
    # a ring with a gap and a small arrowhead
    d.arc([dp(x), dp(y), dp(x + 12), dp(y + 12)], start=40, end=320, fill=color, width=2 * S)
    d.polygon([(dp(x + 9), dp(y - 2)), (dp(x + 14), dp(y + 1)), (dp(x + 9), dp(y + 5))], fill=color)


def icon_tune(d, x, y, color, sc=2):
    for i, yy in enumerate((1, 6, 11)):
        d.rectangle([dp(x), dp(y + yy), dp(x + 13), dp(y + yy) + S], fill=color)
        cx = x + (9 if i == 0 else 4 if i == 1 else 10)
        d.ellipse([dp(cx - 2), dp(y + yy - 1), dp(cx + 2), dp(y + yy + 3)], fill=color)


def icon_search(d, x, y, color, sc=2):
    d.ellipse([dp(x), dp(y), dp(x + 10), dp(y + 10)], outline=color, width=2 * S)
    d.line([dp(x + 9), dp(y + 9), dp(x + 14), dp(y + 14)], fill=color, width=2 * S)


def icon_chevron(d, x, y, color):
    d.line([dp(x), dp(y), dp(x + 4), dp(y + 5)], fill=color, width=2 * S)
    d.line([dp(x + 4), dp(y + 5), dp(x), dp(y + 10)], fill=color, width=2 * S)


def icon_shield(d, x, y, color):
    d.polygon([(dp(x + 7), dp(y)), (dp(x + 14), dp(y + 3)), (dp(x + 14), dp(y + 9)),
               (dp(x + 7), dp(y + 15)), (dp(x), dp(y + 9)), (dp(x), dp(y + 3))], fill=color)


def icon_wave(d, x, y, color):
    pts = [(0, 6), (3, 1), (6, 11), (9, 3), (12, 8)]
    for i in range(len(pts) - 1):
        d.line([dp(x + pts[i][0]), dp(y + pts[i][1]), dp(x + pts[i + 1][0]), dp(y + pts[i + 1][1])],
               fill=color, width=2 * S)


def icon_diamond(d, x, y, color):
    d.polygon([(dp(x + 6), dp(y)), (dp(x + 12), dp(y + 6)), (dp(x + 6), dp(y + 12)), (dp(x), dp(y + 6))],
              outline=color, fill=None)


def icon_keyhole_small(d, x, y, color):
    d.ellipse([dp(x), dp(y), dp(x + 10), dp(y + 10)], outline=color, width=2 * S)
    d.rectangle([dp(x + 4), dp(y + 8), dp(x + 6), dp(y + 14)], fill=color)


def status_glyphs(d, x, y, color):
    for i, h in enumerate((5, 8, 11)):
        d.rectangle([dp(x + i * 5), dp(y + 11 - h), dp(x + i * 5 + 3), dp(y + 11)], fill=color)
    d.rectangle([dp(x + 20), dp(y + 2), dp(x + 36), dp(y + 11)], outline=color, width=S)
    d.rectangle([dp(x + 22), dp(y + 4), dp(x + 31), dp(y + 9)], fill=color)


class Board:
    def __init__(self, t):
        self.t = t
        self.img = Image.new("RGB", (dp(W), dp(H)), t["paper"])
        self.d = ImageDraw.Draw(self.img)

    def text(self, xy, s, font, color):
        self.d.text((dp(xy[0]), dp(xy[1])), s, font=font, fill=color)

    def rect(self, xy, wh, fill=None, outline=None, width=1, radius=0):
        x, y = dp(xy[0]), dp(xy[1])
        w, h = dp(wh[0]), dp(wh[1])
        box = [x, y, x + w, y + h]
        if radius:
            self.d.rounded_rectangle(box, radius=dp(radius), fill=fill, outline=outline, width=width * S)
        else:
            self.d.rectangle(box, fill=fill, outline=outline, width=width * S)

    def hline(self, x, y, w, color, thickness=1):
        self.d.rectangle([dp(x), dp(y), dp(x + w), dp(y + thickness)], fill=color)

    def section_rule(self, x, y, w, label):
        t = self.t
        self.d.rectangle([dp(x), dp(y + 6), dp(x + 14), dp(y + 8)], fill=t["green"])
        self.text((x + 21, y), label, f("sans", "medium", 12), t["muted"])
        lw = self.d.textlength(label, font=f("sans", "medium", 12)) / S
        self.hline(x + 21 + lw + 10, y + 7, w - (21 + lw + 10), t["rule"])

    def stamp(self, x, y, label, tone="on"):
        t = self.t
        fill = {"on": t["greenwash"], "paused": t["claywash"], "attention": t["goldwash"], "quiet": t["shade"]}[tone]
        ink = {"on": t["greenink"], "paused": t["clay"], "attention": t["gold"], "quiet": t["muted"]}[tone]
        fo = f("sans", "medium", 11)
        tw = self.d.textlength(label, font=fo) / S
        self.rect((x, y), (tw + 14, 18), fill=fill, radius=3)
        self.text((x + 7, y + 3), label, fo, ink)
        return tw + 14

    def switch(self, x, y, on, library=True):
        t = self.t
        # mirrors SwitchDefaults.colors(): checked thumb = primary, track = wash
        self.rect((x, y), (44, 24), fill=t["green"] if on else t["shade"], radius=12)
        cx = x + 34 if on else x + 10
        self.d.ellipse([dp(cx), dp(y + 4), dp(cx + 16), dp(y + 20)],
                       fill=t["column"] if on else t["muted"],
                       outline=t["paper"], width=S)

    def app_row(self, y, name, sub, locked, icon_color, rule_after=True):
        t = self.t
        self.d.rectangle([dp(22), dp(y), dp(24), dp(y + 64)],
                         fill=t["green"] if locked else t["rule"])
        self.rect((36, y + 12), (40, 40), fill=icon_color, radius=6)
        self.text((36 + 20, y + 12 + 10), name[0].upper(), f("sans", "medium", 16), "#F7F8F4")
        self.text((89, y + 16), name, f("sans", "medium", 14), t["ink"])
        self.text((89, y + 35), sub, f("sans", "regular", 12),
                  t["green"] if locked else t["muted"])
        self.switch(355, y + 20, locked)
        if rule_after:
            self.hline(22, y + 65, 411 - 22 - 16, t["rule"])


def library(board_name, t, dark=False, shield_on=True):
    b = Board(t)
    # status bar
    b.text((22, 8), "9:41", f("sans", "medium", 12), t["ink"])
    status_glyphs(b.d, 352, 6, t["muted"])

    b.section_rule(22, 28, 367, "App library")
    b.text((378, 26), "2", f("sans", "medium", 12), t["ink"])
    b.text((365, 26), "", f("sans", "medium", 12), t["muted"])

    b.text((22, 58), "Your apps", f("serif", "medium", 27), t["ink"])
    b.text((22, 96), "Choose what stays private.", f("sans", "regular", 14), t["muted"])

    # square icon actions: refresh, then sorting
    for i in range(2):
        x = 315 + i * 48
        b.rect((x, 50), (40, 40), outline=t["rule"], radius=6)
        if i == 0:
            icon_refresh(b.d, x + 13, 62, t["ink"])
        else:
            icon_tune(b.d, x + 13, 62, t["ink"])

    # footed figures
    b.text((22, 136), "2", f("sans", "light", 34), t["ink"])
    b.text((22, 176), "apps locked", f("sans", "regular", 12), t["muted"])
    b.text((150, 136), "9", f("sans", "light", 34), t["ink"])
    b.text((150, 176), "in library", f("sans", "regular", 12), t["muted"])
    b.stamp(320, 158, "Shield on" if shield_on else "Shield paused",
            "on" if shield_on else "paused")

    b.text((22, 200), ("Locks are checked each time one of these apps comes forward."
                       if shield_on else
                       "App Shield is paused, so nothing is enforced."),
           f("sans", "regular", 12), t["muted"])

    b.hline(22, 222, 367, t["rule"])

    # search field as a ruled line
    icon_search(b.d, 22, 237, t["muted"])
    b.text((44, 234), "Search installed apps", f("sans", "regular", 16), t["muted"])
    b.hline(22, 260, 367, t["strong"])

    # ruled tabs
    b.text((22, 274), "All apps", f("sans", "medium", 14), t["ink"])
    b.rect((22, 292), (54, 2), fill=t["green"])
    b.text((96, 274), "Locked", f("sans", "medium", 14), t["muted"])
    b.text((311, 274), "2 apps locked", f("sans", "regular", 12), t["muted"])
    b.hline(22, 304, 367, t["rule"])

    rows = [
        ("Chrome", "Locked — asks for your key", True, "#3F6A8A"),
        ("WhatsApp", "Locked — asks for your key", True, "#4B7A5C"),
        ("Gallery", "com.android.gallery3d", False, "#8A6A5A"),
        ("Notes", "com.example.notes", False, "#6C6E63"),
        ("Maps", "com.android.maps", True, "#5C6B7A"),
    ]
    y = 314
    for name, sub, locked, color in rows:
        b.app_row(y, name, sub, locked, color)
        y += 66

    # footer navigation
    b.hline(0, 830, 411, t["rule"])
    b.text((78, 848), "App library", f("sans", "medium", 14), t["ink"])
    b.stamp(180, 847, "2", "quiet")
    b.rect((78, 872), (28, 2), fill=t["green"])
    b.text((258, 848), "Settings", f("sans", "medium", 14), t["muted"])

    return b.img


def settings_board():
    t = LIGHT
    b = Board(t)
    b.text((22, 8), "9:41", f("sans", "medium", 12), t["ink"])

    b.section_rule(22, 28, 367, "Settings")
    b.text((22, 58), "How SafeLock behaves", f("serif", "medium", 27), t["ink"])
    b.text((22, 96), "Every choice on this page is saved on this device only.",
           f("sans", "regular", 13), t["muted"])

    # focused master card with green top rule
    b.section_rule(22, 128, 367, "App shield")
    b.rect((22, 150), (367, 68), fill=t["greenwash"], outline=t["rule"], radius=6)
    b.rect((22, 150), (367, 2), fill=t["green"])
    b.rect((38, 168), (38, 38), fill=t["column"], outline=t["rule"], radius=4)
    icon_keyhole_small(b.d, 52, 180, t["green"])
    b.text((88, 164), "App Shield", f("sans", "medium", 14), t["ink"])
    b.text((88, 184), "Enforces every lock on this phone",
           f("sans", "regular", 12), t["greenink"])
    b.switch(331, 172, True)

    b.section_rule(22, 236, 367, "Authentication")
    b.rect((22, 258), (367, 214), fill=t["column"], outline=t["rule"], radius=6)
    rows = [
        ("Lock method", "PIN, pattern, password or biometric", "chevron", False),
        ("Lock type colour", "The colour of the keypad on the lock screen", "chevron", False),
        ("Security question", "Highly recommended for recovery", "chevron", False),
        ("Vibration on a wrong attempt", "A short pulse when a code is refused", "switch", True),
    ]
    y = 270
    for i, (title, sub, kind, on) in enumerate(rows):
        b.rect((38, y + 6), (38, 38), fill=t["greenwash"], outline=t["rule"], radius=4)
        if i == 0:
            icon_keyhole_small(b.d, 54, y + 15, t["green"])
        elif i == 1:
            b.d.ellipse([dp(53), dp(y + 14), dp(67), dp(y + 28)], outline=t["green"], width=2 * S)
        elif i == 2:
            b.text((54, y + 11), "?", f("sans", "medium", 15), t["green"])
        else:
            icon_wave(b.d, 52, y + 16, t["green"])
        b.text((88, y + 8), title, f("sans", "medium", 14), t["ink"])
        b.text((88, y + 27), sub, f("sans", "regular", 12), t["muted"])
        if kind == "switch":
            b.switch(331, y + 16, on)
        else:
            icon_chevron(b.d, 362, y + 22, t["strong"])
        y += 48
        if i < len(rows) - 1:
            b.hline(88, y - 6, 285, t["rule"])

    b.section_rule(22, 490, 367, "System permissions")
    b.rect((22, 512), (367, 166), fill=t["column"], outline=t["rule"], radius=6)
    perms = [("Usage access", "Lets SafeLock see which app is in front", True),
             ("Display over other apps", "Draws the lock screen over an app", True),
             ("Notifications", "Shows the shield notification", False)]
    y = 528
    for i, (title, desc, ok) in enumerate(perms):
        b.text((38, y), title, f("sans", "medium", 14), t["ink"])
        b.text((38, y + 19), desc, f("sans", "regular", 12), t["muted"])
        b.stamp(286, y + 6, "Allowed" if ok else "Needs setup", "on" if ok else "attention")
        y += 52
        if i < len(perms) - 1:
            b.hline(38, y - 8, 335, t["rule"])

    b.hline(0, 830, 411, t["rule"])
    b.text((78, 848), "App library", f("sans", "medium", 14), t["muted"])
    b.text((258, 848), "Settings", f("sans", "medium", 14), t["ink"])
    b.rect((258, 872), (28, 2), fill=t["green"])
    return b.img


def keyhole_plate(size=160, t=None):
    t = t or LIGHT
    img = Image.new("RGB", (dp(size), dp(size)), t["paper"])
    from PIL import ImageDraw as D
    d = D.Draw(img)
    u = size
    # window
    d.rectangle([dp(u * .12), dp(u * .10), dp(u * .88), dp(u * .90)],
                fill=t["greenwash"] if t is LIGHT else t["greenwash"])
    # rules
    for x in (.30, .70):
        d.rectangle([dp(u * x), dp(u * .10), dp(u * x) + 2, dp(u * .90)], fill=t["rule"])
    d.rectangle([dp(u * .12), dp(u * .66), dp(u * .88), dp(u * .66) + 2], fill=t["rule"])
    # keyhole
    cx, cy, r = u * .5, u * .38, u * .105
    d.ellipse([dp(cx - r), dp(cy - r), dp(cx + r), dp(cy + r)], fill=t["green"])
    r2 = r * .42
    d.ellipse([dp(cx - r2), dp(cy - r2), dp(cx + r2), dp(cy + r2)], fill=t["column"])
    d.polygon([(dp(cx - u * .035), dp(cy + u * .03)), (dp(cx + u * .035), dp(cy + u * .03)),
               (dp(cx + u * .055), dp(cy + u * .25)), (dp(cx - u * .055), dp(cy + u * .25))],
              fill=t["green"])
    # gold tick
    d.rectangle([dp(u * .12), dp(u * .10), dp(u * .12) + dp(u * .03), dp(u * .42)], fill=t["gold"])
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    library("light", LIGHT, False, True).save(os.path.join(OUT, "board-library-light.png"))
    library("dark", DARK, True, False).save(os.path.join(OUT, "board-library-dark.png"))
    settings_board().save(os.path.join(OUT, "board-settings-light.png"))
    plate = keyhole_plate(200, LIGHT)
    plate.save(os.path.join(OUT, "board-keyhole-plate.png"))
    for n in ["board-library-light.png", "board-library-dark.png",
              "board-settings-light.png", "board-keyhole-plate.png"]:
        p = os.path.join(OUT, n)
        print(n, Image.open(p).size)


if __name__ == "__main__":
    main()
