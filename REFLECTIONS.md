# Reflections

Lessons from past work on this fork.

## 2027-01-01: a required check has to run on every pull request

The `build` check is required on `master`, but the pull request workflow skipped some files, including the README. A pull request touching only those files would never report the check and could not merge. [Pull request #1](https://github.com/Danathar/Hydraulic/pull/1) removed the skip list.

Lesson: do not add path filters to `.github/workflows/pullrequest.yml` while `build` is required.
