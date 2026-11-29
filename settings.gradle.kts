pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // requery/sqlite-android ships SQLite with FTS5 enabled; platform SQLite on
        // many API 29-33 devices is built without FTS5, which breaks all FTS queries.
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "HanNomDicts"
include(":app")
