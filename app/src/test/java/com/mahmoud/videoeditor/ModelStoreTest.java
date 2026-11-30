package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import java.io.*;
import static org.junit.Assert.*;
public class ModelStoreTest {
 @Rule public TemporaryFolder folder=new TemporaryFolder();
 @Test public void originalImportsAndProgressCompletes()throws Exception {
  File fixture=new File(System.getenv().getOrDefault("MODEL_TEST_FILE","model-test-fixture.bin"));org.junit.Assume.assumeTrue("Set MODEL_TEST_FILE to the original tiny model for this large fixture test",fixture.isFile());
  File dir=folder.newFolder();int[] progress={-1};
  try(InputStream in=new FileInputStream(fixture)){ModelStore.importModel(in,dir,p->{assertTrue(p>=progress[0]);assertTrue(p<=100);progress[0]=p;});}
  assertEquals(100,progress[0]);assertEquals(ModelStore.SIZE,ModelStore.get(dir).length());assertFalse(new File(dir,"ggml-tiny.importing").exists());
 }
 @Test public void shortFileRejectedAndPreviousPreserved()throws Exception {
  File dir=folder.newFolder(),old=new File(dir,"ggml-tiny.bin");try(FileOutputStream o=new FileOutputStream(old)){o.write(42);}
  try{ModelStore.importModel(new ByteArrayInputStream(new byte[10]),dir,p->{});fail();}catch(IOException expected){}
  try(FileInputStream i=new FileInputStream(old)){assertEquals(42,i.read());}assertFalse(new File(dir,"ggml-tiny.importing").exists());
 }
 @Test public void incorrectHashRejected()throws Exception {
  File dir=folder.newFolder();InputStream zero=new InputStream(){long left=ModelStore.SIZE;public int read(){if(left--<=0)return -1;return 0;}public int read(byte[] b,int off,int len){if(left<=0)return -1;int n=(int)Math.min(left,len);java.util.Arrays.fill(b,off,off+n,(byte)0);left-=n;return n;}};
  try{ModelStore.importModel(zero,dir,p->{});fail();}catch(IOException expected){}assertFalse(ModelStore.ready(dir));assertFalse(new File(dir,"ggml-tiny.importing").exists());
 }
 @Test public void missingModelFailsClearly()throws Exception {assertFalse(ModelStore.ready(folder.getRoot()));try{ModelStore.get(folder.getRoot());fail();}catch(IOException expected){}}
}
