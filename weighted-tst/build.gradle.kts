plugins {
	java
	id("org.springframework.boot") version "4.0.3"
	id("io.spring.dependency-management") version "1.1.7"
	id("me.champeau.jmh") version "0.7.3"
}

group = "jsl.group"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(25))
	}
}

repositories {
	mavenCentral()
}


dependencies {
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	testImplementation("org.springframework.boot:spring-boot-starter-thymeleaf-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	implementation("org.openjdk.jol:jol-core:0.17")

	"jmh"("org.openjdk.jmh:jmh-core:1.37")
	"jmhAnnotationProcessor"("org.openjdk.jmh:jmh-generator-annprocess:1.37")

}

sourceSets {
	named("jmh") {
		java.srcDirs("src/jmh/java")
		compileClasspath += sourceSets.main.get().output
		runtimeClasspath += sourceSets.main.get().output
	}
}


tasks.withType<Test> {
	useJUnitPlatform()
}
