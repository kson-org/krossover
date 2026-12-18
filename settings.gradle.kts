rootProject.name = "krossover"

includeBuild("build-plugin")

includeBuild("shared-internals") {
    dependencySubstitution {
        substitute(module("org.kson:krossover-shared-internals")).using(project(":"))
    }
}

includeBuild("ksp-processor") {
    dependencySubstitution {
        substitute(module("org.kson:krossover-ksp-processor")).using(project(":"))
    }
}

includeBuild("plugin")
