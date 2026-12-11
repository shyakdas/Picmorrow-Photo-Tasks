.PHONY: lint test coverage ci ios regression

lint:
	./gradlew ktlintCheck detekt :androidApp:lintDebug

test:
	./gradlew :shared:testAndroidHostTest testDebugUnitTest

coverage:
	./gradlew :shared:testAndroidHostTest testDebugUnitTest jacocoTestReport

ci:
	./gradlew ktlintCheck detekt :androidApp:lintDebug :shared:testAndroidHostTest testDebugUnitTest jacocoTestReport

# macOS with Xcode only: shared tests on the iOS simulator, then a simulator build of the app.
ios:
	./gradlew :shared:iosSimulatorArm64Test
	cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Debug \
		-sdk iphonesimulator -destination 'generic/platform=iOS Simulator' \
		ARCHS=arm64 ONLY_ACTIVE_ARCH=YES CODE_SIGNING_ALLOWED=NO build

# Maestro journeys + the Python Appium suite on a running emulator (see regression/README.md).
regression:
	./gradlew :androidApp:assembleDebug
	regression/scripts/run_on_emulator.sh
