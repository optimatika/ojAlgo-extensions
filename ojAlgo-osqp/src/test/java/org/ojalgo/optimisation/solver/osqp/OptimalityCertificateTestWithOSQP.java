package org.ojalgo.optimisation.solver.osqp;

import java.util.List;

import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.OptimalityCertificateTest;
import org.ojalgo.type.context.NumberContext;
import org.ojalgo.type.keyvalue.KeyValue;

public class OptimalityCertificateTestWithOSQP extends OptimalityCertificateTest {

    @Override
    protected NumberContext getAccuracy() {
        return NumberContext.of(6);
    }

    /**
     * OSQP's certificate is approximate, to its eps_prim_inf (1E-4 by default).
     */
    @Override
    protected NumberContext getCertificateAccuracy() {
        return NumberContext.of(5);
    }

    /**
     * With OSQP's default termination tolerances (1e-3) a multiplier and its slack can both be small but
     * non-zero – a product of about 1E-6 with the scaled QP.
     */
    @Override
    protected NumberContext getComplementarityAccuracy() {
        return NumberContext.of(5);
    }

    @Override
    protected List<KeyValue<String, ExpressionsBasedModel.Integration<?>>> getIntegerIntegrations() {
        return List.of();
    }

    @Override
    protected List<KeyValue<String, ExpressionsBasedModel.Integration<?>>> getLinearIntegrations() {
        return List.of(KeyValue.of("OSQP", SolverOSQP.INTEGRATION));
    }

    @Override
    protected List<KeyValue<String, ExpressionsBasedModel.Integration<?>>> getQuadraticIntegrations() {
        return List.of(KeyValue.of("OSQP", SolverOSQP.INTEGRATION));
    }

}
