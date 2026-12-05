"""Validates the generated USDZ files before they are published.

Checks, per file:
  * USDZ packaging rules: first entry is the root layer, no compression, 64-byte data alignment
  * the stage opens with Pixar USD and is Y-up in metres
  * the model stands on the ground (min Y ~ 0) at the expected height

Usage: python tools/quicklook/validate.py   (needs `pip install usd-core`)
"""
import struct
import sys
import zipfile
from pathlib import Path

from pxr import Usd, UsdGeom

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "dist" / "quicklook"
EXPECTED = {"XL": 5.0, "Indoor": 1.6, "Toy": 0.3}
TOLERANCE = 0.02  # 2 %


def check_package(path: Path) -> list[str]:
    errors = []
    raw = path.read_bytes()
    with zipfile.ZipFile(path) as z:
        infos = z.infolist()
        if not infos or not infos[0].filename.endswith((".usda", ".usdc", ".usd")):
            errors.append("first entry is not the root USD layer")
        for info in infos:
            if info.compress_type != zipfile.ZIP_STORED:
                errors.append(f"{info.filename} is compressed")
            off = info.header_offset
            name_len, extra_len = struct.unpack("<HH", raw[off + 26: off + 30])
            if (off + 30 + name_len + extra_len) % 64:
                errors.append(f"{info.filename} is not 64-byte aligned")
    return errors


def check_stage(path: Path, height: float) -> list[str]:
    errors = []
    stage = Usd.Stage.Open(str(path))
    if UsdGeom.GetStageUpAxis(stage) != UsdGeom.Tokens.y:
        errors.append("stage is not Y-up")
    if abs(UsdGeom.GetStageMetersPerUnit(stage) - 1.0) > 1e-6:
        errors.append("metersPerUnit is not 1")
    box = UsdGeom.BBoxCache(Usd.TimeCode.Default(), ["default", "render"]) \
        .ComputeWorldBound(stage.GetPseudoRoot()).ComputeAlignedRange()
    lo, hi = box.GetMin(), box.GetMax()
    measured = hi[1] - lo[1]
    if abs(measured - height) > height * TOLERANCE:
        errors.append(f"height {measured:.2f} m, expected {height:.2f} m")
    if abs(lo[1]) > 0.01 * height:
        errors.append(f"feet at y={lo[1]:.3f}, expected 0")
    return errors


def main() -> int:
    failed = False
    for name, height in EXPECTED.items():
        path = OUT / f"DinoRush-{name}.usdz"
        if not path.exists():
            print(f"✘ {path.name}: missing")
            failed = True
            continue
        errors = check_package(path) + check_stage(path, height)
        size_mb = path.stat().st_size / 1e6
        if errors:
            failed = True
            print(f"✘ {path.name} ({size_mb:.1f} MB): " + "; ".join(errors))
        else:
            print(f"✔ {path.name} ({size_mb:.1f} MB): valid, {height} m tall, standing on the ground")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
