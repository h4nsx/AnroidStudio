#!/usr/bin/env python3
from PIL import Image
import os

src = "/home/hans/.gemini/antigravity/brain/f29ca63f-bcf3-47a9-98d0-02b684a119bc/app_logo_icon_1782511747786.png"
fg_src = "/home/hans/.gemini/antigravity/brain/f29ca63f-bcf3-47a9-98d0-02b684a119bc/app_logo_foreground_1782511763591.png"

base = "/home/hans/AndroidStudioProjects/app/src/main/res"

# mipmap sizes: (dir_suffix, size_px)
sizes = [
    ("mipmap-mdpi",   48),
    ("mipmap-hdpi",   72),
    ("mipmap-xhdpi",  96),
    ("mipmap-xxhdpi", 144),
    ("mipmap-xxxhdpi",192),
]

# Round icon sizes (same dirs)
round_sizes = sizes  # same sizes for round variants

img = Image.open(src).convert("RGBA")
fg_img = Image.open(fg_src).convert("RGBA")

for (dir_name, size) in sizes:
    out_dir = os.path.join(base, dir_name)
    os.makedirs(out_dir, exist_ok=True)
    
    # ic_launcher.png
    resized = img.resize((size, size), Image.LANCZOS)
    resized.save(os.path.join(out_dir, "ic_launcher.png"))
    
    # ic_launcher_round.png
    resized.save(os.path.join(out_dir, "ic_launcher_round.png"))
    
    # ic_launcher_foreground.png (for adaptive icon) - use fg image, larger canvas
    fg_size = int(size * 1.5)
    resized_fg = fg_img.resize((fg_size, fg_size), Image.LANCZOS)
    # Place on transparent canvas
    canvas = Image.new("RGBA", (fg_size, fg_size), (0, 0, 0, 0))
    canvas.paste(resized_fg, (0, 0), resized_fg)
    canvas.save(os.path.join(out_dir, "ic_launcher_foreground.png"))
    
    print(f"Written {dir_name}: ic_launcher.png ({size}x{size}), ic_launcher_foreground.png ({fg_size}x{fg_size})")

print("Done!")
