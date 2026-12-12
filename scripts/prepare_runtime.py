#!/usr/bin/env python3
"""Brand an Amethyst Android source checkout as Copper Client without altering runtime code."""
import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("usage: prepare_runtime.py <amethyst-checkout>")

engine = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
app = engine / "app_pojavlauncher"
gradle = app / "build.gradle"
manifest = app / "src/main/AndroidManifest.xml"
strings = app / "src/main/res/values/strings.xml"
icon_source = repo / "app/src/main/res/drawable/ic_copper.xml"
icon_target = app / "src/main/res/drawable/ic_copper.xml"

text = gradle.read_text()
replacements = {
    'applicationId "org.angelauramc.amethyst"': 'applicationId "com.copper.client"',
    '"Amethyst (Debug)"': '"Copper Client (Debug)"',
    '"Amethyst"': '"Copper Client"',
}
for old, new in replacements.items():
    if old not in text:
        raise SystemExit(f"Expected upstream branding token missing: {old}")
    text = text.replace(old, new)
text = text.replace("org.angelauramc.amethyst", "com.copper.client")
text = text.replace("compileSdk = 37", "compileSdk = 36")
gradle.write_text(text)

manifest_text = manifest.read_text()
manifest_text = manifest_text.replace('android:icon="@mipmap/ic_launcher"', 'android:icon="@drawable/ic_copper"')
manifest_text = manifest_text.replace('android:roundIcon="@mipmap/ic_launcher_round"', 'android:roundIcon="@drawable/ic_copper"')
if '@drawable/ic_copper' not in manifest_text:
    raise SystemExit("Copper icon manifest patch did not apply")
manifest.write_text(manifest_text)

strings_text = strings.read_text().replace("Amethyst", "Copper Client")
strings.write_text(strings_text)

if not icon_source.exists():
    raise SystemExit(f"Copper icon not found at {icon_source}")
icon_target.parent.mkdir(parents=True, exist_ok=True)
icon_target.write_bytes(icon_source.read_bytes())

print("Copper branding applied. Amethyst runtime source and license notices remain intact.")
