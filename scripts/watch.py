"""Rebuild Pondera after saves while one scrcpy process owns the mirror."""

import os
from pathlib import Path
import subprocess
import sys
import time

PROJECT_FILES = (
    Path("app/build.gradle.kts"),
    Path("build.gradle.kts"),
    Path("gradle.properties"),
    Path("settings.gradle.kts"),
    Path("gradle/libs.versions.toml"),
    Path("gradle/wrapper/gradle-wrapper.properties"),
)
POLL_SECONDS = 0.3


def snapshot():
    """Record source and configuration changes without watching build output."""
    files = {}
    for path in (*PROJECT_FILES, *Path("app/src").rglob("*")):
        if any(part.startswith(".") for part in path.parts) or path.name.endswith("~"):
            continue
        try:
            if path.is_file():
                stat = path.stat()
                files[path] = (stat.st_mtime_ns, stat.st_size, stat.st_ino)
        except FileNotFoundError:
            # Editors may replace a file while it is being scanned.
            pass
    return files


def watch(serial):
    """Coalesce saves, serialize deployments, and reuse the same mirror."""
    deploy = ["bash", "-c", 'deploy_app "$@"', "pondera-watch", os.environ["ADB"], serial]
    mirror = None
    last_attempt = snapshot()
    previous = last_attempt

    def rebuild():
        """Keep watching after a failed build or USB deployment."""
        success = subprocess.run(deploy).returncode == 0
        if not success:
            print("Update failed. Fix the error and save again to retry.", file=sys.stderr, flush=True)
        return success

    try:
        print("Watching Pondera sources. Press Ctrl+C to stop.", flush=True)
        deployed = rebuild()
        while mirror is None or mirror.poll() is None:
            if deployed and mirror is None:
                mirror = subprocess.Popen(["scrcpy", "--serial", serial, "--window-title", "Pondera"])

            time.sleep(POLL_SECONDS)
            current = snapshot()
            # A stable sample delays builds until a burst of editor saves has settled.
            if current != last_attempt and current == previous:
                print("\nChanges detected. Rebuilding Pondera…", flush=True)
                last_attempt = current
                deployed = rebuild()
            previous = current

        return mirror.returncode
    except KeyboardInterrupt:
        return 0
    finally:
        if mirror is not None and mirror.poll() is None:
            mirror.terminate()
            try:
                mirror.wait(timeout=3)
            except subprocess.TimeoutExpired:
                mirror.kill()
                mirror.wait()


if __name__ == "__main__":
    sys.exit(watch(sys.argv[1]))
