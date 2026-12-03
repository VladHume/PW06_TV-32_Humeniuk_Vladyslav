plugins {
 alias(libs.plugins.android.application)
 alias(libs.plugins.kotlin.android)
 alias(libs.plugins.kotlin.compose)
 alias(libs.plugins.kotlin.kapt)
 jacoco
}
val rgr = providers.gradleProperty("rgr").orElse("true").get().toBoolean()
val practical = providers.gradleProperty("practical").orElse("6").get().toInt()
android {
 namespace = "ua.kpi.radmonitor"
 compileSdk = 35
 buildToolsVersion = "36.0.0"
 defaultConfig {
  applicationId = if (rgr) "ua.kpi.radmonitor.rgr" else "ua.kpi.radmonitor.pw$practical"
  minSdk = 24
  targetSdk = 34
  versionCode = 7
  versionName = "1.1.0-rgr"
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  buildConfigField("int", "PRACTICAL", practical.toString())
  buildConfigField("boolean", "IS_RGR", rgr.toString())
 }
 // Optional dimension preserves a simple default build while allowing an explicit demo flavor.
 if (providers.gradleProperty("withFlavors").orNull == "true") {
  flavorDimensions += "distribution"
  productFlavors {
   create("demo") { dimension = "distribution"; applicationIdSuffix = ".demo"; versionNameSuffix = "-demo" }
   create("full") { dimension = "distribution" }
  }
 }
 buildFeatures { compose = true; buildConfig = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 signingConfigs {
  if (System.getenv("RAD_RELEASE_STORE") != null) create("courseRelease") {
   storeFile = file(System.getenv("RAD_RELEASE_STORE"))
   storePassword = System.getenv("RAD_RELEASE_PASSWORD")
   keyAlias = "course"
   keyPassword = System.getenv("RAD_RELEASE_PASSWORD")
  }
 }
 buildTypes {
  debug { enableUnitTestCoverage = providers.gradleProperty("coverage").orNull == "true" }
  release { testProguardFiles("test-proguard-rules.pro"); if (System.getenv("RAD_RELEASE_STORE") != null) signingConfig = signingConfigs.getByName("courseRelease"); isMinifyEnabled = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") }
 }
 testBuildType = providers.gradleProperty("testBuildType").orElse("debug").get()
 testOptions { unitTests.isIncludeAndroidResources = true }
 packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
dependencies {
 implementation(platform(libs.compose.bom))
 implementation(libs.activity.compose)
 implementation(libs.material3)
 implementation(libs.ui.tooling.preview)
 implementation(libs.material.icons.extended)
 implementation(libs.lifecycle.viewmodel.compose)
 implementation(libs.lifecycle.runtime.compose)
 implementation(libs.navigation.compose)
 implementation(libs.room.runtime)
 implementation(libs.room.ktx)
 kapt(libs.room.compiler)
 implementation(libs.retrofit)
 implementation(libs.converter.gson)
 implementation(libs.work.runtime.ktx)
 implementation(libs.osmdroid.android)
 implementation(libs.coil.compose)
 testImplementation(libs.junit)
 testImplementation(libs.core)
 testImplementation(libs.mockwebserver)
 testImplementation(libs.kotlinx.coroutines.test)
 testImplementation(libs.robolectric)
 androidTestImplementation(libs.error.prone.annotations)
 androidTestImplementation(platform(libs.compose.bom))
 androidTestImplementation(libs.ui.test.junit4)
 androidTestImplementation(libs.ext.junit)
 debugImplementation(libs.ui.test.manifest)
 debugImplementation(libs.ui.tooling)
}

jacoco { toolVersion = libs.versions.jacoco.get() }
tasks.register<JacocoReport>("coverageReport") {
 dependsOn("testDebugUnitTest")
 executionData(layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"))
 sourceDirectories.setFrom(files("src/main/java"))
 classDirectories.setFrom(fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
  exclude("**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/*_Impl*", "**/*Test*")
 })
 reports { xml.required.set(true); html.required.set(true) }
}
