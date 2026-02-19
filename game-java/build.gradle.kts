plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    // Add dependencies for a JVM-only game library. You can migrate existing Java sources here.
}
