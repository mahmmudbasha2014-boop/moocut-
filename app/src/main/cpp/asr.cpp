#include <jni.h>
#include <string>
#include "whisper.h"
extern "C" JNIEXPORT jstring JNICALL Java_com_mahmoud_videoeditor_LocalAsr_transcribe(JNIEnv *env,jclass,jstring path,jfloatArray audio,jstring lang){
 const char* p=env->GetStringUTFChars(path,nullptr);
 auto cp=whisper_context_default_params();cp.use_gpu=false;
 whisper_context* ctx=whisper_init_from_file_with_params(p,cp);env->ReleaseStringUTFChars(path,p);
 if(!ctx){env->ThrowNew(env->FindClass("java/lang/IllegalStateException"),"model load failed");return nullptr;}
 auto params=whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
 // The language comes from the user: the app used to force Arabic, which turned any other language into
 // gibberish (run 51750088843: English speech came back as Arabic nonsense). An empty value lets whisper
 // detect the language itself, which is the "auto" choice in the panel.
 const char* langUtf=env->GetStringUTFChars(lang,nullptr);
 std::string langStr(langUtf==nullptr?"":langUtf);if(langUtf)env->ReleaseStringUTFChars(lang,langUtf);
 params.n_threads=2;params.translate=false;params.language=langStr.empty()?nullptr:langStr.c_str();params.print_progress=false;params.print_realtime=false;params.print_timestamps=false;params.no_context=true;
 // Token timestamps: a caption built from a sentence's own length puts the highlight on the wrong word
 // over a recitation, where the syllables are not evenly spaced. Each token carries its own start and end.
 params.token_timestamps=true;
 jfloat *data=env->GetFloatArrayElements(audio,nullptr);
 int rc=whisper_full(ctx,params,data,env->GetArrayLength(audio));env->ReleaseFloatArrayElements(audio,data,JNI_ABORT);
 std::string result;
 if(rc==0){for(int i=0;i<whisper_full_n_segments(ctx);i++){
 // S = a whole segment, kept so an older reader still works. T = one token, with its own times.
 result+="S\t"+std::to_string(whisper_full_get_segment_t0(ctx,i)*10)+"\t"+std::to_string(whisper_full_get_segment_t1(ctx,i)*10)+"\t"+whisper_full_get_segment_text(ctx,i)+"\n";
 for(int j=0;j<whisper_full_n_tokens(ctx,i);j++){
  const whisper_token_data td=whisper_full_get_token_data(ctx,i,j);
  if(td.id>=whisper_token_eot(ctx))continue;
  const char* text=whisper_full_get_token_text(ctx,i,j);
  if(!text)continue;
  result+="T\t"+std::to_string(td.t0*10)+"\t"+std::to_string(td.t1*10)+"\t"+std::string(text)+"\n";
 }
 }}
 whisper_free(ctx);
 if(rc!=0){env->ThrowNew(env->FindClass("java/lang/IllegalStateException"),"transcription failed");return nullptr;}
 // Decode real UTF-8 using Java, not JNI modified UTF-8.
 jbyteArray bytes=env->NewByteArray(result.size());env->SetByteArrayRegion(bytes,0,result.size(),(const jbyte*)result.data());
 jclass sc=env->FindClass("java/lang/String");return (jstring)env->NewObject(sc,env->GetMethodID(sc,"<init>","([BLjava/lang/String;)V"),bytes,env->NewStringUTF("UTF-8"));
}
