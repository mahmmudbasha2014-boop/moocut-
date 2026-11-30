#include <jni.h>
#include <string>
#include "whisper.h"
extern "C" JNIEXPORT jstring JNICALL Java_com_mahmoud_videoeditor_LocalAsr_transcribe(JNIEnv *env,jclass,jstring path,jfloatArray audio){
 const char* p=env->GetStringUTFChars(path,nullptr);
 auto cp=whisper_context_default_params();cp.use_gpu=false;
 whisper_context* ctx=whisper_init_from_file_with_params(p,cp);env->ReleaseStringUTFChars(path,p);
 if(!ctx){env->ThrowNew(env->FindClass("java/lang/IllegalStateException"),"model load failed");return nullptr;}
 auto params=whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
 params.n_threads=2;params.translate=false;params.language="ar";params.print_progress=false;params.print_realtime=false;params.print_timestamps=false;params.no_context=true;
 jfloat *data=env->GetFloatArrayElements(audio,nullptr);
 int rc=whisper_full(ctx,params,data,env->GetArrayLength(audio));env->ReleaseFloatArrayElements(audio,data,JNI_ABORT);
 std::string result;
 if(rc==0){for(int i=0;i<whisper_full_n_segments(ctx);i++){
 result+=std::to_string(whisper_full_get_segment_t0(ctx,i)*10)+"\t"+std::to_string(whisper_full_get_segment_t1(ctx,i)*10)+"\t"+whisper_full_get_segment_text(ctx,i)+"\n";
 }}
 whisper_free(ctx);
 if(rc!=0){env->ThrowNew(env->FindClass("java/lang/IllegalStateException"),"transcription failed");return nullptr;}
 // Decode real UTF-8 using Java, not JNI modified UTF-8.
 jbyteArray bytes=env->NewByteArray(result.size());env->SetByteArrayRegion(bytes,0,result.size(),(const jbyte*)result.data());
 jclass sc=env->FindClass("java/lang/String");return (jstring)env->NewObject(sc,env->GetMethodID(sc,"<init>","([BLjava/lang/String;)V"),bytes,env->NewStringUTF("UTF-8"));
}
