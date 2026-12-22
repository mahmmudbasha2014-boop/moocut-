import com.mahmoud.videoeditor.Keyframes;
import java.util.ArrayList;
import java.util.List;

/** Keyframes are the base the rest of the animation work stands on: speed on a clip,
 *  transitions between two clips and per-lane control all need a value that changes with time.
 *  Tested as arithmetic, with no Android on the classpath. */
public class KeyframesTest {
  static int checks = 0, fails = 0;

  static void check(String what, boolean ok, String got) {
    checks++;
    if (ok) System.out.println("PASS " + what);
    else { fails++; System.out.println("FAIL " + what + ": got " + got); }
  }

  static void near(String what, float got, float want) {
    check(what + " = " + want, Math.abs(got - want) < 0.001f, String.valueOf(got));
  }

  public static void main(String[] a) {
    // one key holds its value everywhere
    List<Keyframes.Key> one = new ArrayList<>();
    Keyframes.add(one, 1000, 0.4f);
    near("one key at 0", Keyframes.valueAt(one, 0, Keyframes.Ease.LINEAR), 0.4f);
    near("one key after it", Keyframes.valueAt(one, 9999, Keyframes.Ease.LINEAR), 0.4f);

    // two keys: linear is arithmetic, ease bends and still lands on the same ends
    List<Keyframes.Key> two = new ArrayList<>();
    Keyframes.add(two, 0, 0f);
    Keyframes.add(two, 1000, 1f);
    near("linear at the start", Keyframes.valueAt(two, 0, Keyframes.Ease.LINEAR), 0f);
    near("linear at the end", Keyframes.valueAt(two, 1000, Keyframes.Ease.LINEAR), 1f);
    near("linear halfway", Keyframes.valueAt(two, 500, Keyframes.Ease.LINEAR), 0.5f);
    near("linear at a quarter", Keyframes.valueAt(two, 250, Keyframes.Ease.LINEAR), 0.25f);
    near("ease at the start", Keyframes.valueAt(two, 0, Keyframes.Ease.IN_OUT), 0f);
    near("ease at the end", Keyframes.valueAt(two, 1000, Keyframes.Ease.IN_OUT), 1f);
    near("ease halfway is still halfway", Keyframes.valueAt(two, 500, Keyframes.Ease.IN_OUT), 0.5f);
    near("ease at a quarter is slower than linear", Keyframes.valueAt(two, 250, Keyframes.Ease.IN_OUT), 0.15625f);
    check("ease a quarter is below linear", Keyframes.valueAt(two, 250, Keyframes.Ease.IN_OUT) < 0.25f, "no");
    check("ease three quarters is above linear", Keyframes.valueAt(two, 750, Keyframes.Ease.IN_OUT) > 0.75f, "no");

    // outside the keys the value is held, not extrapolated
    near("before the first key", Keyframes.valueAt(two, -500, Keyframes.Ease.LINEAR), 0f);
    near("after the last key", Keyframes.valueAt(two, 5000, Keyframes.Ease.LINEAR), 1f);

    // keys stay sorted however they are added, and the same time replaces instead of piling up
    List<Keyframes.Key> many = new ArrayList<>();
    Keyframes.add(many, 3000, 0.9f);
    Keyframes.add(many, 1000, 0.1f);
    Keyframes.add(many, 2000, 0.5f);
    check("three keys, sorted", many.size() == 3 && many.get(0).tMs == 1000 && many.get(1).tMs == 2000 && many.get(2).tMs == 3000, String.valueOf(many.size()));
    near("a value between the middle and last keys", Keyframes.valueAt(many, 2500, Keyframes.Ease.LINEAR), 0.7f);
    Keyframes.add(many, 2000, 0.7f);
    check("the same time replaces, it does not add", many.size() == 3, String.valueOf(many.size()));
    near("the replaced value is used", Keyframes.valueAt(many, 2000, Keyframes.Ease.LINEAR), 0.7f);

    Keyframes.remove(many, 2000);
    check("removing a key leaves the rest", many.size() == 2 && many.get(1).tMs == 3000, String.valueOf(many.size()));

    // two keys at the same time must not divide by zero
    List<Keyframes.Key> same = new ArrayList<>();
    same.add(new Keyframes.Key(500, 0.2f));
    same.add(new Keyframes.Key(500, 0.8f));
    float v = Keyframes.valueAt(same, 500, Keyframes.Ease.LINEAR);
    check("two keys at one time do not produce NaN", !Float.isNaN(v) && !Float.isInfinite(v), String.valueOf(v));

    // an empty list has nothing to say, and says so instead of guessing
    check("an empty list reports empty", Keyframes.isEmpty(new ArrayList<Keyframes.Key>()), "no");
    check("a list with one key is not empty", !Keyframes.isEmpty(one), "yes");

    // the span is what the caller schedules around
    check("span of two keys is 0..1000", Keyframes.firstMs(two) == 0 && Keyframes.lastMs(two) == 1000, Keyframes.firstMs(two) + ".." + Keyframes.lastMs(two));

    System.out.println("SUMMARY checks=" + checks + " fails=" + fails);
    if (fails > 0) System.exit(1);
  }
}
