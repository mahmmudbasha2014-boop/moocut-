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

  @Test public void colourAdjustmentsSurviveASave() {
    ProjectStore.Project p = project("p5", "تعديل");
    p.adjB = -20;
    p.adjC = 35;
    p.adjS = 140;
    ProjectStore.save(ctx(), p);
    ProjectStore.Project back = ProjectStore.list(ctx()).get(0);
    assertEquals(-20, back.adjB);
    assertEquals(35, back.adjC);
    assertEquals(140, back.adjS);
  }

  @Test public void anOldProjectWithoutAdjustmentsStillOpens() {
    ProjectStore.save(ctx(), project("p6", "قديم"));
    ProjectStore.Project back = ProjectStore.list(ctx()).get(0);
    assertEquals("an untouched clip must stay untouched", 0, back.adjB);
    assertEquals(0, back.adjC);
    assertEquals(100, back.adjS);
  }

  @Test public void stickersSurviveASave() {
    ProjectStore.Project p = project("p7", "ملصقات");
    p.stickersJson = "[{\"s\":1,\"c\":-14793,\"p\":2,\"z\":0.2,\"a\":1000,\"b\":5000}]";
    ProjectStore.save(ctx(), p);
    assertEquals(p.stickersJson, ProjectStore.list(ctx()).get(0).stickersJson);
  }

  @Test public void deleteRemovesTheBackupToo() {
    ProjectStore.save(ctx(), project("p4", "أول"));
    ProjectStore.save(ctx(), project("p4", "تاني"));
    ProjectStore.delete(ctx(), "p4");
    assertTrue(ProjectStore.list(ctx()).isEmpty());
    assertFalse(new File(ProjectStore.dir(ctx()), "p4.json.bak").exists());
  }

  /** Old projects kept cue times relative to the range they were made for, and every open rebased them
      to the saved trim start. The migration keeps that timing once, then the times are absolute. */
  @Test public void oldCueTimesBecomeAbsoluteOnce() {
    long[] moved = ProjectStore.Project.absoluteCue(new long[] {0, 2000}, 800, false);
    assertEquals(800, moved[0]);
    assertEquals(2800, moved[1]);
    long[] again = ProjectStore.Project.absoluteCue(moved, 800, true);
    assertEquals("a project already migrated never shifts again", 800, again[0]);
    assertEquals(2800, again[1]);
  }

  @Test public void savedCuesComeBackAtTheSameTimes() {
    ProjectStore.Project p = project("p2", "مشروع ٢");
    p.startMs = 800;
    p.cues.add(new long[] {800, 2800});
    p.cueText.add("سطر ١");
    ProjectStore.save(ctx(), p);
    ArrayList<ProjectStore.Project> all = ProjectStore.list(ctx());
    ProjectStore.Project back = null;
    for (ProjectStore.Project q : all) if ("p2".equals(q.id)) back = q;
    assertTrue(back != null);
    assertEquals("an absolute cue is saved and read back unchanged", 800, back.cues.get(0)[0]);
    assertEquals(2800, back.cues.get(0)[1]);
    assertEquals("سطر ١", back.cueText.get(0));
  }

  /** The video lanes have to survive a reopen: they are work the person placed by hand. */
  @Test public void theLanesComeBackFromDisk() {
    ProjectStore.Project p = project("p3", "بمسارات");
    p.lanes.add(new VideoLanes.Lane("content://media/external/video/9", 2500, 6000, 500));
    p.lanes.add(new VideoLanes.Lane("content://media/external/video/10", 0, 4000, 1200));
    ProjectStore.save(ctx(), p);
    ProjectStore.Project back = ProjectStore.list(ctx()).get(0);
    assertEquals(2, back.lanes.size());
    assertEquals("content://media/external/video/9", back.lanes.get(0).uri);
    assertEquals(2500, back.lanes.get(0).startMs);
    assertEquals(6000, back.lanes.get(0).lenMs);
    assertEquals(500, back.lanes.get(0).inMs);
    assertEquals("content://media/external/video/10", back.lanes.get(1).uri);
    assertEquals(1200, back.lanes.get(1).inMs);
  }

  /** A project file written by the code at f5f2f7b opens: the base clip is intact and it carries no
      lanes, because that code never wrote the overlay it claimed to save. */
  @Test public void aRealOldProjectFileOpens() throws Exception {
    String json = new String(java.nio.file.Files.readAllBytes(
            java.nio.file.Paths.get("src/test/resources/old-project.json")), StandardCharsets.UTF_8);
    ProjectStore.Project p = ProjectStore.Project.fromJson(new org.json.JSONObject(json));
    assertEquals("old-real", p.id);
    assertEquals("مشروع قديم", p.name);
    assertEquals("content://media/external/video/1", p.uri);
    assertEquals(32000, p.durationMs);
    assertEquals(32000, p.endMs);
    assertEquals(0, p.lanes.size());
  }

  /** If a file ever does carry the old overlay keys, they become one lane instead of being dropped. */
  @Test public void anOldProjectWithOneOverlayBecomesOneLane() throws Exception {
    org.json.JSONObject o = new org.json.JSONObject();
    o.put("id", "old1");
    o.put("name", "قديم");
    o.put("uri", "content://media/external/video/1");
    o.put("overlayUri", "content://media/external/video/7");
    o.put("overlayStartMs", 3000);
    o.put("overlayLenMs", 5000);
    o.put("overlayInMs", 200);
    ProjectStore.Project p = ProjectStore.Project.fromJson(o);
    assertEquals(1, p.lanes.size());
    assertEquals("content://media/external/video/7", p.lanes.get(0).uri);
    assertEquals(3000, p.lanes.get(0).startMs);
    assertEquals(5000, p.lanes.get(0).lenMs);
    assertEquals(200, p.lanes.get(0).inMs);
  }

  /** A project with no lane list and no overlay gets no lanes, not one empty lane. */
  @Test public void aProjectWithoutLanesHasNoEmptyLane() throws Exception {
    org.json.JSONObject o = new org.json.JSONObject();
    o.put("id", "plain");
    o.put("uri", "content://media/external/video/1");
    assertEquals(0, ProjectStore.Project.fromJson(o).lanes.size());
  }
}
