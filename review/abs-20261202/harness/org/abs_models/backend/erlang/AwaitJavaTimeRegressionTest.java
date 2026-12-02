package org.abs_models.backend.erlang;
import org.abs_models.backend.common.TimeTests;
import org.junit.runner.RunWith;
import org.junit.runners.BlockJUnit4ClassRunner;
@RunWith(BlockJUnit4ClassRunner.class)
public class AwaitJavaTimeRegressionTest extends TimeTests {
    public AwaitJavaTimeRegressionTest() { super(new org.abs_models.backend.java.JavaTestDriver()); }
}
