"""Run the per-language examples of the website and keep the example pages in sync with them.

Each example in site/snippets has one file per language (.mjs, .py, .java) and the output all
three must print (.out). The last section of site/content/{en,ja}/examples/<name>.md shows them.

    python3 scripts/site_snippets.py check --java-classpath CP   # run all and compare (CI)
    python3 scripts/site_snippets.py write --java-classpath CP   # run all, then update .out and pages

Node.js needs nodejs/ built (npm run build). Java needs the classpath of the built library and
its dependencies, for example from `mvn dependency:build-classpath`. Java snippets are the body
of a main method: their import lines are moved to the top of a generated class.
"""

import argparse
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
SNIPPETS = ROOT / "site" / "snippets"
CONTENT = ROOT / "site" / "content"
HEADINGS = {"en": ("## In each language", "Output:"), "ja": ("## 各言語で", "出力:")}
LANGUAGES = (("mjs", "js", "Node.js"), ("py", "python", "Python"), ("java", "java", "Java"))
UTF8 = {"PYTHONIOENCODING": "utf-8", "LC_ALL": "C.UTF-8", "LANG": "C.UTF-8"}


def names():
    return sorted(path.stem for path in SNIPPETS.glob("*.mjs"))


def run(command, cwd, env=None):
    result = subprocess.run(command, cwd=cwd, env={**os.environ, **UTF8, **(env or {})},
                            capture_output=True, text=True, encoding="utf-8")
    if result.returncode != 0:
        raise RuntimeError(f"{' '.join(map(str, command))} failed:\n{result.stdout}{result.stderr}")
    return result.stdout


def run_node(name, work):
    # Inside nodejs/, the package name resolves to the built package through self-reference.
    script = ROOT / "nodejs" / f".snippet-{name}.mjs"
    shutil.copyfile(SNIPPETS / f"{name}.mjs", script)
    try:
        return run(["node", script.name], ROOT / "nodejs")
    finally:
        script.unlink()


def run_python(name, work):
    package = work / "python" / "machi_regions"
    if not package.exists():
        # The package reads its data next to its modules, as the built wheel does.
        shutil.copytree(ROOT / "python" / "src" / "machi_regions", package,
                        ignore=shutil.ignore_patterns("__pycache__"))
        for data in ("data/regions.json", "data/search-aliases.json", "NOTICE"):
            shutil.copyfile(ROOT / data, package / Path(data).name)
    return run([sys.executable, str(SNIPPETS / f"{name}.py")], work, {"PYTHONPATH": str(work / "python")})


def java_class(source):
    imports = [line for line in source.splitlines() if line.startswith("import ")]
    body = [line for line in source.splitlines() if not line.startswith("import ")]
    return "\n".join([
        *imports,
        "",
        "public class Snippet {",
        "  public static void main(String[] args) throws Exception {",
        *(f"    {line}" if line else "" for line in body),
        "  }",
        "}",
        "",
    ])


def run_java(name, work, classpath, java):
    folder = work / "java" / name
    folder.mkdir(parents=True)
    (folder / "Snippet.java").write_text(java_class((SNIPPETS / f"{name}.java").read_text(encoding="utf-8")),
                                         encoding="utf-8")
    run(["javac", "--release", "8", "-Xlint:-options", "-encoding", "UTF-8", "-cp", classpath,
         "Snippet.java"], folder)
    return run([java, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp",
                os.pathsep.join([".", classpath]), "Snippet"], folder)


def outputs(classpath, java):
    """Return {name: output}, after checking that all three languages print the same."""
    problems, results = [], {}
    with tempfile.TemporaryDirectory() as temporary:
        work = Path(temporary)
        for name in names():
            printed = {
                "Node.js": run_node(name, work),
                "Python": run_python(name, work),
                "Java": run_java(name, work, classpath, java),
            }
            for language, text in printed.items():
                if text != printed["Node.js"]:
                    problems.append(f"{name}: {language} prints\n{text}Node.js prints\n{printed['Node.js']}")
            results[name] = printed["Node.js"]
    return problems, results


def section(name, locale, output):
    heading, output_label = HEADINGS[locale]
    lines = [heading, "", "::code-group", ""]
    for extension, language, label in LANGUAGES:
        code = (SNIPPETS / f"{name}.{extension}").read_text(encoding="utf-8").rstrip("\n")
        lines += [f"```{language} [{label}]", code, "```", ""]
    lines += ["::", "", output_label, "", "```text", output.rstrip("\n"), "```", ""]
    return "\n".join(lines)


def page(name, locale, output):
    """Return the page with its last section replaced by the snippets."""
    path = CONTENT / locale / "examples" / f"{name}.md"
    text = path.read_text(encoding="utf-8")
    heading = HEADINGS[locale][0]
    start = text.find(f"\n{heading}\n")
    kept = text if start < 0 else text[: start + 1]
    return path, kept.rstrip("\n") + "\n\n" + section(name, locale, output)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("command", choices=("check", "write"))
    parser.add_argument("--java-classpath", required=True,
                        help="the built machi-regions JAR and its dependencies, separated by the path separator")
    parser.add_argument("--java", default="java", help="the java command that runs the examples (javac compiles for Java 8)")
    args = parser.parse_args()

    classpath = os.pathsep.join(str(Path(entry).resolve()) for entry in args.java_classpath.split(os.pathsep))
    problems, results = outputs(classpath, args.java)
    for name, output in results.items():
        expected = SNIPPETS / f"{name}.out"
        if args.command == "write" and not problems:
            expected.write_text(output, encoding="utf-8")
        elif not expected.exists() or expected.read_text(encoding="utf-8") != output:
            problems.append(f"{name}: the output differs from {expected.name}:\n{output}")
        for locale in HEADINGS:
            path, text = page(name, locale, output)
            if args.command == "write" and not problems:
                path.write_text(text, encoding="utf-8")
            elif path.read_text(encoding="utf-8") != text:
                problems.append(f"{path.relative_to(ROOT)} is out of date: run `site_snippets.py write`")
    for problem in problems:
        print(problem, file=sys.stderr)
    if problems:
        return 1
    print(f"{len(results)} examples print the same in Node.js, Python and Java")
    return 0


if __name__ == "__main__":
    sys.exit(main())
