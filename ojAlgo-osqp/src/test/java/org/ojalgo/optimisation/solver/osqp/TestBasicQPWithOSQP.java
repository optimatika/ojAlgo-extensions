package org.ojalgo.optimisation.solver.osqp;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.ExpressionsBasedModel.Integration;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.optimisation.Optimisation.State;
import org.ojalgo.optimisation.OptimisationCase;
import org.ojalgo.optimisation.Variable;
import org.ojalgo.optimisation.convex.TestBasicQP;
import org.ojalgo.type.context.NumberContext;

/**
 * With OSQP's default termination tolerances (1e-3) some results are only accurate to 4 digits – the cases
 * overridden here are the same as in {@link TestBasicQP}, but checked with {@link #ACCURACY}.
 */
public class TestBasicQPWithOSQP extends TestBasicQP {

    private static final NumberContext ACCURACY = NumberContext.of(4);

    /**
     * min 0.5*x'Px + q'x where P = [[4,1],[1,2]] and q = [1,1]. Constraint: x0 + x1 = 1 with bounds 0 <= x0
     * <= 0.7 and 0 <= x1 <= 0.7.
     */
    @Override
    @Test
    public void testBasicQPTestData() {

        ExpressionsBasedModel model = new ExpressionsBasedModel();

        Variable x0 = model.addVariable("x0").lower(0.0).upper(0.7);
        Variable x1 = model.addVariable("x1").lower(0.0).upper(0.7);

        Expression quadratic = model.addExpression("quadratic");
        quadratic.set(x0, x0, 4.0);
        quadratic.set(x0, x1, 2.0);
        quadratic.set(x1, x1, 2.0);
        quadratic.weight(0.5);

        Expression linear = model.addExpression("linear");
        linear.set(x0, 1.0);
        linear.set(x1, 1.0);
        linear.weight(1.0);

        Expression eq = model.addExpression("eq");
        eq.set(x0, 1.0);
        eq.set(x1, 1.0);
        eq.level(1.0);

        Optimisation.Result result = Optimisation.Result.of(1.88, State.OPTIMAL, 0.3, 0.7);

        OptimisationCase.of(model, Optimisation.Sense.MIN, result).accuracy(ACCURACY).assertResult(SolverOSQP.INTEGRATION);
    }

    @Override
    @Test
    public void testBoundedQPAsLP() {

        ExpressionsBasedModel model = new ExpressionsBasedModel();

        Variable x = model.addVariable("X").lower(0.0).upper(10.0);
        Variable y = model.addVariable("Y").lower(0.0).upper(10.0);

        Expression objective = model.addExpression("obj");
        objective.set(x, -1.0);
        objective.set(y, -2.0);
        objective.set(x, x, 1.0e-4);
        objective.set(y, y, 1.0e-4);
        objective.weight(1.0);

        Expression constraint = model.addExpression("c1");
        constraint.set(x, 1.0);
        constraint.set(y, 1.0);
        constraint.upper(8.0);

        Optimisation.Result result = Optimisation.Result.of(-15.9936, State.OPTIMAL, 0.0, 8.0);

        OptimisationCase.of(model, Optimisation.Sense.MIN, result).accuracy(ACCURACY).assertResult(SolverOSQP.INTEGRATION);
    }

    @Override
    protected List<Integration<?>> integrations() {
        return List.of(SolverOSQP.INTEGRATION);
    }

}
