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
package org.ojalgo.optimisation.solver.hipparchus;

import static org.ojalgo.function.constant.PrimitiveMath.ZERO;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.hipparchus.exception.Localizable;
import org.hipparchus.optim.LocalizedOptimFormats;
import org.hipparchus.optim.OptimizationData;
import org.hipparchus.optim.PointValuePair;
import org.hipparchus.optim.linear.LinearConstraint;
import org.hipparchus.optim.linear.LinearConstraintSet;
import org.hipparchus.optim.linear.LinearObjectiveFunction;
import org.hipparchus.optim.linear.NonNegativeConstraint;
import org.hipparchus.optim.linear.Relationship;
import org.hipparchus.optim.nonlinear.scalar.GoalType;
import org.hipparchus.optim.nonlinear.scalar.MultivariateOptimizer;
import org.ojalgo.optimisation.Expression;
import org.ojalgo.optimisation.Optimisation;
import org.ojalgo.structure.Access1D;
import org.ojalgo.structure.Primitive1D;

abstract class LinearImpl<S extends MultivariateOptimizer> extends AbstractImpl<S, PointValuePair> {

    abstract static class Integration<S extends LinearImpl<?>> extends AbstractImpl.Integration<S> {

        @Override
        void translate(final Translation translation, final Expression objective, final int dim, final boolean maximise,
                final List<ConstraintTemplate> equalities, final List<ConstraintTemplate> ranges, final boolean negative) {

            Set<OptimizationData> retVal = translation.data;

            retVal.add(new LinearObjectiveFunction(AbstractImpl.Integration.getLinearFactors(objective, dim), ZERO));
            retVal.add(maximise ? GoalType.MAXIMIZE : GoalType.MINIMIZE);

            List<LinearConstraint> constraints = new ArrayList<>();

            for (ConstraintTemplate equality : equalities) {
                constraints.add(new LinearConstraint(equality.body, Relationship.EQ, equality.upper));
            }

            for (ConstraintTemplate range : ranges) {
                // With no variable negative the NonNegativeConstraint already enforces a lower bound of 0
                boolean implied = !negative && range.variable >= 0 && range.lower == ZERO;
                if (range.isLower() && !implied) {
                    constraints.add(new LinearConstraint(range.body, Relationship.GEQ, range.lower));
                }
                if (range.isUpper()) {
                    constraints.add(new LinearConstraint(range.body, Relationship.LEQ, range.upper));
                }
            }

            retVal.add(new LinearConstraintSet(constraints));

            retVal.add(new NonNegativeConstraint(!negative));
        }

    }

    LinearImpl(final Translation translation, final Options options, final Configurator<S> configurator) {
        super(translation, options, configurator);
    }

    /**
     * The simplex solver provides no dual values.
     */
    @Override
    Optimisation.Result complete(final Optimisation.Result result, final PointValuePair solutionAndValue, final Translation translation) {
        return result;
    }

    @Override
    Access1D<?> extractSolution(final PointValuePair solutionAndValue) {
        return Primitive1D.of(solutionAndValue.getPoint());
    }

    @Override
    State extractState(final Localizable exceptionSpecifier) {

        if (LocalizedOptimFormats.NO_FEASIBLE_SOLUTION.equals(exceptionSpecifier)) {
            return Optimisation.State.INFEASIBLE;
        } else if (LocalizedOptimFormats.UNBOUNDED_SOLUTION.equals(exceptionSpecifier)) {
            return Optimisation.State.UNBOUNDED;
        } else {
            return Optimisation.State.FAILED;
        }
    }

    @Override
    double extractValue(final PointValuePair solutionAndValue) {
        return solutionAndValue.getValue();
    }

}
