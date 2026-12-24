"""Regenerate the inventory-only sprites with Python, NumPy and Pillow."""
from pathlib import Path

import numpy as np
from PIL import Image

TEXTURES = Path(__file__).resolve().parents[1] / "src/main/resources/assets/stackpack/textures"
TIERS = ("leather", "iron", "gold", "emerald", "diamond", "netherite")
LUMA = np.array([0.2126, 0.7152, 0.0722])


def apply_contrast(image: Image.Image) -> Image.Image:
    pixels = np.array(image)
    rgb = pixels[:, :, :3]
    opaque = pixels[:, :, 3] == 255
    palette, original_indices = np.unique(rgb[opaque], axis=0, return_inverse=True)
    luma = rgb @ LUMA
    visible_luma = luma[opaque]
    luminance = np.pad(luma * opaque, 1)
    opacity = np.pad(opaque, 1)
    weights = (1, 2, 1)
    neighborhood_sum = np.zeros_like(luma)
    coverage = np.zeros_like(luma)
    height, width = luma.shape

    for y, vertical in enumerate(weights):
        for x, horizontal in enumerate(weights):
            window = np.s_[y:y + height, x:x + width]
            neighborhood_sum += luminance[window] * vertical * horizontal
            coverage += opacity[window] * vertical * horizontal

    local_contrast = visible_luma - neighborhood_sum[opaque] / coverage[opaque]
    midtone = np.median(visible_luma)
    adjustment = np.clip(0.20 * (visible_luma - midtone) + 0.30 * local_contrast, -14, 15)
    adjustment[(visible_luma > 188) | (coverage[opaque] < 16)] = 0

    # Target luminance without mixing foreground colors with transparent pixels.
    colors = rgb[opaque].astype(float)
    scale = (visible_luma + adjustment) / np.maximum(1, visible_luma)
    target = colors * scale[:, None]
    target_luma = target @ LUMA
    palette_luma = palette @ LUMA
    target_chroma = target - target_luma[:, None]
    palette_chroma = palette - palette_luma[:, None]
    luma_error = (target_luma[:, None] - palette_luma[None, :]) ** 2
    chroma_error = ((target_chroma[:, None, :] - palette_chroma[None, :, :]) ** 2).sum(axis=2)
    score = luma_error + 0.55 * chroma_error
    score[np.max(np.abs(colors[:, None, :] - palette[None, :, :]), axis=2) > 24] = np.inf
    chosen = np.argmin(score, axis=1)
    chosen[adjustment == 0] = original_indices[adjustment == 0]

    # Keep an original occurrence of each color, preferring the pixel that needed the least adjustment.
    for index in range(len(palette)):
        locations = np.flatnonzero(original_indices == index)
        chosen[locations[np.argmin(np.abs(adjustment[locations]))]] = index

    rgb[opaque] = palette[chosen]
    return Image.fromarray(pixels)


def main() -> None:
    destination = TEXTURES / "gui/backpack_items"
    destination.mkdir(parents=True, exist_ok=True)
    for tier in TIERS:
        name = f"{tier}_backpack.png"
        with Image.open(TEXTURES / "item" / name) as original:
            apply_contrast(original.convert("RGBA")).save(destination / name)


if __name__ == "__main__":
    main()
