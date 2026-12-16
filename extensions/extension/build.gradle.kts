extension {
    name = "extensions/shared.mpe"
}

android {
    namespace = "io.github.nai64.extension"

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
}
