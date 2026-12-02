package org.abs_models.backend.erlang;
import org.abs_models.backend.common.AwaitGuardTests;
import org.abs_models.backend.maude.MaudeTestDriver;
import org.abs_models.backend.maude.MaudeCompiler;
import org.junit.runner.RunWith;
import org.junit.runners.BlockJUnit4ClassRunner;
@RunWith(BlockJUnit4ClassRunner.class)
public class AwaitMaudeRegressionTest extends AwaitGuardTests {
 public AwaitMaudeRegressionTest() { super(new MaudeTestDriver(MaudeCompiler.SIMULATOR.EQ_TIMED)); }
}
