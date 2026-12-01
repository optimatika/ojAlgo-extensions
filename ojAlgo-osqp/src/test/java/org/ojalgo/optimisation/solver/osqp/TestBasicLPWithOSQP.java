package org.ojalgo.optimisation.solver.osqp;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ojalgo.TestUtils;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.ExpressionsBasedModel.Integration;
import org.ojalgo.optimisation.Optimisation.Result;
import org.ojalgo.optimisation.Optimisation.State;
import org.ojalgo.optimisation.Variable;
import org.ojalgo.optimisation.linear.TestBasicLP;

public class TestBasicLPWithOSQP extends TestBasicLP {

    /**
     * Unbounded with a constraint, so that it is OSQP (not ojAlgo's presolve) that finds it:
     *
     * <pre>{@code
     * min  -x - y
     * s.t. x - y <= 1
     *      x, y >= 0
     * }</pre>
     *
     * For a dual infeasible problem OSQP's objective function value is minus its infinity, 1e30, and its
     * solution is not a solution. The value handed back must be the model's own, at the solution handed back.
     */
    @Test
    public void testUnboundedWithConstraint() {

        ExpressionsBasedModel model = new ExpressionsBasedModel();

        Variable x = model.newVariable("x").lower(0).weight(-1);
        Variable y = model.newVariable("y").lower(0).weight(-1);

        model.newExpression("constraint").upper(1).set(x, 1).set(y, -1);

        Result result = model.minimise(SolverOSQP.INTEGRATION);

        Assertions.assertEquals(State.UNBOUNDED, result.getState());
        TestUtils.assertEquals(model.objective().evaluate(result).doubleValue(), result.getValue(), 1E-9);
    }

    @Override
    protected List<Integration<?>> integrations() {
        return List.of(SolverOSQP.INTEGRATION);
    }

}
