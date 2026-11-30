package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, qualifiers="w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UndoTest {
 @Test public void undoRedoTrimRange(){
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  a.showEditorForTest(1);a.resetHistory();
  a.start.setText("6");a.commitTrim();
  a.end.setText("20");a.commitTrim();
  a.undoTrim();
  Assert.assertEquals("6",a.start.getText().toString());Assert.assertEquals("24",a.end.getText().toString());
  a.undoTrim();
  Assert.assertEquals("4",a.start.getText().toString());
  a.redoTrim();
  Assert.assertEquals("6",a.start.getText().toString());Assert.assertEquals("24",a.end.getText().toString());
  a.redoTrim();Assert.assertEquals("20",a.end.getText().toString());
  a.redoTrim();Assert.assertEquals("20",a.end.getText().toString()); // nothing more to redo
 }
}
