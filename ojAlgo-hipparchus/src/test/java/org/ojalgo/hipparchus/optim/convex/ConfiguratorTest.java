package org.ojalgo.hipparchus.optim.convex;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.hipparchus.optim.OptimizationData;
import org.hipparchus.optim.nonlinear.vector.constrained.ADMMQPOption;
import org.junit.jupiter.api.Test;
import org.ojalgo.TestUtils;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.optimisation.Variable;
import org.ojalgo.optimisation.solver.hipparchus.ADMMQPOptimizerImpl;
import org.ojalgo.type.context.NumberContext;

/**
 * The Hipparchus optimisers' settings are customised by subclassing a configurator – here from outside the
 * solver package, as a user would. The configurator is set in an environment of its own, so it does not
 * affect other tests.
 * <p>
 * Minimising 3x + 6y + (x² + y²) / 4 subject to x + y >= 1 and x, y in [-10, 10] gives x = 3.5 and y = -2.5.
 */
public class ConfiguratorTest {

    /**
     * Solves with the ADMM optimiser, with a tighter tolerance set by the configurator, and returns the
     * settings passed to the optimiser.
     */
    private static ADMMQPOption solve(final Integer equilibration) {

        AtomicReference<ADMMQPOption> passed = new AtomicReference<>();

        Optimisation.Environment environment = Optimisation.newEnvironment();
        environment.setConfigurator(new ADMMQPOptimizerImpl.Configurator() {

            @Override
            protected void configure(final List<OptimizationData> data, final Optimisation.Options options) {
                super.configure(data, options);
                for (OptimizationData item : data) {
                    if (item instanceof ADMMQPOption settings) {
                        settings.setEps(1.0E-7);
                        passed.set(settings);
                    }
                }
            }

        });

        ExpressionsBasedModel model = environment.newModel();
        model.options.equilibration(equilibration);
        Variable x = model.newVariable("x").lower(-10).upper(10).weight(3);
        Variable y = model.newVariable("y").lower(-10).upper(10).weight(6);
        model.newExpression("c").set(x, 1).set(y, 1).lower(1);
        Expression quadratic = model.addExpression("quadratic").weight(1);
        quadratic.set(x, x, 0.25);
        quadratic.set(y, y, 0.25);

        Optimisation.Result result = model.minimise(ADMMQPOptimizerImpl.INTEGRATION);

        TestUtils.assertStateNotLessThanOptimal(result);
        TestUtils.assertEquals(3.5, result.doubleValue(0), NumberContext.of(5));
        TestUtils.assertEquals(-2.5, result.doubleValue(1), NumberContext.of(5));

        TestUtils.assertNotNull(passed.get());
        TestUtils.assertEquals(1.0E-7, passed.get().getEps());
        return passed.get();
    }

    /**
     * Without {@link Optimisation.Options#equilibration} Hipparchus' default – no scaling.
     */
    @Test
    public void testDefaultScaling() {
        ADMMQPOption settings = ConfiguratorTest.solve(null);
        TestUtils.assertEquals(ADMMQPOption.DEFAULT_SCALING, settings.isScaling());
        TestUtils.assertEquals(ADMMQPOption.DEFAULT_SCALING_MAX_ITERATION, settings.getScaleMaxIteration());
    }

    @Test
    public void testEquilibration() {
        ADMMQPOption settings = ConfiguratorTest.solve(20);
        TestUtils.assertTrue(settings.isScaling());
        TestUtils.assertEquals(20, settings.getScaleMaxIteration());
    }

    @Test
    public void testNoEquilibration() {
        ADMMQPOption settings = ConfiguratorTest.solve(0);
        TestUtils.assertFalse(settings.isScaling());
    }

}
