pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
includeBuild("Glasmio") {
    dependencySubstitution {
        substitute(module("io.github.neoruaa.glasmio:glasmio-glass")).using(project(":glasmio-glass"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-core")).using(project(":glasmio-core"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-icons")).using(project(":glasmio-icons"))
    }
}
rootProject.name = "GlasmioGlassTest"
include(":app")
