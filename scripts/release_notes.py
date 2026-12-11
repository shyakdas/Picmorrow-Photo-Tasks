"""Drafts release notes from the pull requests merged into the current branch since the last v* tag.

    python3 scripts/release_notes.py --version 1.1.0 \
        --play-out fastlane/metadata/android/en-US/changelogs/default.txt \
        --markdown-out "$RUNNER_TEMP/notes.md"

Reads PR titles from merge commits ("Merge pull request #12 from ..." with the title as the body) and
squash commits ("feat(x): title (#12)"). The Play "What's new" text keeps only user-facing changes
(feat and fix), newest first, and stays under Play's 500 characters; the Markdown lists every PR for the release PR.
Both are drafts: edit them on the release branch before approving the release.
"""

from __future__ import annotations

import argparse
import re
import subprocess
from pathlib import Path

PLAY_LIMIT = 500
MERGE_SUBJECT = re.compile(r"^Merge pull request #(\d+) from ")
SQUASH_SUBJECT = re.compile(r"^(.*) \(#(\d+)\)$")
CONVENTIONAL = re.compile(r"^(?P<type>\w+)(?:\([^)]*\))?!?:\s*(?P<text>.+)$")
FALLBACK_PLAY_NOTE = "Bug fixes and improvements."


def git(*args: str) -> str:
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


def last_tag() -> str | None:
    result = subprocess.run(
        ["git", "describe", "--tags", "--abbrev=0", "--match", "v*"],
        capture_output=True,
        text=True,
        check=False,
    )
    return result.stdout.strip() or None


def merged_pull_requests(since: str | None) -> list[tuple[int, str]]:
    """(number, title) for each PR merged on the first-parent line since [since], oldest first."""
    revision = f"{since}..HEAD" if since else "HEAD"
    log = git("log", "--first-parent", "--reverse", "--format=%s%x1f%b%x1e", revision)
    pulls = []
    for entry in filter(None, (chunk.strip("\n") for chunk in log.split("\x1e"))):
        subject, _, body = entry.partition("\x1f")
        if match := MERGE_SUBJECT.match(subject):
            title = next((line.strip() for line in body.splitlines() if line.strip()), "")
            pulls.append((int(match.group(1)), title or subject))
        elif match := SQUASH_SUBJECT.match(subject):
            pulls.append((int(match.group(2)), match.group(1)))
    return pulls


def play_line(title: str) -> str | None:
    """A user-facing sentence for a feat or fix PR title, or None for anything else."""
    match = CONVENTIONAL.match(title)
    if not match or match.group("type") not in ("feat", "fix"):
        return None
    text = match.group("text").strip().rstrip(".")
    return f"• {text[0].upper()}{text[1:]}."


def play_notes(pulls: list[tuple[int, str]]) -> str:
    """Newest changes first, as many as fit in Play's limit."""
    lines: list[str] = []
    for _, title in reversed(pulls):
        line = play_line(title)
        if line and len("\n".join([*lines, line])) <= PLAY_LIMIT:
            lines.append(line)
    return "\n".join(lines) or FALLBACK_PLAY_NOTE


def markdown_notes(version: str, since: str | None, pulls: list[tuple[int, str]], play: str) -> str:
    scope = f"since {since}" if since else "so far (no earlier v* tag)"
    listed = "\n".join(f"- {title} (#{number})" for number, title in pulls) or "- No merged pull requests found."
    return (
        f"Release v{version}. Pull requests merged {scope}:\n\n{listed}\n\n"
        f'Draft Play Store "What\'s new" (fastlane/metadata/android/en-US/changelogs/default.txt), '
        f"edit it on this branch before approving:\n\n```\n{play}\n```\n"
    )


def main() -> None:
    parser = argparse.ArgumentParser(description="Draft release notes from merged pull requests.")
    parser.add_argument("--version", required=True)
    parser.add_argument("--play-out", type=Path, required=True)
    parser.add_argument("--markdown-out", type=Path, required=True)
    args = parser.parse_args()

    since = last_tag()
    pulls = merged_pull_requests(since)
    play = play_notes(pulls)
    args.play_out.write_text(play + "\n", encoding="utf-8")
    args.markdown_out.write_text(markdown_notes(args.version, since, pulls, play), encoding="utf-8")
    print(f"{len(pulls)} pull requests since {since or 'the start'}")


if __name__ == "__main__":
    main()
