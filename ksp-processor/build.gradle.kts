plugins {
    id("kotlin-conventions")
}

dependencies {
    implementation("org.kson:krossover-shared-internals:${project.version}")
    implementation("com.google.devtools.ksp:symbol-processing-api:2.3.6")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:1.9.0")
}

mavenPublishing {
    coordinates(artifactId = "krossover-ksp-processor")

    pom {
        name.set("Krossover KSP Processor")
        description.set("This package is not intended for direct use, but should be used through the krossover plugin.")
    }
}
