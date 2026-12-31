// App mínimo do CI: confere que o tema entra num app como submódulo, do jeito que o README ensina.
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "AppDeTeste"
include(":app")
apply(from = "tema/incluir.gradle.kts")
