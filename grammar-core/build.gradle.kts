plugins {
    base
}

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
