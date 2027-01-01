import org.gradle.api.publish.maven.MavenPublication

plugins {
    `java-library`
    `maven-publish`
}

group = "com.github.DolomiteByte"
version = "2.1.4-alpha"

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

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            groupId = project.group.toString()
            artifactId = "alpine-lint"
            version = project.version.toString()
        }
    }
}
