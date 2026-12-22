package org.ojalgo.optimisation.solver.ssclp;

import org.junit.jupiter.api.Test;
import org.ojalgo.TestUtils;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation;
import org.ssclab.pl.milp.MILP;
import org.ssclab.pl.milp.SolutionType;
import org.ssclab.pl.milp.util.MILPThreadsNumber;

public class OptionsWithSSCLP {

    /**
     * Remembers the MILP solver instance it configured
     */
    static final class CapturingConfigurator extends SolverSSCLP.Configurator {

        MILP configured = null;

        @Override
        protected MILP configure(final MILP solver, final Optimisation.Options options) throws Exception {
            configured = super.configure(solver, options);
            return configured;
        }

    }

    private static ExpressionsBasedModel newMIP(final CapturingConfigurator configurator) {

        Optimisation.Environment environment = Optimisation.newEnvironment();
        environment.setConfigurator(configurator);

        ExpressionsBasedModel model = environment.newModel();
        model.addVariable("x").lower(0).upper(3).weight(1).integer();
        model.addVariable("y").lower(0).upper(3).weight(2).integer();
        model.addExpression("c").lower(2).set(0, 1).set(1, 1);

        return model;
    }

    @Test
    public void testLimitWithoutSolutionFails() {
        TestUtils.assertEquals(Optimisation.State.FAILED, SolverSSCLP.translate(SolutionType.MAX_ITERATIUM));
        TestUtils.assertEquals(Optimisation.State.FAILED, SolverSSCLP.translate(SolutionType.MAX_NUM_SIMPLEX));
    }

    @Test
    public void testParallelismIsPassedOn() {

        CapturingConfigurator configurator = new CapturingConfigurator();
        ExpressionsBasedModel model = OptionsWithSSCLP.newMIP(configurator);
        model.options.parallelism(2);

        SolverSSCLP.INTEGRATION.build(model);

        TestUtils.assertEquals(MILPThreadsNumber.N_2, configurator.configured.getThreadNumber());
    }

    @Test
    public void testParallelismStillSolves() {

        CapturingConfigurator configurator = new CapturingConfigurator();
        ExpressionsBasedModel model = OptionsWithSSCLP.newMIP(configurator);
        model.options.parallelism(4);

        Optimisation.Result result = model.minimise(SolverSSCLP.INTEGRATION);

        TestUtils.assertStateNotLessThanOptimal(result);
        TestUtils.assertEquals(2.0, result.getValue());
        TestUtils.assertEquals(MILPThreadsNumber.N_4, configurator.configured.getThreadNumber());
    }

}
