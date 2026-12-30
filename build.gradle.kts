plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.android) apply false
    alias(libs.plugins.kmp) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.compiler) apply false
}
