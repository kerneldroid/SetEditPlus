# Releases and verification

The [Release workflow](../.github/workflows/release.yml) runs the JVM unit tests, signs the APK, checks the signing certificate, and generates a GitHub build provenance attestation. Open the [GitHub Releases page](https://github.com/kerneldroid/SetEditPlus/releases) to download the files.

| File | What it verifies |
| --- | --- |
| `setedit-<version>_release.apk` | The Android installer, signed with the SetEditPlus release key. |
| `SHA256SUMS` | The expected SHA-256 digest of the APK. |
| `seteditplus-provenance.sigstore.json` | A signed record that links the APK digest to the GitHub Actions workflow that produced it. |

## Verify a download

Download the APK and `SHA256SUMS` from the same release and run this command from their directory.

```sh
sha256sum --check SHA256SUMS
```

To verify build provenance, install a current [GitHub CLI](https://cli.github.com/) and sign in with `gh auth login`. Replace `<version>` with the version in the APK's filename.

```sh
gh attestation verify './setedit-<version>_release.apk' \
  --repo kerneldroid/SetEditPlus \
  --signer-workflow kerneldroid/SetEditPlus/.github/workflows/release.yml
```

To use the downloaded attestation bundle, add `--bundle ./seteditplus-provenance.sigstore.json` to the verification command.

You can also inspect the Android signature with `apksigner verify --print-certs` from Android SDK Build Tools. The expected signer certificate SHA-256 digest is `4ed9db9127fe3b0b6463e2da590465bf88702b8abffde700315600e97faebc68`.

## Control publication

- Pushing a `v*` tag builds, attests, and publishes the release by default. An annotated tag supplies the release description. A lightweight tag uses GitHub-generated notes.
- To disable publication on tag pushes, set the repository Actions variable `AUTO_PUBLISH_RELEASES` to `false` in **Settings → Secrets and variables → Actions → Variables**. The signed APK and verification files remain available in the `seteditplus-release` workflow artifact.
- To build manually, select **Actions → Release → Run workflow**. The **publish** input is off by default. To publish an existing tag explicitly, run `gh workflow run release.yml --repo kerneldroid/SetEditPlus --ref vX.Y.Z -f publish=true` with the actual tag. This works even when publication on tag pushes is disabled.
- The workflow uploads the files to a draft before publishing it. A rerun can finish an existing draft. A published release requires a new tag for a new build.
