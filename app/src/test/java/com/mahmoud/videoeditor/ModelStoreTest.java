package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import java.io.*;
import static org.junit.Assert.*;
public class ModelStoreTest {
 @Rule public TemporaryFolder folder=new TemporaryFolder();
 // The "the real model imports" check used to live here behind an Assume, so a run with no model on the
 // machine reported one test that never ran and still looked green. A 148 MB fixture does not belong in a
 // host test; the device caption tests import the real model through this same code and check its hash.
 @Test public void shortFileRejectedAndPreviousPreserved()throws Exception {
  File dir=folder.newFolder(),old=new File(dir,"ggml-base.bin");try(FileOutputStream o=new FileOutputStream(old)){o.write(42);}
  try{ModelStore.importModel(new ByteArrayInputStream(new byte[10]),dir,p->{});fail();}catch(IOException expected){}
  try(FileInputStream i=new FileInputStream(old)){assertEquals(42,i.read());}assertFalse(new File(dir,"ggml-base.bin.importing").exists());
 }
 @Test public void incorrectHashRejected()throws Exception {
  File dir=folder.newFolder();InputStream zero=new InputStream(){long left=ModelStore.BASE.size;public int read(){if(left--<=0)return -1;return 0;}public int read(byte[] b,int off,int len){if(left<=0)return -1;int n=(int)Math.min(left,len);java.util.Arrays.fill(b,off,off+n,(byte)0);left-=n;return n;}};
  try{ModelStore.importModel(zero,dir,p->{});fail();}catch(IOException expected){}assertFalse(ModelStore.ready(dir));assertFalse(new File(dir,"ggml-base.bin.importing").exists());
 }
 @Test public void missingModelFailsClearly()throws Exception {assertFalse(ModelStore.ready(folder.getRoot()));try{ModelStore.get(folder.getRoot());fail();}catch(IOException expected){}}
}
