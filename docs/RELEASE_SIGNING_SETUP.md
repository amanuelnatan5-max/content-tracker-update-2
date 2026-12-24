# Project Cypher Release APK — One-time setup

The repository now builds a signed, non-debuggable release APK. A persistent signing key is required so future app updates keep the same certificate.

## Add two GitHub Actions secrets

Open: https://github.com/amanuelnatan5-max/content-tracker-update-2/settings/secrets/actions

1. Add repository secret `RELEASE_KEYSTORE_BASE64`. Use the supplied private signing-key helper to copy the Base64 content of `project-cypher-release.jks` into the secret value.
2. Add repository secret `RELEASE_KEYSTORE_PASSWORD`. Use the password supplied privately in the signing-key kit.

The alias is fixed in Gradle as `cypherrelease`. The key password is the same as the keystore password.

## Run the release build

Open the Actions page, select **Build Project Cypher Release APK**, choose **Run workflow** on branch `main`, then run it.

A successful run uploads **Project-Cypher-Release-APK** containing `app-release.apk`.

## First installation from the release key

The previously installed debug APK was signed with a different certificate. Android will reject an in-place update from that debug APK to the release-signed APK. Uninstall the old debug app first, then install the new release APK. This removes local app data from the old installation, so do not uninstall before saving anything important.

All future release APKs signed with this same key can be installed over the existing release app using `adb install -r app-release.apk` without uninstalling.

## Keep the key safe

Never commit the `.jks` file or its password to the GitHub repository. Keep a private backup. Losing this key means future signed updates cannot replace an installation signed with it.
