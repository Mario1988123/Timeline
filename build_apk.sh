#!/bin/bash

# ============================================
# Magic LockScreen APK Build Script
# ============================================

set -e

echo "============================================"
echo "  Magic LockScreen APK Builder"
echo "============================================"

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
ANDROID_SDK_DIR="$PROJECT_DIR/android-sdk"
CMDLINE_TOOLS_VERSION="11076708"
BUILD_TOOLS_VERSION="34.0.0"
PLATFORM_VERSION="34"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check for Java
check_java() {
    log_info "Checking Java installation..."
    if ! command -v java &> /dev/null; then
        log_error "Java is not installed. Please install Java 17 or higher."
        exit 1
    fi
    java -version
    log_info "Java found!"
}

# Download and setup Android SDK
setup_android_sdk() {
    if [ -d "$ANDROID_SDK_DIR/cmdline-tools/latest" ]; then
        log_info "Android SDK already exists, skipping download..."
        return
    fi

    log_info "Downloading Android Command Line Tools..."
    mkdir -p "$ANDROID_SDK_DIR/cmdline-tools"

    cd "$ANDROID_SDK_DIR"

    # Download command line tools
    curl -L -o cmdline-tools.zip "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip"

    log_info "Extracting Command Line Tools..."
    unzip -q cmdline-tools.zip
    mv cmdline-tools latest
    mkdir -p cmdline-tools
    mv latest cmdline-tools/
    rm cmdline-tools.zip

    cd "$PROJECT_DIR"
}

# Accept licenses and install components
install_sdk_components() {
    log_info "Installing SDK components..."

    export ANDROID_HOME="$ANDROID_SDK_DIR"
    export ANDROID_SDK_ROOT="$ANDROID_SDK_DIR"
    export PATH="$PATH:$ANDROID_SDK_DIR/cmdline-tools/latest/bin:$ANDROID_SDK_DIR/platform-tools"

    # Accept licenses
    log_info "Accepting licenses..."
    yes | "$ANDROID_SDK_DIR/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null 2>&1 || true

    # Install required components
    log_info "Installing platform-tools..."
    "$ANDROID_SDK_DIR/cmdline-tools/latest/bin/sdkmanager" "platform-tools"

    log_info "Installing build-tools;${BUILD_TOOLS_VERSION}..."
    "$ANDROID_SDK_DIR/cmdline-tools/latest/bin/sdkmanager" "build-tools;${BUILD_TOOLS_VERSION}"

    log_info "Installing platforms;android-${PLATFORM_VERSION}..."
    "$ANDROID_SDK_DIR/cmdline-tools/latest/bin/sdkmanager" "platforms;android-${PLATFORM_VERSION}"
}

# Create local.properties
create_local_properties() {
    log_info "Creating local.properties..."
    echo "sdk.dir=$ANDROID_SDK_DIR" > "$PROJECT_DIR/local.properties"
}

# Download Gradle wrapper JAR
setup_gradle_wrapper() {
    log_info "Setting up Gradle wrapper..."

    WRAPPER_JAR="$PROJECT_DIR/gradle/wrapper/gradle-wrapper.jar"

    if [ ! -f "$WRAPPER_JAR" ]; then
        log_info "Downloading Gradle wrapper JAR..."
        curl -L -o "$WRAPPER_JAR" "https://github.com/gradle/gradle/raw/v8.0.0/gradle/wrapper/gradle-wrapper.jar"
    fi

    chmod +x "$PROJECT_DIR/gradlew"
}

# Build the APK
build_apk() {
    log_info "Building APK..."

    export ANDROID_HOME="$ANDROID_SDK_DIR"
    export ANDROID_SDK_ROOT="$ANDROID_SDK_DIR"

    cd "$PROJECT_DIR"

    # Clean and build
    ./gradlew clean assembleDebug --no-daemon --stacktrace

    # Find the APK
    APK_PATH=$(find "$PROJECT_DIR/app/build/outputs/apk" -name "*.apk" | head -1)

    if [ -n "$APK_PATH" ]; then
        # Copy to project root for easy access
        cp "$APK_PATH" "$PROJECT_DIR/MagicLockScreen.apk"
        log_info "============================================"
        log_info "  BUILD SUCCESSFUL!"
        log_info "============================================"
        log_info "APK location: $PROJECT_DIR/MagicLockScreen.apk"
        log_info "APK size: $(du -h "$PROJECT_DIR/MagicLockScreen.apk" | cut -f1)"
    else
        log_error "APK not found!"
        exit 1
    fi
}

# Main execution
main() {
    log_info "Starting build process..."

    check_java
    setup_android_sdk
    install_sdk_components
    create_local_properties
    setup_gradle_wrapper
    build_apk

    echo ""
    log_info "============================================"
    log_info "  Puedes instalar el APK en tu dispositivo:"
    log_info "  adb install MagicLockScreen.apk"
    log_info "============================================"
}

main "$@"
