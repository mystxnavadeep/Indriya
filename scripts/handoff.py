"""Refresh only the generated main-branch log. Run from a full checkout."""
from pathlib import Path
import re
import subprocess

START = "<!-- AUTOLOG:START -->"
END = "<!-- AUTOLOG:END -->"
BOT = "docs: refresh INDRIYA handoff"
FIELDS = ("Agent", "Before", "Why", "How", "Verified", "Next")


def git(*args):
    return subprocess.check_output(["git", *args]).decode("utf-8", "replace").strip()


def clean(value):
    # Do not turn metadata into active Markdown, HTML, mentions or commands.
    value = " ".join(value.split())
    if re.search(r"(?i)(?:sk[-_]|gh[pousr]_|github_pat_|bearer\s+|[a-z0-9_-]{32,}|\S+@\S+\.\S+|(?:password|token|secret|key)\s*[:=])", value):
        return "[sensitive-looking text omitted]"
    return value.replace(chr(96), "'").replace("<", "‹").replace(">", "›")[:260]


def render():
    entries = []
    for sha in git("rev-list", "--first-parent", "--max-count=60", "HEAD").splitlines():
        title = git("show", "-s", "--format=%s", sha)
        files = git("diff-tree", "--root", "--first-parent", "-m", "-r", "--no-commit-id",
                    "--name-only", sha).splitlines()
        if title == BOT and files == ["HANDOFF.md"]:
            continue
        date = git("show", "-s", "--format=%as", sha)
        trailers = git("show", "-s", "--format=%(trailers:only,unfold)", sha)
        notes = {}
        for line in trailers.splitlines():
            key, _, value = line.partition(":")
            if key.title() in FIELDS and value.strip():
                notes[key.title()] = clean(value)
        areas = sorted({f.split("/")[0] for f in files})
        url = "https://github.com/mystxnavadeep/Indriya/commit/" + sha
        count = "1 path" if len(files) == 1 else f"{len(files)} paths"
        lines = [f"### [{sha[:8]}]({url}) · {date}", "", f"`{clean(title)}`", "",
                 f"- Scope — {count} · `{clean(', '.join(areas))}`"]
        for key in FIELDS:
            if key in notes:
                lines.append(f"- {key} — `{notes[key]}`")
        if sha[:8] in {"ed7159b7", "4bf72b2a", "51849ba6", "cdd62cca", "ce1ccec1"}:
            lines.append("- See [project history](#how-the-project-got-here) for context.")
        elif "Why" not in notes:
            lines.append("- Why — No explicit rationale trailer. Check the decision history or diff.")
        if notes and "Verified" not in notes:
            lines.append("- Verification was not recorded in the commit.")
        entries.append("\n".join(lines))
        if len(entries) == 15:
            break
    return "\n\n".join(entries)


def refresh(path):
    original = path.read_text(encoding="utf-8")
    if original.count(START) != 1 or original.count(END) != 1 or original.index(START) > original.index(END):
        raise ValueError("Expected one ordered AUTOLOG marker pair. Preserving handoff.")
    prefix, suffix = original.split(START)[0], original.split(END)[1]
    log = "## Recent changes on main\n\n" + render()
    result = prefix + START + "\n" + log + "\n" + END + suffix
    if result != original:
        path.write_text(result, encoding="utf-8")


if __name__ == "__main__":
    if git("rev-parse", "--is-shallow-repository") == "true":
        raise SystemExit("Fetch full history before updating the handoff.")
    refresh(Path("HANDOFF.md"))
