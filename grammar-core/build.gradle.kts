plugins {
    base
}

// grammar-core carries no Kotlin code, so it doesn't apply convention.build-convention
// (which requires the implementation/testImplementation configurations from a JVM plugin).
// Group/version are still needed so composite-build dependency substitution
// ("org.splashform:grammar-core") can match this project from consumers.
group = "org.splashform"
version = "0.1.0"

val grammarElements by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("antlr-grammar-source"))
    }
}

artifacts {
    add(grammarElements.name, file("src/main/antlr"))
}
