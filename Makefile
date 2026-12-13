VERSION := $(shell sed -n 's/^val sfDisplayVersion = .*?: "\([^"]*\)".*/\1/p' build.gradle.kts)
BUILT_JAR := build/libs/SlimeTinker-$(VERSION).jar
# mkdevserver sets this to where it wants the jar.
SERVER_PLUGIN ?= dev-server/plugins/SlimeTinker-$(VERSION).jar

.PHONY: build clean

build: $(BUILT_JAR)

$(BUILT_JAR): $(shell find src/main -type f) build.gradle.kts settings.gradle.kts gradle.properties
	./gradlew build

$(SERVER_PLUGIN): $(BUILT_JAR)
	mkdir -p $(dir $@)
	cp $< $@

clean:
	./gradlew clean
