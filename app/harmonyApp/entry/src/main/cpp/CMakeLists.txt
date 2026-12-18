cmake_minimum_required(VERSION 3.5.0)
project(harmonyApp)

set(MODULE_ROOT_PATH "${CMAKE_CURRENT_SOURCE_DIR}/../../..")
# OHOS_ARCH 由 OHOS 工具链设置，取值为 arm64-v8a / x86_64 等
if(NOT DEFINED OHOS_ARCH)
    set(OHOS_ARCH arm64-v8a)
endif()
set(LIBKN_PATH "${MODULE_ROOT_PATH}/libs/${OHOS_ARCH}/libkn.so")
set(LIBKN_INCLUDE_PATH "${CMAKE_CURRENT_SOURCE_DIR}/include/${OHOS_ARCH}")

if(DEFINED PACKAGE_FIND_FILE)
    include(${PACKAGE_FIND_FILE})
endif()

if(NOT EXISTS "${LIBKN_PATH}" OR NOT EXISTS "${LIBKN_INCLUDE_PATH}/libkn_api.h")
    message(FATAL_ERROR "请在工程根目录执行 gradlew.bat :app:shared:publishDebugBinariesToHarmonyApp")
endif()

list(APPEND CMAKE_PREFIX_PATH "${MODULE_ROOT_PATH}/oh_modules/@cpf-kmp-cmp/compose")
find_package(compose REQUIRED CONFIG)

add_library(kn SHARED IMPORTED)
set_target_properties(kn PROPERTIES
    IMPORTED_LOCATION "${LIBKN_PATH}"
    INTERFACE_INCLUDE_DIRECTORIES "${LIBKN_INCLUDE_PATH}"
)

add_library(entry SHARED napi_init.cpp)
target_link_libraries(entry PRIVATE
    kn
    compose::skikobridge
    libace_napi.z.so
    libhilog_ndk.z.so
    libdeviceinfo_ndk.z.so
    librawfile.z.so
    libc++_shared.so
)
