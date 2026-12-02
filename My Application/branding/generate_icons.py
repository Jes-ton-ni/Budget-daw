"""
PesoWise icon generator.

Draws the brand mark with Pillow (no external renderer required) and writes:
  - branding/pesowise-logo.png            (1024px, transparent)
  - branding/pesowise-logo-on-white.png   (1024px)
  - app/src/main/res/mipmap-*/ic_launcher.png      (legacy launcher icons)
  - app/src/main/res/mipmap-*/ic_launcher_round.png

The same geometry is used in app/src/main/res/drawable/ic_pesowise_logo.xml
for the adaptive icon, splash screen and in-app logo.
"""
from pathlib import Path
from PIL import Image, ImageDraw

EMERALD = (8, 127, 91, 255)      # #087F5B
WHITE = (255, 255, 255, 255)
GOLD = (212, 175, 55, 255)       # #D4AF37
TRANSPARENT = (0, 0, 0, 0)

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"
BRAND = ROOT / "branding"


def bezier(p0, p1, p2, p3, steps=36):
    points = []
    for i in range(steps + 1):
        t = i / steps
        u = 1 - t
        x = u**3 * p0[0] + 3 * u*u*t * p1[0] + 3 * u*t*t * p2[0] + t**3 * p3[0]
        y = u**3 * p0[1] + 3 * u*u*t * p1[1] + 3 * u*t*t * p2[1] + t**3 * p3[1]
        points.append((x, y))
    return points


def stroke(draw, points, width, color):
    """Line with round caps, in normalized (0..1) coordinates."""
    draw.line(points, fill=color, width=max(1, int(width)), joint="curve")
    for x, y in (points[0], points[-1]):
        r = width / 2
        draw.ellipse([x - r, y - r, x + r, y + r], fill=color)


def draw_mark(draw, s, ox=0.0, oy=0.0):
    """PesoWise mark using normalized coordinates inside a 0..1 tile."""
    def pt(x, y):
        return (ox + x * s, oy + y * s)

    # Vertical stem of the peso sign
    stroke(draw, [pt(0.49, 0.31), pt(0.49, 0.75)], 0.072 * s, WHITE)

    # Curved P bowl
    bowl = bezier(pt(0.49, 0.32), pt(0.67, 0.32), pt(0.75, 0.39), pt(0.75, 0.49))
    bowl += bezier(pt(0.75, 0.49), pt(0.75, 0.59), pt(0.67, 0.66), pt(0.49, 0.66))
    stroke(draw, bowl, 0.072 * s, WHITE)

    # Double horizontal bars (distinctly Philippine peso)
    stroke(draw, [pt(0.40, 0.39), pt(0.61, 0.39)], 0.048 * s, WHITE)
    stroke(draw, [pt(0.40, 0.48), pt(0.61, 0.48)], 0.048 * s, WHITE)

    # Subtle gold savings/growth arc under the symbol
    arc = bezier(pt(0.38, 0.79), pt(0.43, 0.86), pt(0.55, 0.86), pt(0.60, 0.79))
    stroke(draw, arc, 0.028 * s, GOLD)


def render(size, *, tile=True, background=None, supersample=4):
    big = size * supersample
    img = Image.new("RGBA", (big, big), TRANSPARENT)
    d = ImageDraw.Draw(img)
    if background is not None:
        d.rectangle([0, 0, big, big], fill=background)
    if tile:
        radius = int(big * 0.22)
        d.rounded_rectangle([0, 0, big - 1, big - 1], radius=radius, fill=EMERALD)
    draw_mark(d, big)
    return img.resize((size, size), Image.Resampling.LANCZOS)


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    print("wrote", path.relative_to(ROOT))


def main():
    BRAND.mkdir(parents=True, exist_ok=True)
    save(render(1024, tile=True), BRAND / "pesowise-logo.png")
    save(render(1024, tile=True, background=WHITE), BRAND / "pesowise-logo-on-white.png")

    densities = {
        "mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192
    }
    for density, size in densities.items():
        folder = RES / f"mipmap-{density}"
        save(render(size, tile=False, background=EMERALD), folder / "ic_launcher.png")
        # Round launcher icon
        big = size * 4
        round_img = Image.new("RGBA", (big, big), TRANSPARENT)
        d = ImageDraw.Draw(round_img)
        d.ellipse([0, 0, big - 1, big - 1], fill=EMERALD)
        draw_mark(d, big)
        save(round_img.resize((size, size), Image.Resampling.LANCZOS), folder / "ic_launcher_round.png")


if __name__ == "__main__":
    main()
