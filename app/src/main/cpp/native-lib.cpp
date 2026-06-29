#include <jni.h>
#include <string>
#include <android/log.h>


#define TAG "SSLPinning"
#define PINNED_PUBLIC_KEY_SHA256 "88c3292097527f95650a51dac5945eca168bc4bb2664c30d022036a4c47cfcce"

void logMessage(const char *message) {
    __android_log_print(ANDROID_LOG_INFO, TAG, "%s", message);
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_sambal0x_nativetest_MainActivity_pinSSL(JNIEnv *env, jobject thiz, jstring publicKeySHA256) {
    const char *publicKeyCStr = env->GetStringUTFChars(publicKeySHA256, nullptr);
    std::string serverPublicKeySHA256(publicKeyCStr);
    env->ReleaseStringUTFChars(publicKeySHA256, publicKeyCStr);

    // Compare the server's public key hash with the pinned key
    if (serverPublicKeySHA256 == PINNED_PUBLIC_KEY_SHA256) {
        logMessage("Public key matches! SSL pinning successful.");
        return JNI_TRUE;
    } else {
        logMessage("Public key does not match! SSL pinning failed.");
        return JNI_FALSE;
    }
}