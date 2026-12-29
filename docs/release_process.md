# Release process

Krossover is published to Maven Central under KSON's `org.kson` namespace, using the
[Vanniktech Maven Publish plugin](https://github.com/vanniktech/gradle-maven-publish-plugin):

- `org.kson.krossover:org.kson.krossover.gradle.plugin`
- `org.kson:krossover-ksp-processor`
- `org.kson:krossover-shared-internals`

Prerequisites:

- A user account on https://central.sonatype.com/ with access to the `org.kson` namespace
- A GPG key pair with the public key published to https://keyserver.ubuntu.com/

Ensure you have credentials for both in the `gradle.properties` of your Gradle user home
(`~/.gradle` by default):

```properties
mavenCentralUsername=<token-username>
mavenCentralPassword=<token-password>

# GPG signing credentials
signing.keyId=<your-key-id>
signing.password=<your-passphrase>
signing.secretKeyRingFile=<path-to-secring.gpg>
```

Generate the token at https://central.sonatype.com/usertoken.

To release:

1. Check out the commit to release with a clean `git status`, and tag it `vX.Y.Z`. The version
   that gets released is `releaseVersion` in
   [kotlin-conventions.gradle.kts](../build-plugin/src/main/kotlin/kotlin-conventions.gradle.kts).
2. Publish to Maven Central (without `-Prelease=true` you would publish a `-SNAPSHOT`):
   ```bash
   ./gradlew publishToMavenCentral -Prelease=true
   ```
3. Verify the deployments at https://central.sonatype.com/publishing/deployments. Each module is a
   separate Gradle build, so every artifact above gets its own deployment.
4. Release manually: `automaticRelease = false` is our final gate, so once all three deployments
   look good, click Publish on each of them.
5. Bump `releaseVersion` to the next version, and the plugin version in
   [tests-e2e/build.gradle.kts](../tests-e2e/build.gradle.kts) to its `-SNAPSHOT`.
