package co.edu.cesde.pps.exception;

public class ProductHasDependenciesException extends BusinessException {

    public ProductHasDependenciesException(Long productId) {
        super("El producto con ID " + productId +
              " tiene órdenes asociadas y no puede eliminarse permanentemente. " +
              "Usa PATCH /admin/products/" + productId + " para desactivarlo.");
    }
}
