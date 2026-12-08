// Arquivo raiz do Gradle: só declara os plugins e as versões.
// Quem usa de fato é o módulo "app".
plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "2.2.21" apply false
    // Compilador do Jetpack Compose (a partir do Kotlin 2.0 ele vem como plugin do próprio Kotlin)
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
    // Gera os serializadores das classes marcadas com @Serializable
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.21" apply false
}
