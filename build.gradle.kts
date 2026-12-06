plugins {
	id("com.modrinth.minotaur") version "2+"
	id("fabric-loom") version "1.19+"
	id("maven-publish")
	id("java")
}

version = "${property("mod.version")}+mc${property("env.minecraft")}"
base.archivesName = property("mod.archives_base_name").toString()
group = property("mod.maven_group")!!

repositories {
	mavenCentral()
	mavenLocal()

	fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
		forRepository { maven(url) { name = alias } }
		filter { groups.forEach(::includeGroup) }
	}

	strictMaven("https://maven.ladysnake.org/releases", "Ladysnake [CCA, Ratatouille]")
	strictMaven("https://maven.wispforest.io/releases/", "WispForest [OwO]")
	strictMaven("https://maven.blamejared.com/", "BlameJared [Veil]")
	strictMaven("https://maven.ryanhcode.dev/releases", "RyanHCode [ImGuiMC]")
	strictMaven("https://maven.terraformersmc.com/", "Terraformers [Mod Menu]")
	strictMaven("https://api.modrinth.com/maven", "Modrinth [Sodium, Iris, Wathe]")
	strictMaven("https://maven.maxhenkel.de/releases", "Max Henkel [Voice Chat]")
	strictMaven("https://maven.maxhenkel.de/repository/public", "Max Henkel But Different [Voice Chat]")
	strictMaven("https://maven.uuid.gg/releases", "Datasync [Wathe/Ratatouille]")
	strictMaven("https://maven.bawnorton.com/releases", "Bawnorton [Mixin^2]")
}

loom {
	runs {
		named("client") {
			vmArg("--enable-native-access=ALL-UNNAMED")
		}
	}
	accessWidenerPath = file("src/main/resources/tailwind.accesswidener")
}

dependencies {
	minecraft("com.mojang:minecraft:${property("env.minecraft")}")
	mappings("net.fabricmc:yarn:${property("env.yarn")}:v2")
	modImplementation("net.fabricmc:fabric-loader:${property("env.loader")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fapi")}")

	modApi("maven.modrinth:wathe:${property("deps.wathe")}")
	modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-base:${property("deps.cca")}")
	modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-entity:${property("deps.cca")}")
	modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-world:${property("deps.cca")}")
	modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-scoreboard:${property("deps.cca")}")
	modImplementation("dev.doctor4t:ratatouille:${property("deps.ratatouille")}")

	annotationProcessor("io.wispforest:owo-lib:${property("deps.owo")}")
	modImplementation("io.wispforest:owo-lib:${property("deps.owo")}")
	include("io.wispforest:owo-sentinel:${property("deps.owo")}")

	implementation("com.github.bawnorton.mixinsquared:mixinsquared-fabric:0.3.9")
	include("com.github.bawnorton.mixinsquared:mixinsquared-fabric:0.3.9")

	modCompileOnly("maven.modrinth:sodium:${property("deps.sodium")}")
	modLocalRuntime("maven.modrinth:sodium:${property("deps.sodium")}")
	modCompileOnly("maven.modrinth:iris:${property("deps.iris")}")
	modLocalRuntime("maven.modrinth:iris:${property("deps.iris")}")
	modLocalRuntime("maven.modrinth:midnightlib:${property("r.deps.midnightlib")}")
	modLocalRuntime("maven.modrinth:simple-voice-chat:fabric-${property("env.minecraft")}-${property("r.deps.voicechat")}")
	modLocalRuntime("com.terraformersmc:modmenu:${property("r.deps.mod_menu")}")
}

val targetJavaVersion = 21

java {
	toolchain.languageVersion = JavaLanguageVersion.of(targetJavaVersion)
	withSourcesJar()
}

tasks {
	withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
		options.release = targetJavaVersion
	}

	processResources {
		duplicatesStrategy = DuplicatesStrategy.INCLUDE
		val props = mapOf(
			"version" to project.property("mod.version"),
			"minecraft" to project.property("env.minecraft"),
			"loader" to project.property("env.loader"),
			"wathe" to project.property("deps.wathe"),
			"owo" to project.property("deps.owo")
		)
		props.forEach { (k, v) -> inputs.property(k, v) }
		filesMatching("fabric.mod.json") { expand(props) }
	}
}