import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinJvm
import com.vanniktech.maven.publish.SourcesJar

plugins {
    kotlin("jvm")
    id("com.vanniktech.maven.publish")
}

repositories {
    mavenCentral()
}

mavenPublishing {
    configure(KotlinJvm(javadocJar = JavadocJar.Javadoc(), sourcesJar = SourcesJar.Sources()))
    publishToMavenCentral(automaticRelease = false)
    signAllPublications()

    pom {
        url.set("https://github.com/kson-org/krossover")

        licenses {
            license {
                name.set("Apache-2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }

        developers {
            developer {
                id.set("aochagavia")
                name.set("Adolfo Ochagavía")
                email.set("maven-central@adolfo.ochagavia.nl")
            }
            developer {
                id.set("holodorum")
                name.set("Bart Dubbeldam")
                email.set("bartdubbeldam2000@gmail.com")
            }
        }

        scm {
            connection.set("scm:git:https://github.com/kson-org/krossover.git")
            developerConnection.set("scm:git:git@github.com:kson-org/krossover.git")
            url.set("https://github.com/kson-org/krossover")
        }
    }
}

publishing {
    repositories {
        // Useful for local development
        maven {
            name = "dev"
            url = uri(project.projectDir.parentFile.resolve("build/maven-dev"))
        }
    }
}

// Configure artifact
group = "org.kson"
val releaseVersion = "1.0.9"
version = if (findProperty("release") == "true") releaseVersion else "$releaseVersion-SNAPSHOT"

// Configure java version
val javaVersion = 11

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
        vendor.set(JvmVendorSpec.GRAAL_VM)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget
                .fromTarget(javaVersion.toString()),
        )
    }
}

tasks.withType<Jar>().configureEach {
    manifest {
        attributes(
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version.toString(),
        )
    }
}
