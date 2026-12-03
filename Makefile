.PHONY: lint test coverage ci

lint:
	./gradlew ktlintCheck detekt :androidApp:lintDebug

test:
	./gradlew testDebugUnitTest

coverage:
	./gradlew testDebugUnitTest jacocoTestReport

ci:
	./gradlew ktlintCheck detekt :androidApp:lintDebug testDebugUnitTest jacocoTestReport
