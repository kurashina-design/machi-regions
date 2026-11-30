#!/usr/bin/env bash
# Build the sdist and, from it, the wheel. Verify the wheel's bundled files, install it into a
# new virtual environment, run the shared API tests against it, and type-check a consumer
# with mypy --strict.
# Used by .github/workflows/ci.yml and docker-compose.yml. Run from the repository root.
set -euo pipefail

output="${1:?usage: scripts/ci/python-package.sh OUTPUT_DIRECTORY}"
python="${PYTHON:-python}"

"$python" --version
"$python" -m venv "$output/python-build"
build_python="$output/python-build/bin/python"
"$build_python" -m pip install --quiet "build==1.4.4"
# Without --sdist or --wheel, build makes the sdist first and then the wheel from that sdist,
# so a file missing from the sdist fails here.
"$build_python" -m build --outdir "$output/python-packages" ./python

wheels=("$output"/python-packages/*.whl)
sdists=("$output"/python-packages/*.tar.gz)
if [ "${#wheels[@]}" -ne 1 ] || [ "${#sdists[@]}" -ne 1 ]; then
  echo "Expected exactly one wheel and one sdist in $output/python-packages" >&2
  exit 1
fi
"$python" scripts/verify_package_data.py "${wheels[0]}"

"$python" -m venv "$output/python-consumer"
consumer_python="$output/python-consumer/bin/python"
"$consumer_python" -m pip install --no-deps --no-index "${wheels[0]}"
"$consumer_python" -m unittest discover -s python/tests

# Type-check a consumer against the installed wheel, not python/src.
"$consumer_python" -m pip install --quiet "mypy==1.19.1"
(cd python/tests && "$consumer_python" -m mypy --strict --no-incremental public_types.py)
