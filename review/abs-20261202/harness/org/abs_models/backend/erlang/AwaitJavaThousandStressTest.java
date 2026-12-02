package org.abs_models.backend.erlang;
import org.abs_models.backend.common.TimeTests;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.BlockJUnit4ClassRunner;
@RunWith(BlockJUnit4ClassRunner.class)
public class AwaitJavaThousandStressTest extends TimeTests {
 public AwaitJavaThousandStressTest() { super(new org.abs_models.backend.java.JavaTestDriver()); }
 @Override @Test public void time_advance_multiple_await2() throws Exception {
  for (int i = 1; i <= 30; i++) {
   System.out.println("UNCHANGED_1000_COG_RUN " + i + "/30");
   super.time_advance_multiple_await2();
  }
 }
}
