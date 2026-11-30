#!/usr/bin/env python3
"""
apply_vibe_patches.py - Deterministic overlay & patch installer for Vibe Telegram.

Usage:
    python3 scripts/apply_vibe_patches.py /path/to/Telegram-FOSS
"""

import os
import shutil
import subprocess
import sys
from pathlib import Path


def copy_overlay(overlay_root: Path, target_root: Path) -> int:
    copied = 0
    for src in overlay_root.rglob("*"):
        if src.is_dir():
            continue
        rel = src.relative_to(overlay_root)
        dst = target_root / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(src, dst)
        copied += 1
    return copied


def apply_patches(patches_dir: Path, target_root: Path) -> int:
    patch_files = sorted(patches_dir.glob("*.patch"))
    if not patch_files:
        raise RuntimeError(f"No .patch files found in {patches_dir}")

    for patch in patch_files:
        print(f"[Vibe] Checking {patch.name} ...")
        chk = subprocess.run(
            ["git", "apply", "--check", "--whitespace=nowarn", str(patch)],
            cwd=str(target_root),
            capture_output=True,
            text=True,
        )
        if chk.returncode != 0:
            raise RuntimeError(f"Patch check failed for {patch.name}:\n{chk.stderr}")

        print(f"[Vibe] Applying {patch.name} ...")
        res = subprocess.run(
            ["git", "apply", "--whitespace=nowarn", str(patch)],
            cwd=str(target_root),
            capture_output=True,
            text=True,
        )
        if res.returncode != 0:
            raise RuntimeError(f"Patch apply failed for {patch.name}:\n{res.stderr}")
    return len(patch_files)


def main() -> None:
    if len(sys.argv) < 2:
        print("Usage: python3 scripts/apply_vibe_patches.py <telegram_foss_dir>")
        sys.exit(1)

    repo_root = Path(__file__).resolve().parent.parent
    target_root = Path(sys.argv[1]).resolve()

    if not (target_root / "TMessagesProj").is_dir():
        raise RuntimeError(f"Target directory does not look like Telegram-FOSS: {target_root}")

    n_files = copy_overlay(repo_root / "overlay", target_root)
    print(f"[Vibe] Copied {n_files} modular Vibe overlay files into {target_root}")

    n_patches = apply_patches(repo_root / "patches", target_root)
    print(f"[Vibe] Successfully applied all {n_patches} unified patches!")


if __name__ == "__main__":
    main()
