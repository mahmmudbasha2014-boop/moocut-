package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** A save that is cut short must never lose the project the user already had. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ProjectStoreTest {

  private Context ctx() {
    return RuntimeEnvironment.getApplication();
  }

  private static ProjectStore.Project project(String id, String name) {
    ProjectStore.Project p = new ProjectStore.Project();
    p.id = id;
    p.name = name;
    p.uri = "content://media/external/video/1";
    p.durationMs = 30000;
    p.endMs = 30000;
    return p;
  }

  @Test public void aSavedProjectComesBackFromDisk() {
    ProjectStore.save(ctx(), project("p1", "مشروع ١"));
    ArrayList<ProjectStore.Project> all = ProjectStore.list(ctx());
    assertEquals(1, all.size());
    assertEquals("مشروع ١", all.get(0).name);
    assertEquals(30000, all.get(0).endMs);
    assertFalse("the temporary file must not survive a save", new File(ProjectStore.dir(ctx()), "p1.json.tmp").exists());
  }

  @Test public void aDamagedFileFallsBackToTheLastGoodCopy() {
    ProjectStore.save(ctx(), project("p2", "النسخة القديمة"));
    ProjectStore.save(ctx(), project("p2", "النسخة الجديدة"));
    File live = new File(ProjectStore.dir(ctx()), "p2.json");
    try (FileOutputStream out = new FileOutputStream(live)) {
      out.write("{\"id\":\"p2\",\"name\":\"نص".getBytes(StandardCharsets.UTF_8));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    ArrayList<ProjectStore.Project> all = ProjectStore.list(ctx());
    assertEquals("the project must not disappear from مشاريعي", 1, all.size());
    assertEquals("النسخة القديمة", all.get(0).name);
    assertTrue("the damaged file is replaced by the good copy", live.length() > 10);
    assertEquals("and it reads cleanly next time", 1, ProjectStore.list(ctx()).size());
  }

  @Test public void aSaveKeepsThePreviousCopyAsBackup() {
    ProjectStore.save(ctx(), project("p3", "أول"));
    ProjectStore.save(ctx(), project("p3", "تاني"));
    File bak = new File(ProjectStore.dir(ctx()), "p3.json.bak");
    assertTrue("no backup after the second save", bak.isFile());
    assertEquals("تاني", ProjectStore.list(ctx()).get(0).name);
  }

  @Test public void deleteRemovesTheBackupToo() {
    ProjectStore.save(ctx(), project("p4", "أول"));
    ProjectStore.save(ctx(), project("p4", "تاني"));
    ProjectStore.delete(ctx(), "p4");
    assertTrue(ProjectStore.list(ctx()).isEmpty());
    assertFalse(new File(ProjectStore.dir(ctx()), "p4.json.bak").exists());
  }
}
