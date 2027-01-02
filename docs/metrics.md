# Pull request metrics

This page says how to measure whether pull requests to this fork are accepted. The numbers are read from GitHub when you look; nothing in the repository collects or stores them.

## Acceptance rate

    acceptance rate = merged / (merged + closed without merging)

Open pull requests are left out because they have no outcome yet. No target or threshold is set.

## Where to see the numbers

- [Merged pull requests](https://github.com/Danathar/Hydraulic/pulls?q=is%3Apr+is%3Amerged)
- [Closed without merging](https://github.com/Danathar/Hydraulic/pulls?q=is%3Apr+is%3Aclosed+is%3Aunmerged)
- [Open pull requests](https://github.com/Danathar/Hydraulic/pulls?q=is%3Apr+is%3Aopen)
- [Recent activity](https://github.com/Danathar/Hydraulic/pulse)

To count only a period, add a filter such as `closed:>=2027-01-01` to the search.

## Reading the result

A merged pull request passed the checks the repository requires. It does not show that the change was tried in the game. A high acceptance rate is not evidence that characters look or move correctly on a Bedrock device.
