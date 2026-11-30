package com.mahmoud.videoeditor;
import java.io.*;
import java.security.*;
/** Original multilingual tiny model. Model file is hash-verified on import or one-time in-app download. */
final class ModelStore {
 static final long SIZE=77691713L;
 static final String HASH="be07e048e1e599ad46341c8d2a135645097a538221678b7acdd1b1919c6e1b21";
 interface Progress { void update(int percent); }
 static boolean ready(File dir){File f=new File(dir,"ggml-tiny.bin");return f.isFile()&&f.length()==SIZE;}
 static File get(File dir)throws IOException {if(!ready(dir))throw new IOException("model not imported");return new File(dir,"ggml-tiny.bin");}
 static void importModel(InputStream in,File dir,Progress p)throws IOException {
  File tmp=new File(dir,"ggml-tiny.importing"),dest=new File(dir,"ggml-tiny.bin");
  try {
   MessageDigest md=MessageDigest.getInstance("SHA-256");long total=0;int last=-1;
   try(FileOutputStream out=new FileOutputStream(tmp)) {byte[] b=new byte[65536];int n;
    while((n=in.read(b))!=-1){if(Thread.currentThread().isInterrupted())throw new IOException("interrupted");total+=n;if(total>SIZE)throw new IOException("wrong size");out.write(b,0,n);md.update(b,0,n);int value=(int)(total*100/SIZE);if(value!=last){p.update(value);last=value;}}
    out.getFD().sync();
   }
   StringBuilder hex=new StringBuilder();for(byte b:md.digest())hex.append(String.format(java.util.Locale.US,"%02x",b&255));
   if(total!=SIZE||!HASH.equals(hex.toString()))throw new IOException("wrong model or incomplete download");
   if(!tmp.renameTo(dest))throw new IOException("cannot store model");
  }catch(NoSuchAlgorithmException e){throw new IOException(e);}finally{tmp.delete();}
 }
 private ModelStore(){}
}
