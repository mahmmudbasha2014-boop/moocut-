package com.mahmoud.videoeditor;

/**
 * The music that ships with the app: six 35-second excerpts from FreePD, all public domain (CC0 1.0).
 *
 * <p>CC0 means there is nothing to clear and nobody to credit, which is why this library can sit inside the
 * APK. Every file's title, author and original file is recorded in assets/licenses/music-freepd.txt; a track
 * without a line there does not go in.
 */
public final class MusicLibrary {
  private MusicLibrary() { }

  /** File names under assets/music, in the order the panel lists them. */
  public static final String[] NAMES = {
    "be-chillin", "joeys-song", "night-castle", "witch-waltz", "hillbilly-swing", "del-rio-bravo"
  };

  /** What the panel shows: the mood first, then the title, so a person picks by feel not by file name. */
  public static String label(String name) {
    if ("be-chillin".equals(name)) return "هادي — Be Chillin";
    if ("joeys-song".equals(name)) return "مرح — Joey's Song";
    if ("night-castle".equals(name)) return "غامض — Night in the Castle";
    if ("witch-waltz".equals(name)) return "مشؤوم — Witch Waltz";
    if ("hillbilly-swing".equals(name)) return "سوينج — Hillbilly Swing";
    if ("del-rio-bravo".equals(name)) return "غربي — Del Rio Bravo";
    return name;
  }

  /** Every track is the same length; the panel says so instead of making people guess. */
  public static final int LENGTH_MS = 35000;
}
