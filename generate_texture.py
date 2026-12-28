import os
import struct
import subprocess
import sys

OUT_PATH = "src/main/resources/assets/astolforide/textures/entity/astolfo.png"
SCALE = 4
LW, LH = 512, 256
EXPECTED_W, EXPECTED_H = LW * SCALE, LH * SCALE


def is_expected_png(path, expected_w, expected_h):
    """Return True if path is a valid PNG matching the expected dimensions (stdlib only)."""
    try:
        with open(path, "rb") as f:
            header = f.read(24)
        if len(header) < 24 or header[:8] != b"\x89PNG\r\n\x1a\n":
            return False
        if header[12:16] != b"IHDR":
            return False
        w, h = struct.unpack(">II", header[16:24])
        return w == expected_w and h == expected_h
    except OSError:
        return False


def ensure_pillow():
    """Import Pillow, installing it automatically if missing (handles PEP 668)."""
    try:
        from PIL import Image, ImageDraw, ImageFilter
        return Image, ImageDraw, ImageFilter
    except ModuleNotFoundError:
        print("Pillow not found; installing pillow...")
        install_cmds = [
            [sys.executable, "-m", "pip", "install", "--quiet", "--break-system-packages", "pillow"],
            [sys.executable, "-m", "pip", "install", "--quiet", "pillow"],
        ]
        last_err = None
        for cmd in install_cmds:
            try:
                subprocess.check_call(cmd)
                break
            except subprocess.CalledProcessError as e:
                last_err = e
        else:
            raise RuntimeError(f"Failed to install Pillow automatically: {last_err}")
        from PIL import Image, ImageDraw, ImageFilter
        return Image, ImageDraw, ImageFilter


if is_expected_png(OUT_PATH, EXPECTED_W, EXPECTED_H):
    print(f"Found valid {EXPECTED_W}x{EXPECTED_H} texture at {OUT_PATH}; skipping regeneration.")
    sys.exit(0)

Image, ImageDraw, ImageFilter = ensure_pillow()

W, H = LW * SCALE, LH * SCALE

img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)

def draw_alpha_overlay(fn):
    """Draw semi-transparent shapes onto a separate layer and alpha_composite cleanly."""
    ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    fn(od)
    img.alpha_composite(ov)

# Rich shaded palette (Fate/Apocrypha Astolfo)
PINK_LIGHT = (255, 198, 218, 255)
PINK_MAIN = (242, 134, 174, 255)
PINK_MID = (224, 102, 148, 255)
PINK_DEEP = (176, 66, 114, 255)
PINK_TRIM = (245, 88, 152, 255)
GOLD = (232, 192, 92, 255)
GOLD_DARK = (168, 128, 48, 255)

SKIN_LIGHT = (255, 232, 218, 255)
SKIN_BASE = (248, 214, 196, 255)
SKIN_SHADOW = (226, 174, 158, 255)
SKIN_DEEP = (198, 138, 126, 255)

WHITE = (248, 246, 252, 255)
WHITE_SHADE = (212, 206, 224, 255)
BLACK = (30, 28, 38, 255)
CHARCOAL = (48, 44, 60, 255)
BOOT_BLACK = (20, 18, 26, 255)
BOOT_SHINE = (74, 68, 88, 255)

def rect(x, y, w, h, color):
    x0, y0 = int(x * SCALE), int(y * SCALE)
    x1, y1 = int((x + w) * SCALE) - 1, int((y + h) * SCALE) - 1
    if x1 >= x0 and y1 >= y0:
        draw.rectangle([x0, y0, x1, y1], fill=color)

def grad_rect(x, y, w, h, top_col, bot_col):
    pw, ph = max(1, int(w * SCALE)), max(1, int(h * SCALE))
    strip = Image.new("RGBA", (1, ph))
    for i in range(ph):
        t = i / max(1, ph - 1)
        c = tuple(int(top_col[k] + (bot_col[k] - top_col[k]) * t) for k in range(4))
        strip.putpixel((0, i), c)
    grad = strip.resize((pw, ph), Image.NEAREST)
    img.paste(grad, (int(x * SCALE), int(y * SCALE)))

def box_fill(u, v, w, h, d, color):
    rect(u + d, v, w, d, color)              # top
    rect(u + d + w, v, w, d, color)          # bottom
    rect(u, v + d, d, h, color)              # right
    rect(u + d, v + d, w, h, color)          # front
    rect(u + d + w, v + d, d, h, color)      # left
    rect(u + 2 * d + w, v + d, w, h, color)  # back

def paint_hair_strands(u, v, w, h, d):
    box_fill(u, v, w, h, d, PINK_MAIN)
    # Paint vertical shaded strands + glossy crown sheen on every face
    faces = [
        (u + d, v, w, d),
        (u, v + d, d, h),
        (u + d, v + d, w, h),
        (u + d + w, v + d, d, h),
        (u + 2 * d + w, v + d, w, h),
    ]
    for fx, fy, fw, fh in faces:
        grad_rect(fx, fy, fw, fh, PINK_MAIN, PINK_MID)
        px0, py0 = int(fx * SCALE), int(fy * SCALE)
        pw, ph = int(fw * SCALE), int(fh * SCALE)
        # Soft dark grooves & light strands
        for sx in range(0, pw, 8):
            shade = PINK_DEEP if (sx // 8) % 3 == 0 else PINK_LIGHT if (sx // 8) % 5 == 1 else PINK_MID
            alpha = 80 if shade == PINK_DEEP else 95 if shade == PINK_LIGHT else 50
            ov = Image.new("RGBA", (3, ph), (*shade[:3], alpha))
            img.alpha_composite(ov, (min(px0 + sx, W - 3), py0))
        # Anime-style horizontal hair specular highlight band
        hy = py0 + int(ph * 0.24)
        hh = max(4, int(ph * 0.14))
        shine = Image.new("RGBA", (pw, hh), (255, 232, 244, 105))
        shine = shine.filter(ImageFilter.GaussianBlur(radius=3))
        img.alpha_composite(shine, (px0, hy))

def draw_realistic_eye(cx, cy, ew, eh, side):
    # Soft upper eyelid socket shadow (alpha-composited so face stays 100% opaque!)
    draw_alpha_overlay(lambda od: od.ellipse(
        [cx - ew * 1.15, cy - eh * 1.25, cx + ew * 1.15, cy + eh * 0.8],
        fill=(196, 144, 140, 120)
    ))
    # Sclera (warm off-white with subtle top shadow)
    draw.ellipse([cx - ew, cy - eh * 0.72, cx + ew, cy + eh * 0.78], fill=(250, 246, 250, 255))
    draw.chord([cx - ew, cy - eh * 0.72, cx + ew, cy + eh * 0.1], 180, 360, fill=(214, 198, 220, 255))

    # Multi-layered violet-magenta iris
    irx, iry = ew * 0.66, eh * 0.74
    draw.ellipse([cx - irx, cy - iry * 0.9, cx + irx, cy + iry * 0.95], fill=(92, 34, 128, 255))
    draw.ellipse([cx - irx * 0.88, cy - iry * 0.68, cx + irx * 0.88, cy + iry * 0.84], fill=(154, 68, 196, 255))
    # Glowing lower iris crescent
    draw.ellipse([cx - irx * 0.72, cy + iry * 0.08, cx + irx * 0.72, cy + iry * 0.8], fill=(242, 134, 224, 255))
    # Pupil
    prx, pry = irx * 0.36, iry * 0.42
    draw.ellipse([cx - prx, cy - pry, cx + prx, cy + pry], fill=(38, 14, 58, 255))
    # Crisp double catchlights
    draw.ellipse([cx - irx * 0.56, cy - iry * 0.58, cx - irx * 0.08, cy - iry * 0.08], fill=(255, 255, 255, 255))
    draw_alpha_overlay(lambda od: od.ellipse(
        [cx + irx * 0.18, cy + iry * 0.25, cx + irx * 0.42, cy + iry * 0.50],
        fill=(255, 240, 252, 235)
    ))

    # Upper thick sculpted eyelash arch + outer wing
    wing = side * ew * 0.25
    pts = [
        (cx - ew * 1.05, cy - eh * 0.05),
        (cx - ew * 0.55, cy - eh * 0.78),
        (cx + ew * 0.55, cy - eh * 0.78),
        (cx + ew * 1.08 + (wing if side > 0 else 0), cy - eh * 0.12),
    ]
    draw.line(pts, fill=(44, 20, 42, 255), width=4)
    # Subtle lower lash line
    draw_alpha_overlay(lambda od: od.line(
        [(cx - ew * 0.65, cy + eh * 0.76), (cx + ew * 0.65, cy + eh * 0.76)],
        fill=(136, 86, 102, 170), width=2
    ))
    # Delicate arched eyebrow
    brow_y = cy - eh * 1.38
    draw.line([
        (cx - ew * 0.85, brow_y + (2 if side < 0 else 0)),
        (cx, brow_y - 3),
        (cx + ew * 0.85, brow_y + (2 if side > 0 else 0)),
    ], fill=(176, 84, 124, 255), width=3)

# ==========================================================
# 1. HEAD (26x28x24 @ 0,0) -> Face is 104x112 px @ (96,96)
# ==========================================================
paint_hair_strands(0, 0, 26, 28, 24)
grad_rect(50, 0, 26, 24, SKIN_SHADOW, SKIN_DEEP)  # bottom jaw shadow

# Front face canvas (logical: 24,24,26,28 -> px: 96,96 .. 200,208)
fx, fy, fw, fh = 24, 24, 26, 28
grad_rect(fx, fy, fw, fh, SKIN_LIGHT, SKIN_BASE)

# Soft jawline & side cheek contouring (gives realistic 3D curvature!)
f_px0, f_py0 = fx * SCALE, fy * SCALE
f_pw, f_ph = fw * SCALE, fh * SCALE
shade_layer = Image.new("RGBA", (f_pw, f_ph), (0, 0, 0, 0))
sd = ImageDraw.Draw(shade_layer)
# Forehead shadow beneath bangs
sd.rectangle([0, 0, f_pw, int(f_ph * 0.24)], fill=(214, 152, 146, 85))
# Rosy soft blush on cheeks
sd.ellipse([int(f_pw * 0.08), int(f_ph * 0.56), int(f_pw * 0.36), int(f_ph * 0.72)], fill=(248, 152, 168, 115))
sd.ellipse([int(f_pw * 0.64), int(f_ph * 0.56), int(f_pw * 0.92), int(f_ph * 0.72)], fill=(248, 152, 168, 115))
# Subtle chin shadow & jaw edge vignette
sd.ellipse([-12, int(f_ph * 0.86), f_pw + 12, f_ph + 26], fill=(208, 144, 134, 95))
shade_layer = shade_layer.filter(ImageFilter.GaussianBlur(radius=5))
img.alpha_composite(shade_layer, (f_px0, f_py0))

# Realistic anime-shaded eyes (properly spaced, adult height!)
fcx = f_px0 + f_pw / 2
eye_y = f_py0 + f_ph * 0.49
draw_realistic_eye(fcx - f_pw * 0.245, eye_y, f_pw * 0.145, f_ph * 0.115, -1)
draw_realistic_eye(fcx + f_pw * 0.245, eye_y, f_pw * 0.145, f_ph * 0.115, 1)

# Subtle sculpted nose bridge shadow + tip highlight (alpha-composited!)
nose_y = f_py0 + f_ph * 0.66
draw_alpha_overlay(lambda od: (
    od.line([(fcx - 1, nose_y - 9), (fcx - 3, nose_y + 2)], fill=(214, 162, 150, 145), width=2),
    od.ellipse([fcx - 1, nose_y - 4, fcx + 3, nose_y + 2], fill=(255, 244, 238, 175))
))

# Soft playful smile + glossy lower lip highlight (alpha-composited!)
mouth_y = f_py0 + f_ph * 0.80
draw_alpha_overlay(lambda od: (
    od.arc([fcx - 14, mouth_y - 10, fcx + 14, mouth_y + 6], 15, 165, fill=(198, 102, 112, 235), width=3),
    od.ellipse([fcx - 6, mouth_y + 5, fcx + 6, mouth_y + 9], fill=(255, 212, 218, 155))
))

# Faint cheek-edge skin on sides of head box behind hair locks
grad_rect(18, 34, 6, 18, SKIN_BASE, SKIN_SHADOW)
grad_rect(50, 34, 6, 18, SKIN_BASE, SKIN_SHADOW)

# ==========================================================
# 2. HAIR, BANGS (ALPHA CUTOUT), BOW, AHOGE, BRAID, PONYTAIL
# ==========================================================
paint_hair_strands(102, 0, 28, 10, 26)   # hair_top
paint_hair_strands(104, 152, 27, 48, 8)  # hair_back
paint_hair_strands(176, 152, 18, 56, 10) # ponytail
# White hair ribbon wrap near top of ponytail
rect(176, 168, 56, 4, WHITE)
rect(176, 170, 56, 2, BLACK)
paint_hair_strands(58, 184, 6, 34, 7)    # side_lock
paint_hair_strands(390, 42, 7, 52, 7)    # braid
# Subtle diagonal braid weave shadows + white ribbon wrap near bottom
for by in range(52, 92, 6):
    rect(390, by, 28, 1, PINK_DEEP)
rect(390, 91, 28, 4, WHITE)
rect(390, 93, 28, 1, PINK_TRIM)

# Feathered alpha-cutout bangs (front face logical @ 191,91 size 27x11)
rect(188, 88, 60, 14, (0, 0, 0, 0))
b_px0, b_py0 = 191 * SCALE, 91 * SCALE
b_pw, b_ph = 27 * SCALE, 11 * SCALE
for i in range(9):
    sx = int(b_pw * i / 9)
    sw = max(8, int(b_pw / 9) + 2)
    tip_h = int(b_ph * (0.98 if i in (0, 4, 8) else 0.72 if i in (2, 6) else 0.86))
    col = PINK_MAIN if i % 2 == 0 else PINK_MID
    draw.polygon([(b_px0 + sx, b_py0), (b_px0 + sx + sw, b_py0),
                  (b_px0 + sx + sw // 2, b_py0 + tip_h)], fill=col)
    draw.line([(b_px0 + sx + sw // 2, b_py0), (b_px0 + sx + sw // 2, b_py0 + tip_h - 4)],
              fill=PINK_LIGHT, width=2)
# Small top strip of bangs
rect(191, 88, 27, 3, PINK_MAIN)

# Ribbon bow & knot + ahoge
box_fill(212, 21, 14, 9, 6, WHITE)
rect(212, 27, 40, 2, WHITE_SHADE)
rect(212, 34, 40, 2, BLACK)
box_fill(212, 38, 6, 7, 6, WHITE_SHADE)
rect(218, 45, 6, 6, PINK_TRIM)
paint_hair_strands(238, 38, 4, 11, 4)

# ==========================================================
# 3. NECK, TORSO, CAPELET, TIE, SKIRT, BACK TAIL
# ==========================================================
grad_rect(212, 0, 36, 19, SKIN_SHADOW, SKIN_BASE)  # neck + thin black choker
rect(212, 13, 36, 2, BLACK)
rect(225, 13, 2, 2, GOLD)

# Upper torso (26x24x17 @ 0,56)
box_fill(0, 56, 26, 24, 17, CHARCOAL)
grad_rect(17, 73, 26, 24, WHITE, WHITE_SHADE)      # white shirt front panel
rect(17, 73, 6, 24, CHARCOAL)                      # black vest lapel left
rect(37, 73, 6, 24, CHARCOAL)                      # black vest lapel right
rect(23, 94, 14, 3, PINK_TRIM)                     # waist belt trim
rect(28, 94, 4, 3, GOLD)                           # gold buckle
# Subtle corset lacing down white front
for ly in range(79, 93, 4):
    rect(27, ly, 6, 1, GOLD_DARK)
# Back of tunic
rect(60, 73, 26, 24, BLACK)
rect(60, 94, 26, 2, GOLD)

# Waist (21x20x15 @ 88,56)
box_fill(88, 56, 21, 20, 15, BLACK)
rect(88, 86, 72, 2, PINK_TRIM)
rect(88, 88, 72, 2, GOLD)

# Front tie (8x18x4 @ 162,88)
box_fill(162, 88, 8, 18, 4, PINK_TRIM)
rect(166, 94, 8, 16, WHITE)
rect(168, 94, 4, 14, PINK_TRIM)
rect(168, 98, 4, 2, GOLD)

# Capelet (31x10x20 @ 0,152)
box_fill(0, 152, 31, 10, 20, BLACK)
rect(0, 179, 102, 2, GOLD)
rect(0, 181, 102, 1, WHITE)

# Pelvis / shorts (28x12x18 @ 162,56)
box_fill(162, 56, 28, 12, 18, BLACK)

# Pleated skirt upper (34x10x24 @ 0,112) & lower ruffle tier (40x10x28 @ 118,112)
for (su, sv, sw, sh, sd) in [(0, 112, 34, 10, 24), (118, 112, 40, 10, 28)]:
    box_fill(su, sv, sw, sh, sd, CHARCOAL)
    tot_w = 2 * sw + 2 * sd
    for px in range(0, tot_w, 4):
        rect(su + px, sv + sd, 2, sh, BLACK)
    rect(su, sv + sd + sh - 3, tot_w, 1, PINK_TRIM)
    rect(su, sv + sd + sh - 2, tot_w, 2, WHITE)

# Back sash / coat-tail (24x44x4 @ 0,184)
box_fill(0, 184, 24, 44, 4, WHITE)
rect(4, 188, 24, 44, CHARCOAL)
rect(6, 190, 20, 40, BLACK)
rect(4, 227, 24, 2, GOLD)
rect(4, 229, 24, 3, PINK_TRIM)

# ==========================================================
# 4. ARMS, THIGHS (ZETTAI RYOUIKI + GARTERS), SHINS, BOOTS
# ==========================================================
# Arms (black rider sleeves + gold cuffs + warm shaded hands)
box_fill(322, 42, 8, 23, 8, CHARCOAL)
rect(322, 69, 32, 2, GOLD)
rect(322, 71, 32, 2, WHITE)
box_fill(358, 42, 7, 21, 7, CHARCOAL)
rect(358, 60, 28, 2, WHITE)
rect(358, 62, 28, 8, SKIN_BASE)
grad_rect(365, 62, 7, 8, SKIN_LIGHT, SKIN_BASE)

# Thigh upper (14x23x14 @ 260,0): shaded skin top -> pink/black garter -> white thigh-high stocking
grad_rect(260, 14, 56, 12, SKIN_SHADOW, SKIN_LIGHT)
rect(274, 0, 14, 14, SKIN_SHADOW)
rect(260, 25, 56, 3, BLACK)          # garter strap
rect(260, 26, 56, 1, PINK_TRIM)
rect(272, 25, 4, 3, GOLD)            # buckle
grad_rect(260, 28, 56, 9, WHITE, WHITE_SHADE)

# Thigh lower (13x21x13 @ 320,0): clean white thigh-high stocking with soft contour shading
grad_rect(320, 13, 52, 21, WHITE, WHITE_SHADE)
rect(333, 0, 13, 13, WHITE)
rect(320, 13, 52, 2, PINK_TRIM)      # lace garter cuff trim

# Shin (11x26x11 @ 376,0): white stocking transitioning to laced thigh-high boot
grad_rect(376, 11, 44, 12, WHITE, WHITE_SHADE)
rect(376, 22, 44, 2, PINK_TRIM)
rect(376, 24, 44, 2, GOLD)
grad_rect(376, 26, 44, 11, BOOT_BLACK, CHARCOAL)
rect(390, 26, 3, 11, BOOT_SHINE)     # leather sheen

# Boot (12x18x12 @ 424,0) & boot toe (12x6x17 @ 260,42)
box_fill(424, 0, 12, 18, 12, BOOT_BLACK)
rect(424, 14, 48, 2, GOLD)           # ankle strap
rect(424, 28, 48, 2, PINK_TRIM)      # sole trim
for ly in range(17, 27, 3):
    rect(439, ly, 6, 1, WHITE_SHADE) # boot laces
box_fill(260, 42, 12, 6, 17, BOOT_BLACK)
rect(260, 63, 58, 2, PINK_TRIM)
rect(277, 42, 12, 10, BOOT_SHINE)    # glossy toe highlight

out_path = "src/main/resources/assets/astolforide/textures/entity/astolfo.png"
os.makedirs(os.path.dirname(out_path), exist_ok=True)
img.save(out_path, "PNG")
print(f"Generated high-res {W}x{H} texture -> {out_path}")
