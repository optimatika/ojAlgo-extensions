/*
 * Copyright 1997-2026 Optimatika
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.ojalgo.hipparchus.optim.linear;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.linear.RelaxedMIPLIB;
import org.ojalgo.optimisation.solver.hipparchus.SimplexSolverImpl;

@Disabled("Hipparchus' SimplexSolver works with a dense tableau - the larger MIPLIB relaxations (up to 10 000 rows and 10 000 columns) run out of memory or take far too long, and 6 of the 153 smallest fail")
public class RelaxedMIPCaseWithHipparchus extends RelaxedMIPLIB {

    @Override
    @Test
    @Disabled("Big-M rows with 1E+17 coefficients - SimplexSolver leaves the binaries at 0 (rather than about 1E-13), violating those rows by up to 67 000")
    public void testNeos3421095cinca() {
        super.testNeos3421095cinca();
    }

    @BeforeEach
    void configure() {
        // ExpressionsBasedModel.addIntegration(SolverHipparchus.INTEGRATION);
        ExpressionsBasedModel.addIntegration(SimplexSolverImpl.INTEGRATION);
    }

    @AfterEach
    void reset() {
        ExpressionsBasedModel.clearIntegrations();
    }

}
