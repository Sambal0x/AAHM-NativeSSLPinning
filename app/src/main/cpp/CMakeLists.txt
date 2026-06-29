# Minimum CMake version required for the project
cmake_minimum_required(VERSION 3.22.1)

# Declare the project
project("nativetest")

# Add the shared library target for your native code
add_library(${CMAKE_PROJECT_NAME} SHARED
        # List C/C++ source files with relative paths to this CMakeLists.txt.
        native-lib.cpp)

# Hard-code the source directory path for your project
set(MY_PROJECT_DIR "/home/sambal0x/AndroidStudioProjects/NativeTest")

# Set BoringSSL include directory
set(BORINGSSL_INCLUDE_DIR ${MY_PROJECT_DIR}/app/src/main/cpp/boringssl/)
include_directories(${BORINGSSL_INCLUDE_DIR})

# Set the path to the BoringSSL libraries (libssl and libcrypto)
set(BORINGSSL_LIB_DIR ${MY_PROJECT_DIR}/app/src/main/cpp/boringssl/libs/)

# Link BoringSSL libraries (libssl and libcrypto) to your project
target_link_libraries(${CMAKE_PROJECT_NAME}
        # Link system libraries
        android
        log
        # Link BoringSSL libraries
        ${BORINGSSL_LIB_DIR}/arm64-v8a/libssl.a
        ${BORINGSSL_LIB_DIR}/arm64-v8a/libcrypto.a)
