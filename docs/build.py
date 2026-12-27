"""Builds the user guide as HTML. Usage: python3 docs/build.py <work directory>

The result is in <work directory>/html. The required packages are installed into the work directory,
nothing is changed in the Python installation.
"""

import os
import shutil
import subprocess
import sys
from pathlib import Path

SOURCE = Path(__file__).resolve().parent


def install_packages(directory: Path) -> None:
    requirements = SOURCE / "requirements.txt"
    installed = directory / "installed.txt"
    expected = f"{sys.version}\n{requirements.read_text()}"
    if installed.exists() and installed.read_text() == expected:
        return
    shutil.rmtree(directory, ignore_errors=True)
    subprocess.run(
        [sys.executable, "-m", "pip", "install", "--quiet", "--disable-pip-version-check",
         "--target", directory, "--requirement", requirements],
        check=True)
    installed.write_text(expected)


def main() -> None:
    if sys.version_info < (3, 13):
        sys.exit("Python 3.13 or newer is required to build the user guide")
    work = Path(sys.argv[1]).resolve()
    packages = work / "packages"
    install_packages(packages)
    result = subprocess.run(
        [sys.executable, "-m", "sphinx", "--fail-on-warning", "--keep-going", "--quiet",
         "--doctree-dir", work / "doctrees", SOURCE, work / "html"],
        env={**os.environ, "PYTHONPATH": str(packages)})
    sys.exit(result.returncode)


if __name__ == "__main__":
    main()
