// Every module is configured by the convention plugins of the build-logic included build.
// Quality gate used locally, by the git hook and on CI:  ./gradlew detekt jvmTest
plugins {
    id("radiostations.coverage")
}
