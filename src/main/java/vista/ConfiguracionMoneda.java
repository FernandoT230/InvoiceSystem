package vista;

public class ConfiguracionMoneda {
    private static double tasaBsPorUsd = 40.0; // valor por defecto de referencia

    private ConfiguracionMoneda() {}

    public static synchronized double getTasaBsPorUsd() {
        return tasaBsPorUsd;
    }

    public static synchronized void setTasaBsPorUsd(double tasa) {
        if (tasa > 0) {
            tasaBsPorUsd = tasa;
        }
    }
}




