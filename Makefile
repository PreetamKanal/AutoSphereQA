.PHONY: setup test test-headless verify report docker-build docker-run clean help

setup:        ## Download dependencies into the local repository
	mvn -B dependency:go-offline

test:         ## Run the full suite (needs a local Chrome)
	mvn -B test

test-headless: ## Run the full suite without a visible browser
	mvn -B test -Dheadless=true

verify:       ## Tests + JaCoCo coverage report + coverage gate
	mvn -B verify

report:       ## Generate the JaCoCo coverage report only (after a test run)
	mvn -B jacoco:report

docker-build: ## Build the container image that runs the suite headless
	docker build -t autosphereqa:local .

docker-run:   ## Run the suite inside Docker (screenshots land in ./target/screenshots)
	docker compose run --rm ui-tests

clean:        ## Remove build output
	mvn -B clean

help:         ## List available commands
	@grep -E '^[a-zA-Z_-]+:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "}; {printf "%-14s %s\n", $$1, $$2}'
