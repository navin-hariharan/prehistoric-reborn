<div align="center">

<img src="branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# Releasing Prehistoric Reborn

Every push to `main` builds the mod for every loader and Minecraft version, then **asks you** whether to publish it
as an **alpha**, a **beta** or a full **release**. Nothing is published until you approve. Other branches and pull
requests only build (the jars are downloadable from the run's page for 14 days).

| Workflow | Runs on | Does |
|:--|:--|:--|
| [`build.yml`](../.github/workflows/build.yml) | pull requests, pushes to any branch except `main` | builds all jars, runs the checks, keeps the jars as a run artifact |
| [`release.yml`](../.github/workflows/release.yml) | pushes to `main`, or by hand (Actions -> Release -> Run workflow) | builds all jars, then waits for you to pick alpha / beta / release |
| [`publish.yml`](../.github/workflows/publish.yml) | called by `release.yml` once per channel | after your approval: final build, tag, GitHub release, CurseForge (+ Modrinth) uploads |

## Versions and file names

`mod_version` in [`mod.properties`](../mod.properties) is the base version, e.g. `1.5.0`.

| You approve | Version | Git tag | GitHub | CurseForge / Modrinth |
|:--|:--|:--|:--|:--|
| `alpha` | `1.5.0-alpha.N` | `v1.5.0-alpha.N` | pre-release | Alpha |
| `beta` | `1.5.0-beta.N` | `v1.5.0-beta.N` | pre-release | Beta |
| `release` | `1.5.0` | `v1.5.0` | latest release | Release |

- **N** is counted from the git tags, separately for alpha and beta, and starts at 1 again for every new base
  version (`v1.5.0-beta.3` exists -> the next beta is `1.5.0-beta.4`).
- Once `1.5.0` is released, the next push automatically offers `1.5.1-alpha.1`, `1.5.1-beta.1` and `1.5.1`; the full
  release writes `mod_version=1.5.1` back to `main`. To start a minor or major version, raise `mod_version` yourself
  (or run the workflow by hand with a bump). An alpha / beta line that is already tagged (e.g. `v1.6.0-beta.2`)
  is continued until it has its full release.
- Every jar is named `prehistoricreborn-mc<minecraft>-<version>-<loader>.jar`, e.g.
  `prehistoricreborn-mc1.21.1-1.5.0-beta.3-neoforge.jar`. On CurseForge each file is shown as
  `mc1.21.1-1.5.0-beta.3-neoforge`. Local builds without a channel are `...-1.5.0-dev-<loader>.jar`.

`python3 tools/release/version.py plan` shows what the next release would be called;
`python3 tools/release/dry_run.py --channel beta` rehearses a whole release (version, tag, GitHub assets, every
CurseForge upload and the notes) without touching anything.

## Publishing a release

1. Push to `main` (or merge a pull request).
2. Open **Actions -> Release** and the new run. When the build is done the run shows **Waiting** and a yellow
   banner: **Review deployments**. The run's summary lists the exact version each choice would publish, and the
   job names show it too (`publish-beta / approve 1.5.1-beta.1`).
3. Click **Review deployments**, tick **exactly one** of `alpha`, `beta` or `release`, optionally add a comment, and
   press **Approve and deploy**.
4. That channel's jobs run:
   - `release`: rebuilds every jar with the final version, writes the release notes, tags the commit `v<version>`
     and creates one GitHub release named `Prehistoric Reborn <version>` with all the jars.
     For a full release it first moves `CHANGELOG.md`'s `[Unreleased]` into the new version's section and commits it
     to `main` (`chore(release): v1.5.1 [skip ci]`; the tag points at that commit). Alpha and beta leave
     `CHANGELOG.md` alone and use the `[Unreleased]` entries as their notes.
   - `upload mc1.21.1-...-<loader>`: one job per jar, uploading it to CurseForge (and Modrinth) with its loader,
     Minecraft version, Java version, release type and dependencies.
   - `finish`: withdraws the two choices you did not tick. The run then shows as **Cancelled** - that is expected; the
     release itself is listed in the `release` job's summary.
5. **Don't want to publish this push?** Ignore the run (or reject all three). The next push to `main` withdraws the
   older run's pending choices automatically.

If you accidentally approve two channels, only the first one publishes; the other notices that this run already
released and does nothing. If an upload fails (e.g. CurseForge was down), use **Re-run failed jobs** on the run:
the release step recognises its own tag and only finishes what is missing.

**Release without a push:** Actions -> Release -> **Run workflow** on `main`, pick the channel and optionally a
version bump (`patch` / `minor` / `major`, committed to `main`). It still waits for your approval of that channel.

## One-time setup on GitHub

You only do this once. All of it is in the repository's **Settings**.

### 1. Three environments with you as the approver

For each of `alpha`, `beta` and `release`:

1. **Settings -> Environments -> New environment**, name it exactly `alpha` (then `beta`, then `release`),
   **Configure environment**.
2. Tick **Required reviewers**, add yourself (your GitHub user name), and leave **Prevent self-review**
   **unticked** (you approve your own pushes).
3. Optional: **Deployment branches and tags -> Selected branches and tags -> Add rule**: `main`.
4. **Save protection rules**.

Without the required reviewer an environment does not wait: every push would publish all three channels at once
(only the first would actually publish, but you would not get to choose). Required reviewers are free on public
repositories; private repositories need a paid GitHub plan for them.

### 2. CurseForge token (and project ID)

1. Create a token at **https://authors.curseforge.com/#/api-tokens** (CurseForge -> Authors -> API tokens ->
   Generate token). Copy it.
2. **Settings -> Secrets and variables -> Actions -> Secrets -> New repository secret**:
   name `CURSEFORGE_TOKEN`, value: the token.
3. The CurseForge project ID defaults to **1848867** (https://authors.curseforge.com/#/projects/1848867). To use
   another project: **Variables -> New repository variable** `CURSEFORGE_ID`.

Without `CURSEFORGE_TOKEN` the GitHub release is still made and the upload jobs only print a warning.

### 3. Modrinth (optional)

Variable `MODRINTH_ID` (the project ID or slug) and secret `MODRINTH_TOKEN` (https://modrinth.com/settings/pats,
scopes "Create versions" and "Write projects"). Modrinth is skipped while `MODRINTH_ID` is not set.

### 4. Check the workflow can push

- **Settings -> Actions -> General -> Workflow permissions**: the workflows ask for the permissions they need; this
  only fails if your account or organisation forces "Read repository contents" for all workflows.
- If `main` has a branch protection rule or ruleset that blocks direct pushes, allow **GitHub Actions** to bypass it
  (a full release pushes the changelog commit to `main`), and make sure tags `v*` may be created.

## What each release contains

- **Git tag** `v<version>` (annotated; its message names the channel and the workflow run).
- **GitHub release** `Prehistoric Reborn <version>`: the notes (from `CHANGELOG.md`, with a downloads table) and one
  jar per loader and Minecraft version, e.g. `prehistoricreborn-mc1.21.1-1.5.1-neoforge.jar`,
  `...-fabric.jar`, `...-forge.jar`. Alphas and betas are marked pre-release and never become "latest".
- **CurseForge** (project 1848867): one file per jar named `mc1.21.1-1.5.1-<loader>`, release type alpha / beta /
  release, with the game version, loader and Java version set, and the dependencies from
  [`tools/release/dependencies.json`](../tools/release/dependencies.json) (Fabric: Fabric API and Forge Config API
  Port required; JEI and Jade optional on every loader).
- **Modrinth** (if set up): the same files, each as its own version `mc1.21.1-1.5.1-<loader>`.

## The scripts

| Script | Does |
|:--|:--|
| [`tools/release/version.py`](../tools/release/version.py) | `get` / `set` / `bump` mod_version; `plan` and `next <channel>`: the next version from the git tags |
| [`tools/release/changelog.py`](../tools/release/changelog.py) | finishes `CHANGELOG.md` for a full release and writes the release notes for every channel |
| [`tools/release/collect.py`](../tools/release/collect.py) | gathers every Minecraft version's jars (`versions/<mc>/build/release/`) into `build/release/` with one `manifest.json` (run by `build.sh`) |
| [`tools/release/publish.py`](../tools/release/publish.py) | reads `build/release/manifest.json`: checks the jars, lists the GitHub assets, makes the upload matrix |
| [`tools/release/dependencies.json`](../tools/release/dependencies.json) | CurseForge / Modrinth dependencies per loader |
| [`tools/release/dry_run.py`](../tools/release/dry_run.py) | rehearses a release with fake jars (or a real manifest) |
| [`tools/release/test_release.py`](../tools/release/test_release.py) | the tests (run by the build workflows) |
