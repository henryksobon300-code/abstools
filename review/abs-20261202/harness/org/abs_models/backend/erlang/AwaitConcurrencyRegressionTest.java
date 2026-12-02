package org.abs_models.backend.erlang;
import org.abs_models.backend.common.ConcurrencyTests;
import org.junit.runner.RunWith;
import org.junit.runners.BlockJUnit4ClassRunner;
@RunWith(BlockJUnit4ClassRunner.class)
public class AwaitConcurrencyRegressionTest extends ConcurrencyTests {
    public AwaitConcurrencyRegressionTest() { super(new ErlangTestDriver()); }
}
