"""Build and test with local Android SDK tools and a JDK. No downloads."""
from pathlib import Path
import argparse
import os
import shutil
import subprocess
import zipfile

root = Path(__file__).resolve().parent
os.chdir(root)
sdk = Path(os.getenv("ANDROID_SDK_ROOT") or os.getenv("ANDROID_HOME")
           or Path.home() / "AppData/Local/Android/Sdk")
jdk = Path(os.getenv("JAVA_HOME") or "C:/Program Files/Android/Android Studio/jbr")
platform = sdk / "platforms/android-36/android.jar"
bt = sdk / "build-tools/36.0.0"
java = jdk / "bin/java"
javac = jdk / "bin/javac"
build = root / "build"
classes = build / "classes"
output = build / "ZD3.apk"
keystore = Path.home() / ".android/debug.keystore"


def run(*args):
    subprocess.run([str(arg) for arg in args], check=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--unsigned", action="store_true",
                        help="Stop after tests and alignment, before accessing a keystore")
    args = parser.parse_args()
    for subdir in ["classes", "gen", "tests", "dex"]:
        folder = build / subdir
        if folder.exists():
            shutil.rmtree(folder)
        folder.mkdir(parents=True)
    aapt = bt / "aapt2"
    run(aapt, "compile", "--dir", "res", "-o", "build/res.zip")
    run(aapt, "link", "-I", platform, "--manifest", "AndroidManifest.xml",
        "--java", "build/gen", "-o", "build/resources.apk", "build/res.zip")
    sources = [*Path("src").glob("*.java"), *(build / "gen").rglob("*.java")]
    run(javac, "--release", "8", "-encoding", "UTF-8", "-classpath", platform,
        "-d", classes, *sources)
    run(javac, "--release", "8", "-encoding", "UTF-8", "-classpath", classes,
        "-d", "build/tests", *Path("test").glob("*.java"))
    test_path = os.pathsep.join([str(classes), "build/tests"])
    run(java, "-cp", test_path, "io.jason.zd3remote.KeyTest")
    run(java, "-cp", test_path, "io.jason.zd3remote.SlideTest")
    run(jdk / "bin/jar", "cf", "build/classes.jar", "-C", classes, ".")
    run(java, "-cp", bt / "lib/d8.jar", "com.android.tools.r8.D8", "--release", "--min-api", "26",
        "--lib", platform, "--output", "build/dex", "build/classes.jar")
    with zipfile.ZipFile("build/resources.apk", "a") as apk:
        apk.write("build/dex/classes.dex", "classes.dex", compress_type=zipfile.ZIP_DEFLATED)
    run(bt / "zipalign", "-f", "4", "build/resources.apk", "build/aligned.apk")
    if args.unsigned:
        run(bt / "zipalign", "-c", "4", "build/aligned.apk")
        print(build / "aligned.apk")
        return

    signing_key = keystore if keystore.exists() else root / "debug.keystore"
    if not signing_key.exists():
        run(jdk / "bin/keytool", "-genkeypair", "-keystore", signing_key,
            "-storepass", "android", "-keypass", "android", "-alias", "androiddebugkey",
            "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000",
            "-dname", "CN=Android Debug,O=Android,C=US")
    signer = [java, "-jar", bt / "lib/apksigner.jar"]
    run(*signer, "sign", "--ks", signing_key, "--ks-key-alias", "androiddebugkey",
        "--ks-pass", "pass:android", "--out", output, "build/aligned.apk")
    run(*signer, "verify", "--verbose", output)
    run(bt / "zipalign", "-c", "4", output)
    print(output)


if __name__ == "__main__":
    main()
