JAR_SOURCES := $(shell find src resources -type f) build.clj deps.edn

.PHONY: all
all: native

UNAME_OS := $(shell uname -s)

GRAAL_BUILD_ARGS += --initialize-at-build-time=org.slf4j.simple.SimpleLoggerFactory
GRAAL_BUILD_ARGS += -H:IncludeResources='mahjong-point-calc/.*'

ifeq ($(UNAME_OS),Darwin)
GRAAL_BUILD_ARGS += -H:-CheckToolchain
endif

.PHONY: repl
repl:
	clj -M:dev:build:repl

.PHONY: test
test:
	clojure -M:dev:test

.PHONY: lint
lint:
	clj-kondo --lint src

.PHONY: fetch-lint-config
fetch-lint-config:
	clj-kondo --lint "$$(clojure -Spath)" --copy-configs --skip-lint

.PHONY: uber
uber: target/mahjong-point-calc-standalone.jar

target/mahjong-point-calc-standalone.jar: $(JAR_SOURCES)
	clojure -T:build uber

.PHONY: native
native: target/mahjong-point-calc

target/mahjong-point-calc: target/mahjong-point-calc-standalone.jar
	native-image -jar $< \
	--features=clj_easy.graal_build_time.InitClojureClasses \
	--verbose \
	--no-fallback \
	$(GRAAL_BUILD_ARGS) \
	$@

.PHONY: clean
clean:
	rm -rf target
