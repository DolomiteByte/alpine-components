plugins {
    `java-library`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly("com.android.tools.lint:lint-api:32.3.2")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.0")
}

tasks.jar {
    manifest {
        attributes("Lint-Registry-v2" to "com.dolomitebyte.alpine.lint.AlpineShellIssueRegistry")
    }
}
