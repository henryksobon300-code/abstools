/** This file is licensed under the terms of the Modified BSD License. */
package org.abs_models.backend.erlang;

import org.abs_models.ABSTest;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/** Regression cases for the duration-first normal form discussed in #330. */
public class AwaitGuardTests extends ABSTest {
    private final ErlangTestDriver driver = new ErlangTestDriver();

    @Before
    public void requireErlang() { Assume.assumeTrue(ErlangTestDriver.checkErlang()); }

    private void eval(String code) throws Exception {
        driver.assertEvalTrue("module BackendTest; " + code);
    }

    @Test public void mergeDurationIntervals() throws Exception {
        eval("{ Rat t = timeValue(now()); await duration(1,15) & duration(8,9); Bool testresult = timeValue(now()) - t == 15; }");
    }
    @Test public void reversedDurationIntervals() throws Exception {
        eval("{ Rat t = timeValue(now()); await duration(8,9) & duration(1,15); Bool testresult = timeValue(now()) - t == 15; }");
    }
    @Test public void mergeThreeDurations() throws Exception {
        eval("{ Rat t = timeValue(now()); await duration(2) & duration(5) & duration(3); Bool testresult = timeValue(now()) - t == 5; }");
    }
    @Test public void durationStartsBeforeLocalFuture() throws Exception {
        eval("""
            interface I { Unit waitFive(); }
            class C implements I { Unit waitFive() { await duration(5); } }
            { I o = new C(); Fut<Unit> f = o!waitFive();
              Rat t = timeValue(now()); await f? & duration(3);
              Bool testresult = timeValue(now()) - t == 5; }
            """);
    }
    @Test public void capturesDurationBoundsBeforeSuspending() throws Exception {
        eval("""
            interface I { Unit change(); Bool check(); }
            class C implements I {
                Rat delay = 3;
                Unit change() { await duration(1); delay = 8; }
                Bool check() {
                    Rat t = timeValue(now());
                    await duration(2) & duration(delay);
                    return timeValue(now()) - t == 3;
                }
            }
            { I o = new C(); Fut<Unit> changed = o!change(); Fut<Bool> f = o!check();
              await f?; Bool testresult = f.get; }
            """);
    }
    @Test public void otherCogCanWakeInsideCombinedInterval() throws Exception {
        eval("""
            interface I { Unit ten(); }
            class C implements I { Unit ten() { await duration(10); } }
            { I o = new C(); Fut<Unit> f = o!ten(); Rat t = timeValue(now());
              await duration(1,15) & duration(8,9);
              Bool testresult = timeValue(now()) - t == 10; }
            """);
    }
    @Test public void rationalDurationBounds() throws Exception {
        eval("{ Rat t = timeValue(now()); await duration(1/2,3/2) & duration(1,5/4); Bool testresult = timeValue(now()) - t == 3/2; }");
    }
    @Test public void invertedBoundsKeepExistingNormalization() throws Exception {
        eval("{ Rat t = timeValue(now()); await duration(5,2) & duration(1,3); Bool testresult = timeValue(now()) - t == 3; }");
    }
    @Test public void negativeDurationKeepsExistingNoOpBehavior() throws Exception {
        eval("{ Rat t = timeValue(now()); await duration(-1,5) & duration(2); Bool testresult = timeValue(now()) - t == 2; }");
    }
    @Test public void mutablePredicatesStayJointlyPolled() throws Exception {
        eval("""
            interface I { Unit change(); Bool check(); }
            class C implements I {
                Bool a = True; Bool b = False;
                Unit change() { await duration(1); a = False; b = True;
                                await duration(1); a = True; }
                Bool check() { await a & b; return a && b; }
            }
            { I o = new C(); Fut<Unit> changed = o!change(); Fut<Bool> f = o!check();
              await f?; Bool testresult = f.get; }
            """);
    }

    @Test public void boundExceptionOccursBeforeFirstSuspension() throws Exception {
        eval("""
            { Rat t = timeValue(now()); Bool caughtAtEntry = False;
              try { await duration(2) & duration(1/0); }
              catch { DivisionByZeroException => caughtAtEntry = timeValue(now()) == t; }
              Bool testresult = caughtAtEntry; }
            """);
    }
}
