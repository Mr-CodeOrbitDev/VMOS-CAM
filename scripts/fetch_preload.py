"""Downloads the app NestBox puts in every machine into app/src/main/assets/guest/common,
builds the VDashboard launcher, and adjusts the setup screen.

  CPU Info  (Apache-2.0, github.com/kamgurgul/cpu-info, F-Droid's build): device information

Usage: python3 scripts/fetch_preload.py
"""
import hashlib
import os
import subprocess
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "../app/src/main/assets/guest/common/system/product/app")
APPS = [
    ("CpuInfo", "https://f-droid.org/repo/com.kgurgul.cpuinfo_60700.apk",
     "add5b106513c85c99689134959f1ed522bbd9ef54478d9e522b7d5658b33849d"),
]
for name, url, sha in APPS:
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    data = urllib.request.urlopen(req, timeout=60).read()
    if hashlib.sha256(data).hexdigest() != sha:
        raise SystemExit(name + ": unexpected contents")
    folder = os.path.join(OUT, name)
    os.makedirs(folder, exist_ok=True)
    open(os.path.join(folder, name + ".apk"), "wb").write(data)
    print(name, len(data), "bytes")

subprocess.run(["bash", os.path.join(HERE, "build_dashboard.sh"), os.environ["ANDROID_HOME"]], check=True)

# The 32-process limit came with Android 12 (API 31): older phones must not be blocked on that step.
setup = os.path.join(HERE, "../app/src/main/java/app/nestbox/ui/screens/SetupScreen.kt")
code = open(setup, encoding="utf-8").read()
old = "else done[c.key] == true }"
new = 'else done[c.key] == true || (c.key == "processes" && android.os.Build.VERSION.SDK_INT < 31) }'
if code.count(old) != 1:
    raise SystemExit("SetupScreen.kt: line to change not found")
open(setup, "w", encoding="utf-8", newline="\n").write(code.replace(old, new))
print("patched SetupScreen.kt")
