#!/usr/bin/env bash
# Build the wheel, verify its bundled files, install it into a new virtual environment,
# and run the shared API tests against the installed package.
# Used by .github/workflows/ci.yml and docker-compose.yml. Run from the repository root.
set -euo pipefail

output="${1:?usage: scripts/ci/python-package.sh OUTPUT_DIRECTORY}"
python="${PYTHON:-python}"

"$python" --version
"$python" -m pip wheel --no-deps --wheel-dir "$output/python-packages" ./python

wheels=("$output"/python-packages/*.whl)
if [ "${#wheels[@]}" -ne 1 ]; then
  echo "Expected exactly one wheel in $output/python-packages" >&2
  exit 1
fi
"$python" scripts/verify_package_data.py "${wheels[0]}"

"$python" -m venv "$output/python-consumer"
consumer_python="$output/python-consumer/bin/python"
"$consumer_python" -m pip install --no-deps --no-index "${wheels[0]}"
"$consumer_python" -m unittest discover -s python/tests
