"""Check every file in .github/workflows/ against two rules (issue #18).

Rule 1: every outside action is locked to a full commit, with its version in a
comment on the same line. A docker:// image is locked to a sha256 digest. An
action in this repository (./...) is not an outside action.

Rule 2: every workflow states its permissions at the top and grants no write
access there. Write access is given only on the job that needs it.
"""

import pathlib
import re
import sys

import yaml

RULE_1 = "rule 1 (actions are locked to a full commit, with a version comment)"
RULE_2 = "rule 2 (permissions are stated at the top, with no write access there)"

PINNED_ACTION = re.compile(r"[^@\s]+@[0-9a-fA-F]{40}")
PINNED_IMAGE = re.compile(r"docker://[^@\s]+@sha256:[0-9a-fA-F]{64}")
# A version has at least one digit, as in "# v7.0.0" or "# master-48".
VERSION_COMMENT = re.compile(r"(^|\s)#.*\d")


def values(node, key):
    """All values of a key in a YAML mapping, including repeated keys."""
    if not isinstance(node, yaml.MappingNode):
        return []
    return [value for name, value in node.value if name.value == key]


def check_uses(node, lines):
    """Return what is wrong with one "uses" entry, or None."""
    if not isinstance(node, yaml.ScalarNode):
        return "uses is not a single value"
    action = node.value
    if action.startswith("./"):
        return None
    pattern = PINNED_IMAGE if action.startswith("docker://") else PINNED_ACTION
    if not pattern.fullmatch(action):
        return f"{action} is not locked to a full commit or image digest"
    end = node.end_mark
    one_line = node.start_mark.line == end.line
    if not one_line or not VERSION_COMMENT.search(lines[end.line][end.column:]):
        return f"{action} has no version comment on its line"
    return None


def check_permissions(node):
    """Return what is wrong with the top-level "permissions", or None."""
    if isinstance(node, yaml.ScalarNode) and node.value == "read-all":
        return None
    if not isinstance(node, yaml.MappingNode):
        return "permissions at the top must be read-all or a list of scopes"
    for scope, access in node.value:
        if not isinstance(access, yaml.ScalarNode) or access.value not in ("read", "none"):
            return f"permissions at the top may only grant read or none, not for {scope.value}"
    return None


def check_file(path):
    """Return one message for each broken rule in a workflow file."""
    try:
        text = path.read_text(encoding="utf-8")
        root = yaml.compose(text, Loader=yaml.SafeLoader)
    except (UnicodeDecodeError, yaml.YAMLError) as error:
        return [f"{path}: cannot be read as YAML, so neither rule can be checked: {error}"]
    lines = text.split("\n")
    problems = []

    permissions = values(root, "permissions")
    if not permissions:
        problems.append(f"{path}: {RULE_2}: no permissions at the top")
    for node in permissions:
        problem = check_permissions(node)
        if problem:
            problems.append(f"{path}: {RULE_2}: {problem}")

    for jobs in values(root, "jobs"):
        if not isinstance(jobs, yaml.MappingNode):
            continue
        for _, job in jobs.value:
            # A job can call a reusable workflow, or run steps that use actions.
            users = [job]
            for steps in values(job, "steps"):
                if isinstance(steps, yaml.SequenceNode):
                    users += steps.value
            for user in users:
                for node in values(user, "uses"):
                    problem = check_uses(node, lines)
                    if problem:
                        line = node.start_mark.line + 1
                        problems.append(f"{path}:{line}: {RULE_1}: {problem}")
    return problems


def check_directory(directory):
    """Return the messages for every workflow file in a directory."""
    files = sorted(p for p in directory.iterdir() if p.suffix in (".yml", ".yaml"))
    if not files:
        return [f"{directory}: no workflow files found"]
    return [problem for path in files for problem in check_file(path)]


def main():
    problems = check_directory(pathlib.Path(".github/workflows"))
    for problem in problems:
        print(problem)
    if problems:
        sys.exit(1)
    print("All workflows follow both rules.")


if __name__ == "__main__":
    main()
