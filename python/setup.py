"""Bundle the shared data, license, and attribution files when building the package.

A source distribution is identified by the PKG-INFO file that every sdist has at its top level.
There, the bundled copies are used. Anywhere else, the originals at the repository root are
required and copied every time, so a stale copy can never be packaged.
"""

from pathlib import Path
from shutil import copyfile

from setuptools import setup

project = Path(__file__).resolve().parent
package = project / "src" / "machi_regions"
repository = project.parent
# Each original and the places it is copied to. Files in the project directory are
# packaged through license-files in pyproject.toml.
copies = {
    repository / "data" / "regions.json": [package / "regions.json"],
    repository / "data" / "search-aliases.json": [package / "search-aliases.json"],
    repository / "NOTICE": [package / "NOTICE", project / "NOTICE"],
    repository / "LICENSE": [project / "LICENSE"],
    repository / "LICENSING.md": [project / "LICENSING.md"],
}

# Do not decide this from data/ itself: a missing data/ must be an error, not an sdist.
in_sdist = (project / "PKG-INFO").is_file()
for original, destinations in copies.items():
    for bundled in destinations:
        if in_sdist:
            if not bundled.is_file() or bundled.stat().st_size == 0:
                raise FileNotFoundError(
                    f"{bundled.relative_to(project)} is missing from the source distribution."
                )
        else:
            if not original.is_file():
                raise FileNotFoundError(f"{original} is required to build from the repository.")
            copyfile(original, bundled)

setup()
