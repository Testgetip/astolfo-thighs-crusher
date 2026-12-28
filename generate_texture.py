import os
import struct
import zlib

W, H = 64, 64
pixels = [[(0, 0, 0, 0) for _ in range(W)] for _ in range(H)]

PINK = (242, 138, 178, 255)
PINK_DARK = (214, 102, 148, 255)
PINK_TRIM = (245, 95, 155, 255)
SKIN = (252, 224, 206, 255)
EYE = (158, 72, 198, 255)
WHITE = (245, 245, 250, 255)
BLACK = (34, 34, 42, 255)
DARK_BOOT = (24, 24, 30, 255)
MOUTH = (205, 118, 118, 255)

def rect(x, y, w, h, color):
    for yy in range(y, min(y + h, H)):
        for xx in range(x, min(x + w, W)):
            pixels[yy][xx] = color

def box_fill(u, v, w, h, d, color):
    rect(u + d, v, w, d, color)          # top
    rect(u + d + w, v, w, d, color)      # bottom
    rect(u, v + d, d, h, color)          # right
    rect(u + d, v + d, w, h, color)      # front
    rect(u + d + w, v + d, d, h, color)  # left
    rect(u + 2 * d + w, v + d, w, h, color)  # back

# Head (8x8x8 @ 0,0)
box_fill(0, 0, 8, 8, 8, PINK)
rect(16, 0, 8, 8, SKIN)          # bottom
rect(8, 8, 8, 8, SKIN)           # face
rect(8, 8, 8, 3, PINK)           # bangs
rect(8, 11, 1, 2, PINK_DARK)     # left fringe
rect(15, 11, 1, 2, PINK_DARK)    # right fringe
rect(9, 12, 2, 2, EYE)           # eyes
rect(13, 12, 2, 2, EYE)
rect(9, 12, 1, 1, WHITE)         # eye shine
rect(13, 12, 1, 1, WHITE)
rect(11, 15, 2, 1, MOUTH)        # smile

# Ponytail (4x7x3 @ 32,0) & side locks (2x6x2 @ 50,0)
box_fill(32, 0, 4, 7, 3, PINK)
rect(35, 3, 4, 1, WHITE)         # white hair tie stripe
box_fill(50, 0, 2, 6, 2, PINK_DARK)

# Hair bow (6x2x2 @ 32,12)
box_fill(32, 12, 6, 2, 2, WHITE)
rect(36, 14, 2, 2, PINK_TRIM)

# Torso (6x7x4 @ 0,16): black tunic + white shirt front + pink tie
box_fill(0, 16, 6, 7, 4, BLACK)
rect(5, 20, 4, 5, WHITE)
rect(6, 20, 2, 4, PINK_TRIM)
rect(4, 26, 6, 1, PINK_TRIM)

# Skirt (7x3x5 @ 0,28): dark pleated skirt with pink hem
box_fill(0, 28, 7, 3, 5, BLACK)
rect(0, 35, 24, 1, PINK_TRIM)

# Arms (2x6x2 @ 24,28): black sleeves + hands
box_fill(24, 28, 2, 6, 2, BLACK)
rect(24, 34, 8, 2, SKIN)
rect(28, 28, 2, 2, SKIN)

# Thighs (3x8x3 @ 36,20): skin top + pink garter + white thigh-high stocking
box_fill(36, 20, 3, 8, 3, WHITE)
rect(36, 23, 12, 2, SKIN)
rect(36, 25, 12, 1, PINK_TRIM)

# Shins / boots (3x6x3 @ 36,32): white stocking + black boot
box_fill(36, 32, 3, 6, 3, WHITE)
rect(36, 37, 12, 1, PINK_TRIM)
rect(36, 38, 12, 3, DARK_BOOT)
rect(42, 32, 3, 3, DARK_BOOT)

# Encode RGBA PNG without external packages
def chunk(tag, data):
    return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

raw = b"".join(b"\x00" + b"".join(struct.pack("4B", *px) for px in row) for row in pixels)
png = (
    b"\x89PNG\r\n\x1a\n"
    + chunk(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0))
    + chunk(b"IDAT", zlib.compress(raw, 9))
    + chunk(b"IEND", b"")
)

out_path = "src/main/resources/assets/astolforide/textures/entity/astolfo.png"
os.makedirs(os.path.dirname(out_path), exist_ok=True)
with open(out_path, "wb") as f:
    f.write(png)
print(f"Generated {out_path}")
